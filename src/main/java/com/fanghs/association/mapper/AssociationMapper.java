package com.fanghs.association.mapper;

import com.fanghs.association.bean.Association;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface AssociationMapper {

    /**
     * 获取所有社团
     * @param condition
     * @return
     */
    List<Map<String, Object>> associationList(@Param("condition") String condition);

    /**
     * 获取社团信息
     * @param id
     * @return
     */
    List<Map<String, Object>> queryAssociationInfo(@Param("id") Integer id);


    /**
     * 根据类型查询社团
     * @param typeId
     * @param condition
     * @return
     */
    List<Map<String, Object>> associationListWithTypeId(@Param("typeId")int typeId, @Param("condition") String condition);

    /**
     * 获取社团名称和id
     * @return
     */
    /**
     * 获取所有社团名称和id
     * @return
     */
    List<Map<String, Object>> getAllAssociationNameWithId();

    /**
     * 获取总数
     * @return
     */
    int getTotalCount();

    /**
     * 获取所有社团
     * @param condition
     * @param clubCategory
     * @return
     */
    List<Map<String, Object>> allAssociation(String condition, String clubCategory);


    /**
     * 获取用户社团
     * @param id
     * @param condition
     * @return
     */
    List<Map<String, Object>> getUserAssociation(int id,String condition);

    /**
     * 获取用户管理的社团
     * @param id
     * @return
     */
    List<Map<String, Object>> userManagerActivity(int id);

    /**
     * 通过社团名称得到社团id
     * @param name
     * @return
     */
    Association getAssociationIdByName(String name);

    /**
     * 通过id获取社团
     * @param id
     * @return
     */
    Association getAssociationIdById(int id);


    /**
     * 添加社团
     * @param association
     * @return
     */
    int insertAssociation(Association association);

    /**
     * 更新社团信息
     * @param association
     */
    void updateAssociation(Association association);

    /**
     * 获取某个社团的管理员id列表
     * @param associationId
     * @return
     */
    List<Integer> getAssociationAdministratorId(int associationId);



}
