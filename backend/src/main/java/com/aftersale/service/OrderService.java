package com.aftersale.service;

import com.aftersale.model.*;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private ProductService productService;

    @Autowired
    private StationService stationService;

    public List<AftersaleOrder> getAllOrders() {
        return new ArrayList<>(dataStore.getOrders().values());
    }

    public AftersaleOrder getOrderById(String id) {
        return dataStore.getOrders().get(id);
    }

    public AftersaleOrder getOrderByOrderNo(String orderNo) {
        return dataStore.getOrders().values().stream()
                .filter(o -> o.getOrderNo().equals(orderNo))
                .findFirst()
                .orElse(null);
    }

    public List<AftersaleOrder> getOrdersByStatus(String status) {
        List<AftersaleOrder> result = new ArrayList<>();
        for (AftersaleOrder order : dataStore.getOrders().values()) {
            if (order.getStatus().equals(status)) {
                result.add(order);
            }
        }
        return result;
    }

    public AftersaleOrder submitOrder(AftersaleOrder orderRequest) {
        Product product = productService.getProductBySerialNumber(orderRequest.getSerialNumber());
        if (product == null) {
            throw new RuntimeException("产品不存在，序列号：" + orderRequest.getSerialNumber());
        }

        boolean inWarranty = productService.checkWarranty(orderRequest.getSerialNumber());
        String warrantyStatus = productService.getWarrantyStatus(orderRequest.getSerialNumber());

        ServiceStation station = stationService.assignStationByAddress(
                orderRequest.getProvince(),
                orderRequest.getCity(),
                orderRequest.getDistrict()
        );

        if (station == null) {
            throw new RuntimeException("无法分配维修站，请检查地址信息");
        }

        AftersaleOrder order = new AftersaleOrder();
        order.setId(UUID.randomUUID().toString());
        order.setOrderNo(dataStore.generateOrderNo());
        
        order.setProductId(product.getId());
        order.setSerialNumber(product.getSerialNumber());
        order.setProductName(product.getProductName());
        order.setProductModel(product.getProductModel());
        
        order.setCustomerName(orderRequest.getCustomerName());
        order.setCustomerPhone(orderRequest.getCustomerPhone());
        order.setCustomerEmail(orderRequest.getCustomerEmail());
        order.setProvince(orderRequest.getProvince());
        order.setCity(orderRequest.getCity());
        order.setDistrict(orderRequest.getDistrict());
        order.setAddress(orderRequest.getAddress());
        
        order.setStationId(station.getId());
        order.setStationName(station.getStationName());
        
        order.setFaultDescription(orderRequest.getFaultDescription());
        order.setFaultCategory(orderRequest.getFaultCategory());
        
        order.setInWarranty(inWarranty);
        order.setWarrantyStatus(warrantyStatus);
        
        order.setStatus("待接单");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        order.setCustomerApproved(false);

        dataStore.getOrders().put(order.getId(), order);
        return order;
    }

    public AftersaleOrder acceptOrder(String orderId) {
        AftersaleOrder order = getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"待接单".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，当前状态：" + order.getStatus());
        }

        order.setStatus("检测中");
        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(orderId, order);

        createInspectionTask(order);

        return order;
    }

    private void createInspectionTask(AftersaleOrder order) {
        InspectionTask task = new InspectionTask();
        task.setId(UUID.randomUUID().toString());
        task.setOrderId(order.getId());
        task.setOrderNo(order.getOrderNo());
        task.setSerialNumber(order.getSerialNumber());
        task.setStationId(order.getStationId());
        task.setStationName(order.getStationName());
        task.setTaskStatus("待分配");
        task.setAssignedAt(LocalDateTime.now());
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        dataStore.getInspectionTasks().put(task.getId(), task);
    }

    public AftersaleOrder submitInspectionResult(String orderId, InspectionResult request) {
        AftersaleOrder order = getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"检测中".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，当前状态：" + order.getStatus());
        }

        InspectionTask task = dataStore.getInspectionTasks().values().stream()
                .filter(t -> t.getOrderId().equals(orderId))
                .findFirst()
                .orElse(null);

        if (task != null) {
            task.setAppearanceCheck(request.getAppearanceCheck());
            task.setFunctionalityCheck(request.getFunctionalityCheck());
            task.setFaultDiagnosis(request.getFaultDiagnosis());
            task.setRootCause(request.getRootCause());
            task.setRecommendedAction(request.getRecommendedAction());
            task.setConclusion(request.getConclusion());
            task.setNeedsParts(request.getNeedsParts());
            task.setPartsList(request.getPartsList());
            task.setEstimatedHours(request.getEstimatedHours());
            task.setTaskStatus("已完成");
            task.setCompletedAt(LocalDateTime.now());
            task.setUpdatedAt(LocalDateTime.now());
            dataStore.getInspectionTasks().put(task.getId(), task);
        }

        order.setInspectionResult(request.getFaultDiagnosis());
        order.setInspectionConclusion(request.getConclusion());
        order.setUpdatedAt(LocalDateTime.now());

        String conclusion = request.getConclusion();
        if (conclusion != null) {
            switch (conclusion) {
                case "免费维修":
                    if (order.getInWarranty()) {
                        order.setStatus("待维修");
                        order.setRepairType("免费维修");
                        order.setRepairCost(BigDecimal.ZERO);
                        order.setPartsCost(BigDecimal.ZERO);
                        order.setLaborCost(BigDecimal.ZERO);
                        order.setTotalCost(BigDecimal.ZERO);
                    } else {
                        order.setStatus("待确认");
                        order.setRepairType("付费维修");
                        if (request.getRepairCost() != null) {
                            order.setTotalCost(request.getRepairCost());
                            order.setRepairCost(request.getRepairCost());
                        } else {
                            order.setTotalCost(new BigDecimal("500"));
                            order.setRepairCost(new BigDecimal("500"));
                        }
                    }
                    break;
                case "付费维修":
                    order.setStatus("待确认");
                    order.setRepairType("付费维修");
                    if (request.getRepairCost() != null) {
                        order.setTotalCost(request.getRepairCost());
                        order.setRepairCost(request.getRepairCost());
                    } else {
                        order.setTotalCost(new BigDecimal("800"));
                        order.setRepairCost(new BigDecimal("800"));
                    }
                    break;
                case "换新":
                    order.setStatus("待确认");
                    order.setRepairType("换新");
                    break;
                case "拒保":
                    order.setStatus("拒保");
                    order.setRepairType("拒保");
                    break;
                default:
                    order.setStatus("待确认");
                    break;
            }
        }

        dataStore.getOrders().put(orderId, order);
        return order;
    }

    public AftersaleOrder customerApprove(String orderId, boolean approved) {
        AftersaleOrder order = getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setCustomerApproved(approved);
        order.setApprovedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        if (approved) {
            if ("换新".equals(order.getRepairType())) {
                order.setStatus("换新中");
                createExchangeRecord(order);
            } else {
                order.setStatus("待维修");
            }
        } else {
            order.setStatus("退回中");
        }

        dataStore.getOrders().put(orderId, order);
        return order;
    }

    private void createExchangeRecord(AftersaleOrder order) {
        Product oldProduct = productService.getProductBySerialNumber(order.getSerialNumber());
        
        ExchangeRecord record = new ExchangeRecord();
        record.setId(UUID.randomUUID().toString());
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        
        if (oldProduct != null) {
            record.setOldSerialNumber(oldProduct.getSerialNumber());
            record.setOldProductId(oldProduct.getId());
            record.setOldProductName(oldProduct.getProductName());
            record.setOldProductModel(oldProduct.getProductModel());
        }
        
        record.setExchangeType(order.getInWarranty() ? "免费换新" : "付费换新");
        record.setReason(order.getInspectionResult() != null ? order.getInspectionResult() : "检测结论为换新");
        record.setOldDeviceStatus("待处理");
        record.setStatus("待处理");
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        
        dataStore.getExchangeRecords().put(record.getId(), record);
    }

    public AftersaleOrder startRepair(String orderId) {
        AftersaleOrder order = getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"待维修".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，当前状态：" + order.getStatus());
        }

        order.setStatus("维修中");
        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(orderId, order);
        return order;
    }

    public AftersaleOrder completeRepair(String orderId) {
        AftersaleOrder order = getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"维修中".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不正确，当前状态：" + order.getStatus());
        }

        order.setStatus("待邮寄");
        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(orderId, order);

        createWarrantyExtension(order);

        return order;
    }

    private void createWarrantyExtension(AftersaleOrder order) {
        Product product = productService.getProductBySerialNumber(order.getSerialNumber());
        if (product != null) {
            WarrantyExtension extension = new WarrantyExtension();
            extension.setId(UUID.randomUUID().toString());
            extension.setOrderId(order.getId());
            extension.setOrderNo(order.getOrderNo());
            extension.setProductId(product.getId());
            extension.setSerialNumber(product.getSerialNumber());
            extension.setReason("维修完成保修延长");
            extension.setExtensionMonths(3);
            extension.setOriginalWarrantyEndDate(product.getWarrantyEndDate());
            extension.setNewWarrantyEndDate(product.getWarrantyEndDate().plusMonths(3));
            extension.setStatus("已生效");
            extension.setCreatedAt(LocalDateTime.now());
            extension.setUpdatedAt(LocalDateTime.now());
            dataStore.getWarrantyExtensions().put(extension.getId(), extension);

            product.setWarrantyEndDate(extension.getNewWarrantyEndDate());
            product.setUpdatedAt(LocalDateTime.now());
            dataStore.getProducts().put(product.getId(), product);
        }
    }

    public AftersaleOrder shipOrder(String orderId, ShippingInfo shippingInfo) {
        AftersaleOrder order = getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setShippingMethod(shippingInfo.getShippingMethod());
        order.setTrackingNumber(shippingInfo.getTrackingNumber());
        order.setShippingStatus("已发货");
        order.setShippedAt(LocalDateTime.now());
        order.setStatus("邮寄中");
        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(orderId, order);

        ShippingRecord record = new ShippingRecord();
        record.setId(UUID.randomUUID().toString());
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setShippingType(shippingInfo.getShippingMethod());
        record.setShippingCompany(shippingInfo.getShippingCompany());
        record.setTrackingNumber(shippingInfo.getTrackingNumber());
        record.setReceiverName(order.getCustomerName());
        record.setReceiverPhone(order.getCustomerPhone());
        record.setReceiverAddress(order.getAddress());
        record.setStatus("运输中");
        record.setShippedAt(LocalDateTime.now());
        record.setLost(false);
        record.setCompensated(false);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        dataStore.getShippingRecords().put(record.getId(), record);

        return order;
    }

    public AftersaleOrder completeOrder(String orderId) {
        AftersaleOrder order = getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setStatus("已完成");
        order.setCompletedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(orderId, order);

        ShippingRecord record = dataStore.getShippingRecords().values().stream()
                .filter(r -> r.getOrderId().equals(orderId))
                .findFirst()
                .orElse(null);
        if (record != null) {
            record.setStatus("已签收");
            record.setReceivedAt(LocalDateTime.now());
            record.setUpdatedAt(LocalDateTime.now());
            dataStore.getShippingRecords().put(record.getId(), record);
        }

        return order;
    }

    public static class InspectionResult {
        private String appearanceCheck;
        private String functionalityCheck;
        private String faultDiagnosis;
        private String rootCause;
        private String recommendedAction;
        private String conclusion;
        private Boolean needsParts;
        private String partsList;
        private Integer estimatedHours;
        private BigDecimal repairCost;

        public String getAppearanceCheck() {
            return appearanceCheck;
        }

        public void setAppearanceCheck(String appearanceCheck) {
            this.appearanceCheck = appearanceCheck;
        }

        public String getFunctionalityCheck() {
            return functionalityCheck;
        }

        public void setFunctionalityCheck(String functionalityCheck) {
            this.functionalityCheck = functionalityCheck;
        }

        public String getFaultDiagnosis() {
            return faultDiagnosis;
        }

        public void setFaultDiagnosis(String faultDiagnosis) {
            this.faultDiagnosis = faultDiagnosis;
        }

        public String getRootCause() {
            return rootCause;
        }

        public void setRootCause(String rootCause) {
            this.rootCause = rootCause;
        }

        public String getRecommendedAction() {
            return recommendedAction;
        }

        public void setRecommendedAction(String recommendedAction) {
            this.recommendedAction = recommendedAction;
        }

        public String getConclusion() {
            return conclusion;
        }

        public void setConclusion(String conclusion) {
            this.conclusion = conclusion;
        }

        public Boolean getNeedsParts() {
            return needsParts;
        }

        public void setNeedsParts(Boolean needsParts) {
            this.needsParts = needsParts;
        }

        public String getPartsList() {
            return partsList;
        }

        public void setPartsList(String partsList) {
            this.partsList = partsList;
        }

        public Integer getEstimatedHours() {
            return estimatedHours;
        }

        public void setEstimatedHours(Integer estimatedHours) {
            this.estimatedHours = estimatedHours;
        }

        public BigDecimal getRepairCost() {
            return repairCost;
        }

        public void setRepairCost(BigDecimal repairCost) {
            this.repairCost = repairCost;
        }
    }

    public static class ShippingInfo {
        private String shippingMethod;
        private String shippingCompany;
        private String trackingNumber;

        public String getShippingMethod() {
            return shippingMethod;
        }

        public void setShippingMethod(String shippingMethod) {
            this.shippingMethod = shippingMethod;
        }

        public String getShippingCompany() {
            return shippingCompany;
        }

        public void setShippingCompany(String shippingCompany) {
            this.shippingCompany = shippingCompany;
        }

        public String getTrackingNumber() {
            return trackingNumber;
        }

        public void setTrackingNumber(String trackingNumber) {
            this.trackingNumber = trackingNumber;
        }
    }
}
