package com.fanghs.association.service;

import com.fanghs.association.bean.Association;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface AssociationService {

    List<Map<String, Object>> associationList(@Param("condition") String condition);

    List<Map<String, Object>> queryAssociationInfo(int id);

    List<Map<String, Object>> associationListWithTypeId(@Param("typeId")int typeId, @Param("condition") String condition);

    List<Map<String, Object>> getAllAssociationNameWithId();

    List<Map<String, Object>> allAssociation(String condition, String clubCategory);

    List<Map<String, Object>> getUserAssociation(int id,String condition);

    List<Map<String, Object>> userManagerActivity(int id);

    Association getAssociationIdByName(String name);

    Association getAssociationIdById(int id);

    int insertAssociation(Association association);

    void updateAssociation(Association association);

    List<Integer> getAssociationAdministratorId(int associationId);
}
