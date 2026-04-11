package com.fanghs.association.service.impl;

import com.fanghs.association.bean.JoinAssociation;
import com.fanghs.association.mapper.JoinAssociationMapper;
import com.fanghs.association.service.JoinAssociationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class JoinAssociationServiceImpl implements JoinAssociationService {

    @Autowired
    private JoinAssociationMapper joinAssociationMapper;

    @Override
    public List<Map<String, Object>> listByUserId(int id,String condition) {
        return this.joinAssociationMapper.listByUserId(id,condition);
    }

    @Override
    public JoinAssociation getJoinAssociationById(int id) {
        return this.joinAssociationMapper.getJoinAssociationById(id);
    }

    @Override
    public void insertJoinAssociation(int userId, int associationId, int roleId) {
         this.joinAssociationMapper.insertJoinAssociation(userId, associationId, roleId);
    }

    @Override
    public void updateById(JoinAssociation joinAssociation) {
         this.joinAssociationMapper.updateById(joinAssociation);
    }

    @Override
    public JoinAssociation checkJoin(JoinAssociation joinAssociation) {
        return this.joinAssociationMapper.checkJoin(joinAssociation);
    }
}
