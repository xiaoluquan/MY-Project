package com.fanghs.association.service;

import com.fanghs.association.bean.*;

import java.util.List;
import java.util.Map;

public interface UserService {

    User login(String account, String password);

    int insert(User user);

    User getUserByAccount(String account);

    int updateUser(User user);

    List<Map<String, Object>> selectUsers(String name, int associationId);

    List<Role> queryUserRoleList(int id);

    int insert(JoinActivity joinActivity);

    int insert(JoinAssociation joinAssociation);

    User getUserById(int userId);

//    PageInfo<User> findAll(int currentPage, String username);
}
