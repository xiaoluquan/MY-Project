package com.fanghs.association.bean;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class Association {

    private int id;
    private String association_name;
    private String description;
    private String notice;
    private String img;
    private int association_type;
    private Date createTime;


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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNotice() {
        return notice;
    }

    public void setNotice(String notice) {
        this.notice = notice;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public int getAssociation_type() {
        return association_type;
    }

    public void setAssociation_type(int association_type) {
        this.association_type = association_type;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Association{" +
                "id=" + id +
                ", association_name='" + association_name + '\'' +
                ", description='" + description + '\'' +
                ", notice='" + notice + '\'' +
                ", img='" + img + '\'' +
                ", association_type=" + association_type +
                ", createTime=" + createTime +
                '}';
    }
}
