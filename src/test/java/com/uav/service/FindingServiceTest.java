package com.uav.service;

import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.entity.Finding;
import com.uav.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringJUnitConfig(locations = "classpath:applicationContext.xml")
@Transactional
class FindingServiceTest {
    @Autowired
    private FindingService findings;
    @Autowired
    private DataSource dataSource;

    private int mission(String status) {
        return new JdbcTemplate(dataSource).queryForObject(
                "SELECT id FROM mission WHERE status = ? ORDER BY id LIMIT 1", Integer.class, status);
    }

    private Finding draft(int missionId) {
        Finding f = new Finding();
        f.setMissionId(missionId);
        f.setCategory("积水");
        f.setDept("后勤处");
        f.setDescription("田径场东南侧跑道积水");
        f.setLng(Geo.lng(1170));
        f.setLat(Geo.lat(640));
        return f;
    }

    private static User staff(String dept) {
        User u = new User();
        u.setRole("OPERATOR");
        u.setDept(dept);
        return u;
    }

    private int report() {
        Finding f = draft(mission("DONE"));
        findings.report(f, null, 2);
        return f.getId();
    }

    @Test
    @DisplayName("待执行的任务不能挂巡检发现")
    void needsFlownMission() {
        assertThrows(BizException.class, () -> findings.report(draft(mission("PENDING")), null, 2));
    }

    @Test
    @DisplayName("地图范围外的位置被拒绝")
    void outsideMap() {
        Finding f = draft(mission("DONE"));
        f.setLng(113.5);
        assertThrows(BizException.class, () -> findings.report(f, null, 2));
    }

    @Test
    @DisplayName("按待处理、处理中、已处理、已复核依次流转，处理完成必须写说明")
    void fullFlow() {
        int id = report();
        assertEquals("NEW", findings.get(id).getStatus());
        findings.move(id, "start", null, staff("后勤处"));
        assertThrows(BizException.class, () -> findings.move(id, "done", " ", staff("后勤处")));
        findings.move(id, "done", "已疏通排水沟", staff("后勤处"));
        Finding done = findings.get(id);
        assertEquals("DONE", done.getStatus());
        assertNotNull(done.getHandledAt());
        findings.move(id, "check", null, staff("后勤处"));
        assertEquals("CHECKED", findings.get(id).getStatus());
        assertThrows(BizException.class, () -> findings.move(id, "check", null, staff("后勤处")));
    }

    @Test
    @DisplayName("别的部门不能处理后勤处的问题，管理员可以")
    void onlyOwnDept() {
        int id = report();
        assertThrows(BizException.class, () -> findings.move(id, "start", null, staff("保卫处")));
        User admin = new User();
        admin.setRole("ADMIN");
        findings.move(id, "start", null, admin);
        assertEquals("DOING", findings.get(id).getStatus());
    }

    @Test
    @DisplayName("退回后回到处理中，处理完成时间清空")
    void rejectClearsHandledTime() {
        int id = report();
        findings.move(id, "start", null, staff("后勤处"));
        findings.move(id, "done", "已清理", staff("后勤处"));
        findings.move(id, "reject", "照片里还有积水", staff("后勤处"));
        Finding f = findings.get(id);
        assertEquals("DOING", f.getStatus());
        assertNull(f.getHandledAt());
        assertEquals("照片里还有积水", f.getNote());
    }

    @Test
    @DisplayName("开始处理后不能再修改或删除")
    void onlyNewEditable() {
        int id = report();
        findings.move(id, "start", null, staff("后勤处"));
        Finding f = findings.get(id);
        f.setDescription("改一下描述");
        assertThrows(BizException.class, () -> findings.update(f, null));
        assertThrows(BizException.class, () -> findings.delete(id));
    }
}
