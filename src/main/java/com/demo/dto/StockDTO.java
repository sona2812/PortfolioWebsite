package com.demo.dto;

import com.demo.model.Stock;

public class StockDTO {

    private Long id;
    private String symbol;
    private String companyName;
    private Double currentPrice;
    private Double changePercent;
    private Integer quantity;
    private Double totalValue;

    // Default constructor
    public StockDTO() {
    }

    // Constructor to initialize all fields
    public StockDTO(Long id, String symbol, String companyName, Double currentPrice, Double changePercent,
            Integer quantity,
            Double totalValue) {
        this.id = id;
        this.symbol = symbol;
        this.companyName = companyName;
        this.currentPrice = currentPrice;
        this.changePercent = changePercent;
        this.quantity = quantity;
        this.totalValue = totalValue;
    }

    // Old Constructor for backward compatibility
    public StockDTO(Long id, String symbol, String companyName, Double currentPrice, Integer quantity,
            Double totalValue) {
        this.id = id;
        this.symbol = symbol;
        this.companyName = companyName;
        this.currentPrice = currentPrice;
        this.quantity = quantity;
        this.totalValue = totalValue;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Double getChangePercent() {
        return changePercent;
    }

    public void setChangePercent(Double changePercent) {
        this.changePercent = changePercent;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getTotalValue() {
        return totalValue;
    }

    public void setTotalValue(Double totalValue) {
        this.totalValue = totalValue;
    }

    // Convert a Stock entity to a StockDTO
    public static StockDTO fromEntity(Stock stock) {
        double price = stock.getCurrentPrice() != null ? stock.getCurrentPrice() : 0.0;
        int qty = stock.getQuantity() != null ? stock.getQuantity() : 0;
        Double totalValue = price * qty;

        return new StockDTO(stock.getId(), stock.getSymbol(), stock.getCompanyName(), stock.getCurrentPrice(),
                stock.getChangePercent(),
                stock.getQuantity(), totalValue);
    }

    // Convert a StockDTO to a Stock entity (optional, for updates)
    public Stock toEntity() {
        Stock stock = new Stock();
        if (this.id != null) {
            stock.setId(this.id);
        }
        stock.setSymbol(this.symbol);
        stock.setCompanyName(this.companyName);
        stock.setCurrentPrice(this.currentPrice);
        stock.setChangePercent(this.changePercent);
        stock.setQuantity(this.quantity);
        return stock;
    }

    @Override
    public String toString() {
        return "StockDTO{" +
                "id=" + id +
                ", symbol='" + symbol + '\'' +
                ", companyName='" + companyName + '\'' +
                ", currentPrice=" + currentPrice +
                ", quantity=" + quantity +
                ", totalValue=" + totalValue +
                '}';
    }
}
