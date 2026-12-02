package com.uav.dao;

import com.uav.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserDao {
    User findByUsername(String username);

    User get(int id);

    List<User> find(@Param("kw") String kw, @Param("role") String role, @Param("enabled") Boolean enabled);

    List<User> staff(String dept);

    int insert(User u);

    int update(User u);

    int setPlace(@Param("id") int id, @Param("placeId") Integer placeId);

    int setPassword(@Param("id") int id, @Param("password") String password, @Param("salt") String salt);

    int setEnabled(@Param("id") int id, @Param("enabled") boolean enabled);

    int countByUsername(String username);

    int countAdmins();
}
