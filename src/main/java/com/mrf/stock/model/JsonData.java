package com.mrf.stock.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JsonData {
    @JsonProperty("company")
    private Company company;

    public JsonData() {}

    public JsonData(Company company) {
        this.company = company;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    @Override
    public String toString() {
        return "JsonData{" +
                "company=" + company +
                '}';
    }
}
