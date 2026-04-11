package com.fanghs.association.mapper;

import com.fanghs.association.bean.Role;
import com.fanghs.association.bean.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface UserMapper {

    /**
     * 登录
     * @param account
     * @param password
     * @return
     */
    User login(@Param("account") String account, @Param("password") String password);

    /**
     * 添加用户
     * @param user
     * @return
     */
    int insert(User user);

    /**
     * 通过学号查找用户
     * @param account
     * @return
     */
    User getUserByAccount(String account);

    /**
     * 更新用户信息
     * @param user
     * @return
     */
    int updateUser(User user);


    /**
     * 根据社团id查会员
     * @param name
     * @param associationId
     * @return
     */
    List<Map<String, Object>> selectUsers(String name, int associationId);

    /**
     * 查询用户角色列表
     * @param id
     * @return
     */
    List<Role> queryUserRoleList(int id);


    /**
     * 通过id查询用户
     * @param userId
     * @return
     */
    User getUserById(int userId);

    /**
     * 获取总人数
     * @param username
     * @return
     */
    int getTotalCount(String username);

    /**
     * 获取全部用户
     * @param start
     * @param username
     * @return
     */
    List<User> findAll(int start, String username);
}
