package com.aftersale.controller;

import com.aftersale.model.CompensationCoupon;
import com.aftersale.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@CrossOrigin(origins = "*")
public class CouponController {

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @GetMapping
    public ResponseEntity<List<CompensationCoupon>> getAllCoupons() {
        return ResponseEntity.ok(scheduledTaskService.getAllCompensationCoupons());
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<CompensationCoupon>> getCouponsByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(scheduledTaskService.getCompensationCouponsByOrderId(orderId));
    }

    @PostMapping("/{id}/use")
    public ResponseEntity<?> useCoupon(@PathVariable String id) {
        try {
            CompensationCoupon coupon = scheduledTaskService.useCoupon(id);
            if (coupon == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(coupon);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/expire")
    public ResponseEntity<?> expireCoupon(@PathVariable String id) {
        try {
            CompensationCoupon coupon = scheduledTaskService.expireCoupon(id);
            if (coupon == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(coupon);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
