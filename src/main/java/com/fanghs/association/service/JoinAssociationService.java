package com.fanghs.association.service;

import com.fanghs.association.bean.JoinAssociation;

import java.util.List;
import java.util.Map;

public interface JoinAssociationService {

    List<Map<String, Object>> listByUserId(int id,String condition);

    JoinAssociation getJoinAssociationById(int id);

    void insertJoinAssociation(int userId,int associationId, int roleId);

    void updateById(JoinAssociation joinAssociation);

    JoinAssociation checkJoin(JoinAssociation joinAssociation);
}
