package com.fanghs.association.bean;

import java.util.List;

public class PageInfo<T> {
    private List<T> list;
    private int size;
    private int totalPage;
//    private int totalCounts;
    private double totalCounts;
    private int currentPage;

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getTotalPage() {
        return totalPage;
    }

    public void setTotalPage(int totalPage) {
        this.totalPage = totalPage;
    }

    public double getTotalCounts() {
        return totalCounts;
    }

    public void setTotalCounts(double totalCounts) {
        this.totalCounts = totalCounts;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    @Override
    public String toString() {
        return "PageInfo{" +
                "list=" + list +
                ", size=" + size +
                ", totalPage=" + totalPage +
                ", totalCounts=" + totalCounts +
                ", currentPage=" + currentPage +
                '}';
    }
}
