package com.aftersale.service;

import com.aftersale.model.AftersaleOrder;
import com.aftersale.model.CompensationCoupon;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ScheduledTaskService {

    @Autowired
    private DataStore dataStore;

    private static final int OVERDUE_HOURS = 48;
    private static final BigDecimal COMPENSATION_AMOUNT = new BigDecimal("50");

    @Scheduled(fixedRate = 3600000)
    public void checkOverdueRepairs() {
        List<AftersaleOrder> overdueOrders = findOverdueOrders();
        
        for (AftersaleOrder order : overdueOrders) {
            if (!hasCompensation(order.getId())) {
                createCompensationCoupon(order);
            }
        }
    }

    private List<AftersaleOrder> findOverdueOrders() {
        List<AftersaleOrder> result = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (AftersaleOrder order : dataStore.getOrders().values()) {
            if ("维修中".equals(order.getStatus()) && order.getUpdatedAt() != null) {
                long hours = ChronoUnit.HOURS.between(order.getUpdatedAt(), now);
                if (hours > OVERDUE_HOURS) {
                    result.add(order);
                }
            }
        }
        return result;
    }

    private boolean hasCompensation(String orderId) {
        return dataStore.getCoupons().values().stream()
                .anyMatch(c -> c.getOrderId().equals(orderId) && "维修超时补偿".equals(c.getReason()));
    }

    private void createCompensationCoupon(AftersaleOrder order) {
        CompensationCoupon coupon = new CompensationCoupon();
        coupon.setId(UUID.randomUUID().toString());
        coupon.setCouponCode(dataStore.generateCouponCode());
        coupon.setOrderId(order.getId());
        coupon.setOrderNo(order.getOrderNo());
        coupon.setReason("维修超时补偿");
        coupon.setType("补偿券");
        coupon.setAmount(COMPENSATION_AMOUNT);
        coupon.setMinSpend(BigDecimal.ZERO);
        coupon.setValidFrom(LocalDateTime.now());
        coupon.setValidTo(LocalDateTime.now().plusMonths(3));
        coupon.setStatus("已发放");
        coupon.setCustomerName(order.getCustomerName());
        coupon.setCustomerPhone(order.getCustomerPhone());
        coupon.setIssuedAt(LocalDateTime.now());
        coupon.setCreatedAt(LocalDateTime.now());
        coupon.setUpdatedAt(LocalDateTime.now());
        
        dataStore.getCoupons().put(coupon.getId(), coupon);
    }

    public List<CompensationCoupon> getCompensationCouponsByOrderId(String orderId) {
        List<CompensationCoupon> result = new ArrayList<>();
        for (CompensationCoupon coupon : dataStore.getCoupons().values()) {
            if (coupon.getOrderId().equals(orderId)) {
                result.add(coupon);
            }
        }
        return result;
    }

    public List<CompensationCoupon> getAllCompensationCoupons() {
        return new ArrayList<>(dataStore.getCoupons().values());
    }

    public CompensationCoupon useCoupon(String couponId) {
        CompensationCoupon coupon = dataStore.getCoupons().get(couponId);
        if (coupon != null && "已发放".equals(coupon.getStatus())) {
            coupon.setStatus("已使用");
            coupon.setUsedAt(LocalDateTime.now());
            coupon.setUpdatedAt(LocalDateTime.now());
            dataStore.getCoupons().put(couponId, coupon);
            return coupon;
        }
        return null;
    }

    public CompensationCoupon expireCoupon(String couponId) {
        CompensationCoupon coupon = dataStore.getCoupons().get(couponId);
        if (coupon != null && LocalDateTime.now().isAfter(coupon.getValidTo())) {
            coupon.setStatus("已过期");
            coupon.setUpdatedAt(LocalDateTime.now());
            dataStore.getCoupons().put(couponId, coupon);
            return coupon;
        }
        return null;
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void checkExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        for (CompensationCoupon coupon : dataStore.getCoupons().values()) {
            if ("已发放".equals(coupon.getStatus()) && now.isAfter(coupon.getValidTo())) {
                coupon.setStatus("已过期");
                coupon.setUpdatedAt(now);
                dataStore.getCoupons().put(coupon.getId(), coupon);
            }
        }
    }
}
