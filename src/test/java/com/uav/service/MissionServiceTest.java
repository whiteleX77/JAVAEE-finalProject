package com.uav.service;

import com.uav.common.BizException;
import com.uav.entity.Mission;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(locations = "classpath:applicationContext.xml")
class MissionServiceTest {
    @Autowired
    private MissionService missions;
    @Autowired
    private DroneService drones;
    @Autowired
    private DataSource dataSource;
    private final List<Integer> created = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        created.forEach(id -> jdbc.update("DELETE FROM mission WHERE id = ? AND status = 'PENDING'", id));
    }

    private Mission plan(int routeId, int droneId) {
        Mission m = new Mission();
        m.setRouteId(routeId);
        m.setDroneId(droneId);
        m.setPlanTime(new Date());
        missions.create(m, 2);
        created.add(m.getId());
        return m;
    }

    @Test
    @DisplayName("派给维护中的无人机时整个派发事务回滚，任务仍是待执行")
    void dispatchRollsBack() {
        Mission m = plan(3, 2);
        BizException e = assertThrows(BizException.class, () -> missions.start(m.getId(), 1));
        assertEquals("UAV-02 现在是“维护”状态，不能派发", e.getMessage());
        Mission after = missions.get(m.getId());
        assertEquals("PENDING", after.getStatus());
        assertNull(after.getStartTime());
        assertNull(after.getWeatherId());
        assertEquals("MAINTAIN", drones.get(2).getStatus());
    }

    @Test
    @Transactional
    @DisplayName("派发成功后任务转为执行中，无人机被占用")
    void dispatchOccupiesDrone() {
        Mission m = plan(2, 3);
        missions.start(m.getId(), 1);
        assertEquals("FLYING", missions.get(m.getId()).getStatus());
        assertEquals("FLYING", drones.get(3).getStatus());
    }

    @Test
    @Transactional
    @DisplayName("删掉待执行任务后再新建，编号不会和已有任务重复")
    void codeStaysUnique() {
        Mission a = plan(1, 1);
        Mission b = plan(1, 1);
        missions.delete(a.getId());
        Mission c = plan(1, 1);
        assertNotEquals(b.getCode(), c.getCode());
        assertTrue(c.getCode().compareTo(b.getCode()) > 0);
    }

    @Test
    @Transactional
    @DisplayName("只有执行中的任务可以中止")
    void abortNeedsFlying() {
        Mission m = plan(1, 1);
        assertThrows(BizException.class, () -> missions.abort(m.getId()));
    }
}
