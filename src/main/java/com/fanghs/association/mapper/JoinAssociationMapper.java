package com.fanghs.association.mapper;

import com.fanghs.association.bean.JoinAssociation;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface JoinAssociationMapper {


    /**
     * 申请加入社团
     * @param joinAssociation
     * @return
     */
    int insert(JoinAssociation joinAssociation);


    /**
     * 判断是否是社团成员
     * @param joinAssociation
     * @return
     */
    JoinAssociation check(JoinAssociation joinAssociation);

    /**
     * 获取用户管理的申请列表
     * @return
     */
    List<Map<String, Object>> listByUserId(int id,String condition);

    /**
     * 通过id查询记录
     * @param id
     * @return
     */
    JoinAssociation getJoinAssociationById(int id);

    /**
     * 通过申请，插入数据到t_user_association
     * @param userId
     * @param associationId
     * @param roleId
     * @return
     */
    void insertJoinAssociation(int userId,int associationId, int roleId);

    /**
     * 更新申请记录
     * @param joinAssociation
     * @return
     */
    void updateById(JoinAssociation joinAssociation);

    /**
     * 获取申请记录总数
     */
    int getTotalCount();


    /**
     * 判断是否重复提交申请
     * @param joinAssociation
     * @return
     */
    JoinAssociation checkJoin(JoinAssociation joinAssociation);




}
