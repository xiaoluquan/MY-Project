package com.fanghs.association.bean;

import java.util.Date;

public class Message {

    private int id;
    private String title;
    private String content;
    private int sendUser;
    private int receiveUser;
    private Date createtime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getSendUser() {
        return sendUser;
    }

    public void setSendUser(int sendUser) {
        this.sendUser = sendUser;
    }

    public int getReceiveUser() {
        return receiveUser;
    }

    public void setReceiveUser(int receiveUser) {
        this.receiveUser = receiveUser;
    }

    public Date getCreatetime() {
        return createtime;
    }

    public void setCreatetime(Date createtime) {
        this.createtime = createtime;
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", sendUser=" + sendUser +
                ", receiveUser=" + receiveUser +
                ", createtime=" + createtime +
                '}';
    }
}
