package com.uav.service;

import com.uav.entity.Todo;
import com.uav.entity.User;

import java.util.List;

public interface TodoService {
    List<Todo> takeoffs(User me);

    List<Todo> orders(User me);

    List<Todo> reports(User me);

    int countOrders(User me);

    int countReports(User me);
}
