package com.fanghs.association.bean;

import java.util.Date;

public class JoinAssociation {

    private int id;
    private int associationId;
    private int userId;
    private int state;
    private Date applyTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAssociationId() {
        return associationId;
    }

    public void setAssociationId(int associationId) {
        this.associationId = associationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    @Override
    public String toString() {
        return "JoinAssociation{" +
                "id=" + id +
                ", associationId=" + associationId +
                ", userId=" + userId +
                ", state=" + state +
                ", applyTime=" + applyTime +
                '}';
    }
}
