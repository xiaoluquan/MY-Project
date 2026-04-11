package com.fanghs.association.bean;

import java.util.Date;

public class JoinActivity {

    private int id;
    private int activityId;
    private int userId;
    private Date applyTime;
    private int state;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getActivityId() {
        return activityId;
    }

    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "JoinActivity{" +
                "id=" + id +
                ", activityId=" + activityId +
                ", userId=" + userId +
                ", applyTime=" + applyTime +
                ", state=" + state +
                '}';
    }
}
