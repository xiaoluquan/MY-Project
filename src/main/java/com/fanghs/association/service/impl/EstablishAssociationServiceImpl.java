package com.fanghs.association.service.impl;

import com.fanghs.association.bean.EstablishAssociation;
import com.fanghs.association.bean.PageInfo;
import com.fanghs.association.bean.User;
import com.fanghs.association.mapper.EstablishAssociationMapper;
import com.fanghs.association.service.EstablishAssociationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstablishAssociationServiceImpl implements EstablishAssociationService {

    @Autowired
    private EstablishAssociationMapper establishAssociationMapper;

    @Override
    public int insert(EstablishAssociation establishAssociation) {
        EstablishAssociation i = this.establishAssociationMapper.check(establishAssociation);
        if (i==null){
            return this.establishAssociationMapper.insert(establishAssociation);
        }else {
            return -1;
        }
    }

    @Override
    public PageInfo<EstablishAssociation> findAll(int currentPage) {
        PageInfo<EstablishAssociation> pageInfo = new PageInfo<>();
        pageInfo.setSize(3);
        //获取总条数
        double totalCounts = this.establishAssociationMapper.getTotalCount();
        pageInfo.setTotalCounts(totalCounts);
        //获取总页数
        int totalPage = (int) Math.ceil(totalCounts/3);
        pageInfo.setTotalPage(totalPage);
        if(currentPage<1){
            pageInfo.setCurrentPage(1);
        }else if (currentPage>totalPage){
            pageInfo.setCurrentPage(totalPage);
        }else {
            pageInfo.setCurrentPage(currentPage);
        }
        int start = (pageInfo.getCurrentPage()-1)*3;
        if(start<0){
            start=0;
        }
        List<EstablishAssociation> establishAssociationList = this.establishAssociationMapper.findAll(start);
        pageInfo.setList(establishAssociationList);
        return pageInfo;
    }

    @Override
    public void updateStateById(int id, int state) {
        this.establishAssociationMapper.updateStateById(id, state);
    }

    @Override
    public EstablishAssociation selectById(int id) {
        return this.establishAssociationMapper.selectById(id);
    }

}
