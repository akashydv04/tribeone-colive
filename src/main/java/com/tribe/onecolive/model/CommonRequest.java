package com.tribe.onecolive.model;

public class CommonRequest {
    private String id;

    public CommonRequest() {
    }

    public CommonRequest(String id) {
        this.id = id;
    }

    public String getPropertyId() {
        return id;
    }

    public void setPropertyId(String id) {
        this.id = id;
    }
}
