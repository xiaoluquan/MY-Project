package com.fanghs.association.service.impl;

import com.fanghs.association.bean.Association;
import com.fanghs.association.mapper.AssociationMapper;
import com.fanghs.association.service.AssociationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
@Service
public class AssociationServiceImpl implements AssociationService {

    @Autowired
    private AssociationMapper associationMapper;

    @Override
    public List<Map<String, Object>> associationList(String condition) {
        return this.associationMapper.associationList(condition);
    }

    @Override
    public List<Map<String, Object>> queryAssociationInfo(int id) {
        return this.associationMapper.queryAssociationInfo(id);
    }

    @Override
    public List<Map<String, Object>> associationListWithTypeId(int typeId, String condition) {
        return this.associationMapper.associationListWithTypeId(typeId, condition);
    }

    @Override
    public List<Map<String, Object>> getAllAssociationNameWithId() {
        return this.associationMapper.getAllAssociationNameWithId();
    }

    @Override
    public List<Map<String, Object>> allAssociation(String condition, String clubCategory) {
        return this.associationMapper.allAssociation(condition,clubCategory);
    }

    @Override
    public List<Map<String, Object>> getUserAssociation(int id, String condition) {
        return this.associationMapper.getUserAssociation(id, condition);
    }

    @Override
    public List<Map<String, Object>> userManagerActivity(int id) {
        return this.associationMapper.userManagerActivity(id);
    }

    @Override
    public Association getAssociationIdByName(String name) {
        return this.associationMapper.getAssociationIdByName(name);
    }

    @Override
    public Association getAssociationIdById(int id) {
        return this.associationMapper.getAssociationIdById(id);
    }

    @Override
    public int insertAssociation(Association association) {
        return this.associationMapper.insertAssociation(association);
    }

    @Override
    public void updateAssociation(Association association) {
        this.associationMapper.updateAssociation(association);
    }

    @Override
    public List<Integer> getAssociationAdministratorId(int associationId) {
        return this.associationMapper.getAssociationAdministratorId(associationId);
    }

}
