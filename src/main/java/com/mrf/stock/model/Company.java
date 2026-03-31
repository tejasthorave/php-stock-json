package com.mrf.stock.model;

import java.util.List;

public class Company {
    private String name;
    private String symbol;
    private String industry;
    private String exchange;
    private Integer foundedYear;
    private String headquarters;
    private String website;
    private List<Stock> stocks;

    public Company() {}

    public Company(String name, String symbol, String industry, String exchange,
                   Integer foundedYear, String headquarters, String website, List<Stock> stocks) {
        this.name = name;
        this.symbol = symbol;
        this.industry = industry;
        this.exchange = exchange;
        this.foundedYear = foundedYear;
        this.headquarters = headquarters;
        this.website = website;
        this.stocks = stocks;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public Integer getFoundedYear() {
        return foundedYear;
    }

    public void setFoundedYear(Integer foundedYear) {
        this.foundedYear = foundedYear;
    }

    public String getHeadquarters() {
        return headquarters;
    }

    public void setHeadquarters(String headquarters) {
        this.headquarters = headquarters;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public List<Stock> getStocks() {
        return stocks;
    }

    public void setStocks(List<Stock> stocks) {
        this.stocks = stocks;
    }

    @Override
    public String toString() {
        return "Company{" +
                "name='" + name + '\'' +
                ", symbol='" + symbol + '\'' +
                ", industry='" + industry + '\'' +
                ", exchange='" + exchange + '\'' +
                ", foundedYear=" + foundedYear +
                ", headquarters='" + headquarters + '\'' +
                ", website='" + website + '\'' +
                ", stocks=" + stocks +
                '}';
    }
}
