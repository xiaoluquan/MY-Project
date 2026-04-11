package com.fanghs.association.service;

import com.fanghs.association.bean.EstablishAssociation;
import com.fanghs.association.bean.PageInfo;

public interface EstablishAssociationService {

    /**
     * 申请创建新社团
     * @param establishAssociation
     * @return
     */
    int insert(EstablishAssociation establishAssociation);

    /**
     * 分页显示申请列表
     * @param currentPage
     * @return
     */
    PageInfo<EstablishAssociation> findAll(int currentPage);

    /**
     * 修改申请状态
     * @param id
     * @param state
     */
    void updateStateById(int id,int state);

    /**
     * 根据id查询记录
     * @param id
     * @return
     */
    EstablishAssociation selectById(int id);

}
