package com.uav.service.impl;

import com.uav.dao.FindingDao;
import com.uav.dao.MissionDao;
import com.uav.dao.OrderDao;
import com.uav.entity.Finding;
import com.uav.entity.Mission;
import com.uav.entity.ServiceOrder;
import com.uav.entity.Todo;
import com.uav.entity.User;
import com.uav.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class TodoServiceImpl implements TodoService {
    @Autowired
    private MissionDao missionDao;
    @Autowired
    private OrderDao orderDao;
    @Autowired
    private FindingDao findingDao;

    @Override
    public List<Todo> takeoffs(User me) {
        List<Todo> list = new ArrayList<>();
        for (Mission m : missionDao.find(null, "PENDING", null, null)) {
            if (m.getOrderId() == null) {
                list.add(new Todo(m.getCode(), "/missions/" + m.getId(), m.getType(), m.getTypeName(), false,
                        m.getStatus(), m.getDroneCode(), m.getName(), "计划起飞", m.getPlanTime(), null, true,
                        "/missions/" + m.getId() + "/start", "派发", null, null));
                continue;
            }
            ServiceOrder o = orderDao.get(m.getOrderId());
            list.add(new Todo(o.getCode(), "/orders/" + o.getId(), m.getType(), o.getCategory(), o.getUrgent(),
                    o.getStatus(), m.getDroneCode(), o.getPickupName() + " 到 " + o.getTargetName(), "派机",
                    o.getAssignedAt(), o.getDept(), mine(me, o.getDept()), "/orders/" + o.getId() + "/takeoff",
                    "备好货，起飞", null, null));
        }
        list.sort(Comparator.comparing((Todo t) -> !t.urgent()).thenComparing(t -> !"DELIVERY".equals(t.type()))
                .thenComparing(Todo::since));
        return list;
    }

    @Override
    public List<Todo> orders(User me) {
        List<Todo> list = new ArrayList<>();
        for (ServiceOrder o : orderDao.find("WAIT", null, null, null)) {
            boolean fresh = "SUBMITTED".equals(o.getStatus());
            list.add(new Todo(o.getCode(), "/orders/" + o.getId(), "DELIVERY", o.getCategory(), o.getUrgent(),
                    o.getStatus(), o.getStatusName(), o.getPickupName() + " 到 " + o.getTargetName(),
                    fresh ? o.getUserName() + " 提交" : o.getNote() == null ? "等空闲无人机" : o.getNote(),
                    fresh ? o.getCreatedAt() : null, o.getDept(), mine(me, o.getDept()),
                    "/orders/" + o.getId() + (fresh ? "/accept" : "/assign"), fresh ? "受理" : "派机",
                    null, null));
        }
        return list;
    }

    @Override
    public List<Todo> reports(User me) {
        List<Todo> list = new ArrayList<>();
        for (Finding f : findingDao.find(null, "OPEN", null, null, "PUBLIC", null)) {
            boolean fresh = "NEW".equals(f.getStatus());
            String sub = fresh ? f.getReporterName() + " 上报" : f.getArrivedAt() != null
                    ? f.getVerifyDrone() + " 到达现场，请填核实结果" : f.getVerifyDrone() + " 正在飞往现场";
            list.add(new Todo("#" + f.getId(), "/findings/" + f.getId(), "VERIFY", f.getCategory(), f.getUrgent(),
                    f.getStatus(), f.getStatusName(), f.getDescription(), sub, fresh ? f.getCreatedAt() : f.getArrivedAt(),
                    f.getDept(), mine(me, f.getDept()), fresh ? "/findings/" + f.getId() + "/verify" : null,
                    fresh ? "派机核实" : f.getArrivedAt() != null ? "填核实结果" : null, f.getX(), f.getY()));
        }
        return list;
    }

    @Override
    public int countOrders(User me) {
        return orderDao.countTodo(me.isAdmin() ? null : me.getDept());
    }

    @Override
    public int countReports(User me) {
        return findingDao.countOpen(me.isAdmin() ? null : me.getDept());
    }

    private static boolean mine(User me, String dept) {
        return me.isAdmin() || dept.equals(me.getDept());
    }
}
