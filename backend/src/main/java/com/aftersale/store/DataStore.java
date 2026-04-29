package com.aftersale.store;

import com.aftersale.model.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {
    private final Map<String, Product> products = new ConcurrentHashMap<>();
    private final Map<String, ServiceStation> stations = new ConcurrentHashMap<>();
    private final Map<String, SparePart> spareParts = new ConcurrentHashMap<>();
    private final Map<String, AftersaleOrder> orders = new ConcurrentHashMap<>();
    private final Map<String, InspectionTask> inspectionTasks = new ConcurrentHashMap<>();
    private final Map<String, ExchangeRecord> exchangeRecords = new ConcurrentHashMap<>();
    private final Map<String, ShippingRecord> shippingRecords = new ConcurrentHashMap<>();
    private final Map<String, CompensationCoupon> coupons = new ConcurrentHashMap<>();
    private final Map<String, WarrantyExtension> warrantyExtensions = new ConcurrentHashMap<>();

    private static int orderCounter = 1;
    private static int couponCounter = 1;

    public Map<String, Product> getProducts() {
        return products;
    }

    public Map<String, ServiceStation> getStations() {
        return stations;
    }

    public Map<String, SparePart> getSpareParts() {
        return spareParts;
    }

    public Map<String, AftersaleOrder> getOrders() {
        return orders;
    }

    public Map<String, InspectionTask> getInspectionTasks() {
        return inspectionTasks;
    }

    public Map<String, ExchangeRecord> getExchangeRecords() {
        return exchangeRecords;
    }

    public Map<String, ShippingRecord> getShippingRecords() {
        return shippingRecords;
    }

    public Map<String, CompensationCoupon> getCoupons() {
        return coupons;
    }

    public Map<String, WarrantyExtension> getWarrantyExtensions() {
        return warrantyExtensions;
    }

    public synchronized String generateOrderNo() {
        return "AS" + String.format("%010d", orderCounter++);
    }

    public synchronized String generateCouponCode() {
        return "CP" + String.format("%08d", couponCounter++);
    }
}
