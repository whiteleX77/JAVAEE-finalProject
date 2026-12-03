package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Drone;
import com.uav.entity.Finding;
import com.uav.entity.Place;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import com.uav.sim.Plan;
import com.uav.sim.Risk;

import java.util.List;

public interface OrderService {
    record Item(String category, String dept, int weight, String pickup, boolean teacher, boolean urgent,
                String hint) {
    }

    record Choice(Drone drone, Plan plan, Risk risk, String why, List<String> notes) {
    }

    record Option(ServiceOrder order, Drone drone, Risk risk) {
    }

    List<Item> CATALOG = List.of(
            new Item("外卖", "后勤处", 800, null, false, false, "校内饭堂的饭菜，饭堂出餐后起飞"),
            new Item("快递", "后勤处", 1000, "东门快递站", false, false, "快递站代收的小件，不超过 2.7 千克"),
            new Item("药品", "校医室", 300, "校医室", false, false, "常用非处方药，校医审核后配送"),
            new Item("教学资料", "教务处", 1000, "X1 行政中心", true, false, "试卷、教材等，教务处备好后起飞"),
            new Item("实验耗材", "教务处", 1500, "S5 致用楼", true, false, "实验中心出库的小件耗材"),
            new Item("急救包", "校医室", 1200, "校医室", true, true, "紧急物资，提交后直接排在最前"),
            new Item("AED", "校医室", 2000, "校医室", true, true, "自动体外除颤器，紧急物资，提交后直接排在最前"));

    List<Item> catalog(User u);

    List<Place> canteens();

    void submit(ServiceOrder o, User u);

    List<ServiceOrder> mine(int userId);

    ServiceOrder mine(int id, int userId);

    ServiceOrder get(int id);

    int ahead(int id);

    PageInfo<ServiceOrder> page(String status, String category, String dept, String kw, int page);

    void accept(int id, User staff);

    void reject(int id, String note, User staff);

    Choice preview(int id);

    void assign(int id, User staff);

    List<Integer> waiting();

    boolean dispatch(int id);

    void unassign(int id, User staff);

    void takeoff(int id, User staff);

    List<Option> options(int id);

    void preempt(int id, int victimId, String reason, User staff);

    void cancel(int id, User u);

    void receive(int id, User u);

    ServiceOrder aid(Finding f, String category, User staff);

    List<ServiceOrder> byFinding(int findingId);

    void delivered(int missionId);

    void undelivered(int missionId);

    void landed(int missionId, String reason);
}
