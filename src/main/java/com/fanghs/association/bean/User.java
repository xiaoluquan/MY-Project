package com.fanghs.association.bean;

import java.util.HashSet;
import java.util.Set;

public class User {

    private int id;
    private String username;
    private String password;
    private String avatar;
    private String account;
    private short sex;
    private String email;
    private String phone;
    private short academy;
    private short mclass;
    private Set<Role> roles = new HashSet<>(0);

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public short getSex() {
        return sex;
    }

    public void setSex(short sex) {
        this.sex = sex;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public short getAcademy() {
        return academy;
    }

    public void setAcademy(short academy) {
        this.academy = academy;
    }

    public short getMclass() {
        return mclass;
    }

    public void setMclass(short mclass) {
        this.mclass = mclass;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", avatar='" + avatar + '\'' +
                ", account='" + account + '\'' +
                ", sex=" + sex +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", academy=" + academy +
                ", mclass=" + mclass +
                '}';
    }
}
