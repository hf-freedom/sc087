package com.aftersale.service;

import com.aftersale.model.*;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ExchangeService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private ProductService productService;

    public List<ExchangeRecord> getAllExchangeRecords() {
        return new ArrayList<>(dataStore.getExchangeRecords().values());
    }

    public ExchangeRecord getExchangeRecordById(String id) {
        return dataStore.getExchangeRecords().get(id);
    }

    public List<ExchangeRecord> getExchangeRecordsByOrderId(String orderId) {
        List<ExchangeRecord> result = new ArrayList<>();
        for (ExchangeRecord record : dataStore.getExchangeRecords().values()) {
            if (record.getOrderId().equals(orderId)) {
                result.add(record);
            }
        }
        return result;
    }

    public ExchangeRecord processExchange(String orderId, ExchangeRequest request) {
        AftersaleOrder order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"换新中".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，当前状态：" + order.getStatus());
        }

        Product oldProduct = productService.getProductBySerialNumber(order.getSerialNumber());
        Product newProduct = productService.getProductBySerialNumber(request.getNewSerialNumber());

        if (newProduct == null) {
            throw new RuntimeException("新设备不存在，序列号：" + request.getNewSerialNumber());
        }

        if (!"正常".equals(newProduct.getStatus())) {
            throw new RuntimeException("新设备状态不正确，当前状态：" + newProduct.getStatus());
        }

        ExchangeRecord record = getExchangeRecordsByOrderId(orderId).stream()
                .findFirst()
                .orElse(null);

        if (record == null) {
            record = new ExchangeRecord();
            record.setId(UUID.randomUUID().toString());
            record.setOrderId(order.getId());
            record.setOrderNo(order.getOrderNo());
            
            if (oldProduct != null) {
                record.setOldSerialNumber(oldProduct.getSerialNumber());
                record.setOldProductId(oldProduct.getId());
                record.setOldProductName(oldProduct.getProductName());
                record.setOldProductModel(oldProduct.getProductModel());
            }
            record.setCreatedAt(LocalDateTime.now());
        }
        
        record.setNewSerialNumber(newProduct.getSerialNumber());
        record.setNewProductId(newProduct.getId());
        record.setNewProductName(newProduct.getProductName());
        record.setNewProductModel(newProduct.getProductModel());
        record.setOldDeviceStatus(request.getOldDeviceStatus());
        record.setReason(request.getReason() != null ? request.getReason() : record.getReason());
        record.setNote(request.getNote() != null ? request.getNote() : record.getNote());
        record.setStatus("处理中");
        record.setUpdatedAt(LocalDateTime.now());

        dataStore.getExchangeRecords().put(record.getId(), record);

        if (oldProduct != null) {
            oldProduct.setStatus(request.getOldDeviceStatus());
            oldProduct.setUpdatedAt(LocalDateTime.now());
            dataStore.getProducts().put(oldProduct.getId(), oldProduct);
        }

        newProduct.setStatus("已发放");
        newProduct.setUpdatedAt(LocalDateTime.now());
        dataStore.getProducts().put(newProduct.getId(), newProduct);

        order.setStatus("待邮寄");
        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(orderId, order);

        return record;
    }

    public ExchangeRecord updateOldDeviceStatus(String recordId, String status) {
        ExchangeRecord record = getExchangeRecordById(recordId);
        if (record == null) {
            throw new RuntimeException("换新记录不存在");
        }

        record.setOldDeviceStatus(status);
        record.setUpdatedAt(LocalDateTime.now());
        dataStore.getExchangeRecords().put(recordId, record);

        Product oldProduct = productService.getProductBySerialNumber(record.getOldSerialNumber());
        if (oldProduct != null) {
            oldProduct.setStatus(status);
            oldProduct.setUpdatedAt(LocalDateTime.now());
            dataStore.getProducts().put(oldProduct.getId(), oldProduct);
        }

        return record;
    }

    public ExchangeRecord completeExchange(String recordId) {
        ExchangeRecord record = getExchangeRecordById(recordId);
        if (record == null) {
            throw new RuntimeException("换新记录不存在");
        }

        record.setStatus("已完成");
        record.setCompletedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        dataStore.getExchangeRecords().put(recordId, record);

        return record;
    }

    public static class ExchangeRequest {
        private String newSerialNumber;
        private String oldDeviceStatus;
        private String reason;
        private String note;

        public String getNewSerialNumber() {
            return newSerialNumber;
        }

        public void setNewSerialNumber(String newSerialNumber) {
            this.newSerialNumber = newSerialNumber;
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

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }
}
