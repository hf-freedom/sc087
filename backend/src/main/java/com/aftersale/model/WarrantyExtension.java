package com.aftersale.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class WarrantyExtension {
    private String id;
    private String orderId;
    private String orderNo;
    private String productId;
    private String serialNumber;
    private String reason;
    private Integer extensionMonths;
    private LocalDate originalWarrantyEndDate;
    private LocalDate newWarrantyEndDate;
    private String status;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WarrantyExtension() {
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

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getExtensionMonths() {
        return extensionMonths;
    }

    public void setExtensionMonths(Integer extensionMonths) {
        this.extensionMonths = extensionMonths;
    }

    public LocalDate getOriginalWarrantyEndDate() {
        return originalWarrantyEndDate;
    }

    public void setOriginalWarrantyEndDate(LocalDate originalWarrantyEndDate) {
        this.originalWarrantyEndDate = originalWarrantyEndDate;
    }

    public LocalDate getNewWarrantyEndDate() {
        return newWarrantyEndDate;
    }

    public void setNewWarrantyEndDate(LocalDate newWarrantyEndDate) {
        this.newWarrantyEndDate = newWarrantyEndDate;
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
}
