package com.fanghs.association.mapper;

import com.fanghs.association.bean.JoinActivity;

public interface JoinActivityMapper {

    /**
     * 加入活动
     * @param joinActivity
     * @return
     */
    int insert(JoinActivity joinActivity);

    /**
     * 判断是否参加该活动
     * @param joinActivity
     * @return
     */
    JoinActivity check(JoinActivity joinActivity);
}
