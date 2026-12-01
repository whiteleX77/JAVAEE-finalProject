package com.uav.service;

import com.uav.common.BizException;
import com.uav.entity.Drone;
import com.uav.entity.Maintenance;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringJUnitConfig(locations = "classpath:applicationContext.xml")
class MaintenanceServiceTest {
    @Autowired
    private MaintenanceService service;
    @Autowired
    private DroneService drones;
    @Autowired
    private DataSource dataSource;

    private static Maintenance record(int droneId, String type) {
        Maintenance m = new Maintenance();
        m.setDroneId(droneId);
        m.setType(type);
        m.setContent("例行检查");
        m.setCost(new BigDecimal("100"));
        m.setDoneOn(new Date());
        return m;
    }

    @Test
    @Transactional
    @DisplayName("换电池后电池循环清零，无人机状态按选择更新")
    void batteryChange() {
        service.add(record(1, "换电池"), "MAINTAIN", 2);
        Drone d = drones.get(1);
        assertEquals(0, d.getBatteryCycles());
        assertEquals("MAINTAIN", d.getStatus());
    }

    @Test
    @DisplayName("给执行中的无人机登记维保时整个事务回滚，不留下记录")
    void flyingDroneRollsBack() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.update("UPDATE drone SET status = 'FLYING' WHERE id = 7");
        try {
            Integer before = jdbc.queryForObject("SELECT COUNT(*) FROM maintenance", Integer.class);
            assertThrows(BizException.class, () -> service.add(record(7, "保养"), "IDLE", 2));
            assertEquals(before, jdbc.queryForObject("SELECT COUNT(*) FROM maintenance", Integer.class));
        } finally {
            jdbc.update("UPDATE drone SET status = 'IDLE' WHERE id = 7");
        }
    }

    @Test
    @Transactional
    @DisplayName("维保日期晚于今天被拒绝")
    void futureDate() {
        Maintenance m = record(1, "保养");
        m.setDoneOn(new Date(System.currentTimeMillis() + 2 * 86400000L));
        assertThrows(BizException.class, () -> service.add(m, "IDLE", 2));
    }
}
