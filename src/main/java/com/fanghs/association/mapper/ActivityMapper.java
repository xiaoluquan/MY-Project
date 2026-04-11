package com.fanghs.association.mapper;

import com.fanghs.association.bean.Activity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface ActivityMapper {

    /**
     * 获取活动列表
     * @param id 社团id
     * @param condition 模糊查询
     * @param beginTime  开始时间
     * @return
     */
    List<Map<String, Object>> activity_association(@Param("id") int id, @Param("condition") String condition,@Param("beginTime") String beginTime);


    /**
     * 发布活动
     * @param activity
     * @return
     */
    int insert(Activity activity);

    /**
     * 获取用户活动列表
     * @param userId
     * @param condition
     * @param beginTime
     * @return
     */
    List<Map<String, Object>> getUserActivity(int userId,String condition,String beginTime);


    /**
     * 获取活动申请列表
     * @param condition
     * @return
     */
    List<Map<String, Object>> getApplyList(String condition);

    /**
     *根据id获取活动
     * @param id
     * @return
     */
    Activity selectById(int id);

    /**
     * 通过id修改活动状态
     * @param id
     * @param activityState
     */
    void updateActivityStateById(int id,int activityState);

    /**
     * 获取活动总数
     */
    int getTotalCount();


}
