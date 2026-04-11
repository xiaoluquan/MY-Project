package com.fanghs.association.bean;

import java.util.Date;

public class Activity {

    private int id;
    private String activity_name;
    private Date activity_start_time;
    private Date activity_end_time;
    private String activity_place;
    private int activity_person_id;
    private int association_id;
    private int activity_state;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getActivity_name() {
        return activity_name;
    }

    public void setActivity_name(String activity_name) {
        this.activity_name = activity_name;
    }

    public Date getActivity_start_time() {
        return activity_start_time;
    }

    public void setActivity_start_time(Date activity_start_time) {
        this.activity_start_time = activity_start_time;
    }

    public Date getActivity_end_time() {
        return activity_end_time;
    }

    public void setActivity_end_time(Date activity_end_time) {
        this.activity_end_time = activity_end_time;
    }

    public String getActivity_place() {
        return activity_place;
    }

    public void setActivity_place(String activity_place) {
        this.activity_place = activity_place;
    }

    public int getActivity_person_id() {
        return activity_person_id;
    }

    public void setActivity_person_id(int activity_person_id) {
        this.activity_person_id = activity_person_id;
    }

    public int getAssociation_id() {
        return association_id;
    }

    public void setAssociation_id(int association_id) {
        this.association_id = association_id;
    }

    public int getActivity_state() {
        return activity_state;
    }

    public void setActivity_state(int activity_state) {
        this.activity_state = activity_state;
    }

    @Override
    public String toString() {
        return "Activity{" +
                "id=" + id +
                ", activity_name='" + activity_name + '\'' +
                ", activity_start_time=" + activity_start_time +
                ", activity_end_time=" + activity_end_time +
                ", activity_place='" + activity_place + '\'' +
                ", activity_person_id=" + activity_person_id +
                ", association_id=" + association_id +
                ", activity_state=" + activity_state +
                '}';
    }
}
