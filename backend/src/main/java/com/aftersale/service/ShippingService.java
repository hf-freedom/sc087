package com.aftersale.service;

import com.aftersale.model.ShippingRecord;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ShippingService {

    @Autowired
    private DataStore dataStore;

    public List<ShippingRecord> getAllShippingRecords() {
        return new ArrayList<>(dataStore.getShippingRecords().values());
    }

    public ShippingRecord getShippingRecordById(String id) {
        return dataStore.getShippingRecords().get(id);
    }

    public ShippingRecord getShippingRecordByTrackingNumber(String trackingNumber) {
        return dataStore.getShippingRecords().values().stream()
                .filter(s -> s.getTrackingNumber().equals(trackingNumber))
                .findFirst()
                .orElse(null);
    }

    public List<ShippingRecord> getShippingRecordsByOrderId(String orderId) {
        List<ShippingRecord> result = new ArrayList<>();
        for (ShippingRecord record : dataStore.getShippingRecords().values()) {
            if (record.getOrderId().equals(orderId)) {
                result.add(record);
            }
        }
        return result;
    }

    public ShippingRecord updateShippingStatus(String id, String status) {
        ShippingRecord record = getShippingRecordById(id);
        if (record == null) {
            throw new RuntimeException("邮寄记录不存在");
        }
        record.setStatus(status);
        record.setUpdatedAt(LocalDateTime.now());
        
        if ("已签收".equals(status)) {
            record.setReceivedAt(LocalDateTime.now());
        } else if ("已退回".equals(status)) {
            record.setReturnedAt(LocalDateTime.now());
        }
        
        dataStore.getShippingRecords().put(id, record);
        return record;
    }

    public ShippingRecord reportLost(String id, String reason, BigDecimal compensationAmount) {
        ShippingRecord record = getShippingRecordById(id);
        if (record == null) {
            throw new RuntimeException("邮寄记录不存在");
        }
        
        record.setLost(true);
        record.setLostReason(reason);
        record.setReportedLostAt(LocalDateTime.now());
        record.setStatus("已丢失");
        record.setUpdatedAt(LocalDateTime.now());
        
        if (compensationAmount != null) {
            record.setCompensationAmount(compensationAmount);
        }
        
        dataStore.getShippingRecords().put(id, record);
        
        if (compensationAmount != null && compensationAmount.compareTo(BigDecimal.ZERO) > 0) {
            createCompensationForLost(record, compensationAmount);
        }
        
        return record;
    }

    private void createCompensationForLost(ShippingRecord record, BigDecimal amount) {
        com.aftersale.model.CompensationCoupon coupon = new com.aftersale.model.CompensationCoupon();
        coupon.setId(UUID.randomUUID().toString());
        coupon.setCouponCode(dataStore.generateCouponCode());
        coupon.setOrderId(record.getOrderId());
        coupon.setOrderNo(record.getOrderNo());
        coupon.setReason("邮寄丢失赔付");
        coupon.setType("赔付券");
        coupon.setAmount(amount);
        coupon.setMinSpend(BigDecimal.ZERO);
        coupon.setValidFrom(LocalDateTime.now());
        coupon.setValidTo(LocalDateTime.now().plusMonths(12));
        coupon.setStatus("待发放");
        coupon.setCustomerName(record.getReceiverName());
        coupon.setCustomerPhone(record.getReceiverPhone());
        coupon.setCreatedAt(LocalDateTime.now());
        coupon.setUpdatedAt(LocalDateTime.now());
        dataStore.getCoupons().put(coupon.getId(), coupon);
        
        record.setCompensated(true);
        record.setCompensationStatus("已生成赔付");
        record.setUpdatedAt(LocalDateTime.now());
        dataStore.getShippingRecords().put(record.getId(), record);
    }

    public List<ShippingRecord> getLostShipments() {
        List<ShippingRecord> result = new ArrayList<>();
        for (ShippingRecord record : dataStore.getShippingRecords().values()) {
            if (Boolean.TRUE.equals(record.getLost())) {
                result.add(record);
            }
        }
        return result;
    }

    public List<ShippingRecord> getPendingCompensation() {
        List<ShippingRecord> result = new ArrayList<>();
        for (ShippingRecord record : dataStore.getShippingRecords().values()) {
            if (Boolean.TRUE.equals(record.getLost()) && !Boolean.TRUE.equals(record.getCompensated())) {
                result.add(record);
            }
        }
        return result;
    }
}
