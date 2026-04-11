package com.fanghs.association.mapper;

import com.fanghs.association.bean.Activity;
import com.fanghs.association.bean.EstablishAssociation;

import java.util.List;

public interface EstablishAssociationMapper {


    /**
     * 申请创建新社团
     * @param establishAssociation
     * @return
     */
    int insert(EstablishAssociation establishAssociation);


    /**
     * 判断是否重复申请
     * @param establishAssociation
     * @return
     */
    EstablishAssociation check(EstablishAssociation establishAssociation);

    /**
     * 获取未处理总数
     * @return
     */
    int getTotalCount();

    /**
     * 获取未处理的申请列表
     * @param start
     * @return
     */
    List<EstablishAssociation> findAll(int start);

    /**
     * 通过id修改申请状态
     * @param id
     * @param state
     */
    void updateStateById(int id,int state);

    /**
     * 根据id获取记录
     * @param id
     * @return
     */
    EstablishAssociation selectById(int id);
}
