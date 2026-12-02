package com.uav.service;

import com.uav.common.BizException;
import com.uav.entity.Place;
import com.uav.entity.ServiceOrder;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(locations = "classpath:applicationContext.xml")
@Transactional
class OrderServiceTest {
    private static final int GUARD = 2;
    private static final int LOGISTICS = 3;
    private static final int CLINIC = 4;
    private static final int TEACHER = 7;
    private static final int STUDENT = 10;

    @Autowired
    private OrderService orders;
    @Autowired
    private UserService users;
    @Autowired
    private PlaceService places;
    @Autowired
    private DroneService drones;
    @Autowired
    private DataSource dataSource;

    private User user(int id) {
        return users.get(id);
    }

    private ServiceOrder submit(String category, int userId) {
        User u = user(userId);
        Place target = places.targets(u.getRole()).get(0);
        ServiceOrder o = new ServiceOrder();
        o.setCategory(category);
        o.setItem(category + "一份");
        o.setPickupId(orders.canteens().get(0).getId());
        o.setPlaceId(target.getId());
        orders.submit(o, u);
        return orders.get(o.getId());
    }

    private int keepOneDrone() {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.update("UPDATE drone SET status = 'MAINTAIN' WHERE FIND_IN_SET('DELIVERY', duties) AND code <> 'UAV-10'");
        return jdbc.queryForObject("SELECT id FROM drone WHERE code = 'UAV-10'", Integer.class);
    }

    @Test
    @DisplayName("学生不能申请 AED 和教学资料")
    void teacherOnly() {
        assertThrows(BizException.class, () -> submit("AED", STUDENT));
        assertThrows(BizException.class, () -> submit("教学资料", STUDENT));
    }

    @Test
    @DisplayName("外卖单归后勤处受理，保卫处不能受理")
    void ownDept() {
        ServiceOrder o = submit("外卖", STUDENT);
        assertEquals("SUBMITTED", o.getStatus());
        assertThrows(BizException.class, () -> orders.accept(o.getId(), user(GUARD)));
        orders.accept(o.getId(), user(LOGISTICS));
        assertEquals("QUEUED", orders.get(o.getId()).getStatus());
    }

    @Test
    @DisplayName("派机后无人机变成已派单，撤回后恢复空闲，单子重新排队")
    void assignAndWithdraw() {
        int drone = keepOneDrone();
        ServiceOrder o = submit("外卖", STUDENT);
        orders.accept(o.getId(), user(LOGISTICS));
        orders.assign(o.getId(), user(LOGISTICS));
        ServiceOrder assigned = orders.get(o.getId());
        assertEquals("ASSIGNED", assigned.getStatus());
        assertNotNull(assigned.getPickupCode());
        assertEquals("RESERVED", drones.get(drone).getStatus());
        orders.unassign(o.getId(), user(LOGISTICS));
        assertEquals("QUEUED", orders.get(o.getId()).getStatus());
        assertEquals("IDLE", drones.get(drone).getStatus());
    }

    @Test
    @DisplayName("没有空闲无人机时，急救单可以顺延还没起飞的普通单，必须写明沟通情况")
    void preempt() {
        int drone = keepOneDrone();
        ServiceOrder food = submit("外卖", STUDENT);
        orders.accept(food.getId(), user(LOGISTICS));
        orders.assign(food.getId(), user(LOGISTICS));
        ServiceOrder aed = submit("AED", TEACHER);
        assertEquals("QUEUED", aed.getStatus());
        assertTrue(orders.options(aed.getId()).stream().anyMatch(x -> x.order().getId().equals(food.getId())));
        assertThrows(BizException.class, () -> orders.preempt(aed.getId(), food.getId(), " ", user(CLINIC)));
        orders.preempt(aed.getId(), food.getId(), "已和后勤处值班员电话沟通", user(CLINIC));
        assertEquals("ASSIGNED", orders.get(aed.getId()).getStatus());
        ServiceOrder late = orders.get(food.getId());
        assertEquals("QUEUED", late.getStatus());
        assertEquals(1, late.getPostponed());
        assertEquals("RESERVED", drones.get(drone).getStatus());
    }

    @Test
    @DisplayName("有空闲无人机时，急救单提交后自动派机，不用排队等受理")
    void urgentGoesFirst() {
        assertEquals("ASSIGNED", submit("AED", TEACHER).getStatus());
    }
}
