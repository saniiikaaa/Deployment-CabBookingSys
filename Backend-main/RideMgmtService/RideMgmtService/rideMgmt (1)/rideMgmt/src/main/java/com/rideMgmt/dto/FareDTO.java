package com.rideMgmt.dto;

public class FareDTO {
    private double fareAmount;
    private String currency;

    // Default constructor
    public FareDTO() {
    }

    // Constructor with fields
    public FareDTO(double fareAmount, String currency) {
        this.fareAmount = fareAmount;
        this.currency = currency;
    }

    // Getter for fareAmount
    public double getFareAmount() {
        return fareAmount;
    }

    // Setter for fareAmount
    public void setFareAmount(double fareAmount) {
        this.fareAmount = fareAmount;
    }

    // Getter for currency
    public String getCurrency() {
        return currency;
    }

    // Setter for currency
    public void setCurrency(String currency) {
        this.currency = currency;
    }
}