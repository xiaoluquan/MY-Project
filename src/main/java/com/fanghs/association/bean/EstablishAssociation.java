package com.fanghs.association.bean;

import java.util.Date;

public class EstablishAssociation {

    private int id;
    private String association_name;
    private int user_id;
    private String reason;
    private int state;
    private Date apply_time;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAssociation_name() {
        return association_name;
    }

    public void setAssociation_name(String association_name) {
        this.association_name = association_name;
    }

    public int getUser_id() {
        return user_id;
    }

    public void setUser_id(int user_id) {
        this.user_id = user_id;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public Date getApply_time() {
        return apply_time;
    }

    public void setApply_time(Date apply_time) {
        this.apply_time = apply_time;
    }

    @Override
    public String toString() {
        return "EstablishAssociation{" +
                "id=" + id +
                ", association_name='" + association_name + '\'' +
                ", user_id=" + user_id +
                ", reason=" + reason +
                ", state=" + state +
                ", apply_time=" + apply_time +
                '}';
    }
}
