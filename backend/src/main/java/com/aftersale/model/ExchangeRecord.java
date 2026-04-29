package com.aftersale.model;

import java.time.LocalDateTime;

public class ExchangeRecord {
    private String id;
    private String orderId;
    private String orderNo;
    private String oldSerialNumber;
    private String oldProductId;
    private String oldProductName;
    private String oldProductModel;
    private String newSerialNumber;
    private String newProductId;
    private String newProductName;
    private String newProductModel;
    private String oldDeviceStatus;
    private String reason;
    private String exchangeType;
    private String status;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    public ExchangeRecord() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getOldSerialNumber() {
        return oldSerialNumber;
    }

    public void setOldSerialNumber(String oldSerialNumber) {
        this.oldSerialNumber = oldSerialNumber;
    }

    public String getOldProductId() {
        return oldProductId;
    }

    public void setOldProductId(String oldProductId) {
        this.oldProductId = oldProductId;
    }

    public String getOldProductName() {
        return oldProductName;
    }

    public void setOldProductName(String oldProductName) {
        this.oldProductName = oldProductName;
    }

    public String getOldProductModel() {
        return oldProductModel;
    }

    public void setOldProductModel(String oldProductModel) {
        this.oldProductModel = oldProductModel;
    }

    public String getNewSerialNumber() {
        return newSerialNumber;
    }

    public void setNewSerialNumber(String newSerialNumber) {
        this.newSerialNumber = newSerialNumber;
    }

    public String getNewProductId() {
        return newProductId;
    }

    public void setNewProductId(String newProductId) {
        this.newProductId = newProductId;
    }

    public String getNewProductName() {
        return newProductName;
    }

    public void setNewProductName(String newProductName) {
        this.newProductName = newProductName;
    }

    public String getNewProductModel() {
        return newProductModel;
    }

    public void setNewProductModel(String newProductModel) {
        this.newProductModel = newProductModel;
    }

    public String getOldDeviceStatus() {
        return oldDeviceStatus;
    }

    public void setOldDeviceStatus(String oldDeviceStatus) {
        this.oldDeviceStatus = oldDeviceStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getExchangeType() {
        return exchangeType;
    }

    public void setExchangeType(String exchangeType) {
        this.exchangeType = exchangeType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
