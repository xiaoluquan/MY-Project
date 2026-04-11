package com.fanghs.association.service;

import com.fanghs.association.bean.Activity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
public interface ActivityService {

    List<Map<String, Object>> activity_association(@Param("id") int id, @Param("condition") String condition,@Param("beginTime") String beginTime);

    int insert(Activity activity);

    List<Map<String, Object>> getUserActivity(int userId,String condition,String beginTime);

    List<Map<String, Object>> getApplyList(String condition);

    Activity selectById(int id);

    void updateActivityStateById(int id,int activityState);
}
