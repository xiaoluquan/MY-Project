package com.fanghs.association.service.impl;

import com.fanghs.association.bean.Activity;
import com.fanghs.association.mapper.ActivityMapper;
import com.fanghs.association.service.ActivityService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Override
    public List<Map<String, Object>> activity_association(int id, String condition, String beginTime) {
        return this.activityMapper.activity_association(id, condition,beginTime);
    }

    @Override
    public int insert(Activity activity) {
        return activityMapper.insert(activity);
    }

    @Override
    public List<Map<String, Object>> getUserActivity(int userId, String condition, String beginTime) {
        return this.activityMapper.getUserActivity(userId, condition, beginTime);
    }

    @Override
    public List<Map<String, Object>> getApplyList(String condition) {
        return this.activityMapper.getApplyList(condition);
    }

    @Override
    public Activity selectById(int id) {
        return this.activityMapper.selectById(id);
    }

    @Override
    public void updateActivityStateById(int id, int activityState) {
        this.activityMapper.updateActivityStateById(id, activityState);
    }
}
