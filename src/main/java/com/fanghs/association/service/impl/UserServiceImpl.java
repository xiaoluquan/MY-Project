package com.fanghs.association.service.impl;

import com.fanghs.association.bean.*;
import com.fanghs.association.mapper.JoinActivityMapper;
import com.fanghs.association.mapper.JoinAssociationMapper;
import com.fanghs.association.mapper.UserMapper;
import com.fanghs.association.service.UserService;
import org.apache.ibatis.jdbc.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JoinActivityMapper joinActivityMapper;

    @Autowired
    private JoinAssociationMapper joinAssociationMapper;

    @Override
    public User login(String account, String password) {
        return userMapper.login(account,password);
    }

    @Override
    public int insert(User user) {
        User user1 = this.userMapper.getUserByAccount(user.getAccount());
        if (user1==null){
            return this.userMapper.insert(user);
        }else {
            return -1;
        }
    }

    @Override
    public User getUserByAccount(String account) {
        return this.userMapper.getUserByAccount(account);
    }

    @Override
    public int updateUser(User user) {
        return this.userMapper.updateUser(user);
    }

    @Override
    public List<Map<String, Object>> selectUsers(String name, int associationId) {
        return this.userMapper.selectUsers(name,associationId);
    }

    @Override
    public List<Role> queryUserRoleList(int id) {
        return this.userMapper.queryUserRoleList(id);
    }

    /**
     * 参加活动
     * @param joinActivity
     * @return
     */
    @Override
    public int insert(JoinActivity joinActivity) {
        JoinActivity i = this.joinActivityMapper.check(joinActivity);
        if (i==null){
            return this.joinActivityMapper.insert(joinActivity);
        }else {
            return -1;
        }
    }

    /**
     * 申请加入社团
     * @param joinAssociation
     * @return
     */
    @Override
    public int insert(JoinAssociation joinAssociation) {
        JoinAssociation i = this.joinAssociationMapper.check(joinAssociation);
        if (i==null){
            return this.joinAssociationMapper.insert(joinAssociation);
        }else {
            return -1;
        }
    }

    @Override
    public User getUserById(int userId) {
        return this.userMapper.getUserById(userId);
    }

//    @Override
//    public PageInfo<User> findAll(int currentPage, String username) {
//        PageInfo<User> pageInfo = new PageInfo<>();
//        pageInfo.setSize(5);
//        //获取总条数
//        int totalCounts = this.userMapper.getTotalCount(username);
//        pageInfo.setTotalCounts(totalCounts);
//        //获取总页数
//        int totalPage = (int)Math.ceil(totalCounts/5);
//        pageInfo.setTotalPage(totalPage);
//        if(currentPage<1){
//            pageInfo.setCurrentPage(1);
//        }else if (currentPage>totalPage){
//            pageInfo.setCurrentPage(totalPage);
//        }else {
//            pageInfo.setCurrentPage(currentPage);
//        }
//        int start = (pageInfo.getCurrentPage()-1)*5;
//        if(start<0){
//            start=0;
//        }
//        List<User> userList = this.userMapper.findAll(start,username);
//        pageInfo.setList(userList);
//        return pageInfo;
//    }


}
