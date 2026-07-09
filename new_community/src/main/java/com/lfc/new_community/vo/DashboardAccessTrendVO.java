package com.lfc.new_community.vo;

import lombok.Data;

import java.util.List;

@Data
public class DashboardAccessTrendVO {

    private List<String> dates;

    private List<Long> inData;

    private List<Long> outData;

    public List<String> getXAxis() {
        return this.dates;
    }

    public void setXAxis(List<String> xAxis) {
        this.dates = xAxis;
    }

    public List<Long> getInList() {
        return this.inData;
    }

    public void setInList(List<Long> inList) {
        this.inData = inList;
    }

    public List<Long> getOutList() {
        return this.outData;
    }

    public void setOutList(List<Long> outList) {
        this.outData = outList;
    }
}
