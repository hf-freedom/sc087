package com.aftersale.service;

import com.aftersale.model.*;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@Service
public class ReportService {

    @Autowired
    private DataStore dataStore;

    public MonthlyReport generateMonthlyReport(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        List<AftersaleOrder> ordersInMonth = filterOrdersByMonth(startDate, endDate);
        List<AftersaleOrder> completedOrders = filterCompletedOrders(ordersInMonth);
        List<AftersaleOrder> exchangeOrders = filterExchangeOrders(ordersInMonth);

        MonthlyReport report = new MonthlyReport();
        report.setYear(year);
        report.setMonth(month);
        report.setGeneratedAt(LocalDateTime.now());

        report.setTotalOrders(ordersInMonth.size());
        report.setCompletedOrders(completedOrders.size());
        report.setExchangeOrders(exchangeOrders.size());

        if (!ordersInMonth.isEmpty()) {
            double exchangeRate = (double) exchangeOrders.size() / ordersInMonth.size() * 100;
            report.setExchangeRate(BigDecimal.valueOf(exchangeRate).setScale(2, RoundingMode.HALF_UP));
        } else {
            report.setExchangeRate(BigDecimal.ZERO);
        }

        BigDecimal totalRevenue = calculateTotalRevenue(completedOrders);
        report.setTotalRevenue(totalRevenue);

        RepairTimeStats repairTimeStats = calculateRepairTimeStats(completedOrders);
        report.setAvgRepairHours(repairTimeStats.avgHours);
        report.setMinRepairHours(repairTimeStats.minHours);
        report.setMaxRepairHours(repairTimeStats.maxHours);

        List<SparePartConsumption> partsConsumption = calculateSparePartConsumption(startDate, endDate);
        report.setSparePartConsumptions(partsConsumption);

        BigDecimal totalPartsCost = partsConsumption.stream()
                .map(SparePartConsumption::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalPartsCost(totalPartsCost);

        Map<String, Integer> faultCategoryStats = calculateFaultCategoryStats(ordersInMonth);
        report.setFaultCategoryStats(faultCategoryStats);

        Map<String, Integer> stationStats = calculateStationStats(ordersInMonth);
        report.setStationStats(stationStats);

        return report;
    }

    private List<AftersaleOrder> filterOrdersByMonth(LocalDate startDate, LocalDate endDate) {
        List<AftersaleOrder> result = new ArrayList<>();
        for (AftersaleOrder order : dataStore.getOrders().values()) {
            if (order.getCreatedAt() != null) {
                LocalDate orderDate = order.getCreatedAt().toLocalDate();
                if (!orderDate.isBefore(startDate) && !orderDate.isAfter(endDate)) {
                    result.add(order);
                }
            }
        }
        return result;
    }

    private List<AftersaleOrder> filterCompletedOrders(List<AftersaleOrder> orders) {
        List<AftersaleOrder> result = new ArrayList<>();
        for (AftersaleOrder order : orders) {
            if ("已完成".equals(order.getStatus()) && order.getCompletedAt() != null) {
                result.add(order);
            }
        }
        return result;
    }

    private List<AftersaleOrder> filterExchangeOrders(List<AftersaleOrder> orders) {
        List<AftersaleOrder> result = new ArrayList<>();
        for (AftersaleOrder order : orders) {
            if ("换新".equals(order.getRepairType()) && "已完成".equals(order.getStatus())) {
                result.add(order);
            }
        }
        return result;
    }

    private BigDecimal calculateTotalRevenue(List<AftersaleOrder> orders) {
        BigDecimal total = BigDecimal.ZERO;
        for (AftersaleOrder order : orders) {
            if (order.getTotalCost() != null) {
                total = total.add(order.getTotalCost());
            }
        }
        return total;
    }

    private RepairTimeStats calculateRepairTimeStats(List<AftersaleOrder> orders) {
        RepairTimeStats stats = new RepairTimeStats();
        if (orders.isEmpty()) {
            return stats;
        }

        long totalMinutes = 0;
        long minMinutes = Long.MAX_VALUE;
        long maxMinutes = 0;
        int count = 0;

        for (AftersaleOrder order : orders) {
            if (order.getCreatedAt() != null && order.getCompletedAt() != null) {
                long minutes = java.time.Duration.between(order.getCreatedAt(), order.getCompletedAt()).toMinutes();
                totalMinutes += minutes;
                if (minutes < minMinutes) minMinutes = minutes;
                if (minutes > maxMinutes) maxMinutes = minutes;
                count++;
            }
        }

        if (count > 0) {
            stats.avgHours = BigDecimal.valueOf(totalMinutes).divide(BigDecimal.valueOf(60 * count), 2, RoundingMode.HALF_UP);
            stats.minHours = BigDecimal.valueOf(minMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
            stats.maxHours = BigDecimal.valueOf(maxMinutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        }

        return stats;
    }

    private List<SparePartConsumption> calculateSparePartConsumption(LocalDate startDate, LocalDate endDate) {
        Map<String, SparePartConsumption> consumptionMap = new HashMap<>();
        
        for (SparePart part : dataStore.getSpareParts().values()) {
            SparePartConsumption consumption = new SparePartConsumption();
            consumption.setPartId(part.getId());
            consumption.setPartCode(part.getPartCode());
            consumption.setPartName(part.getPartName());
            consumption.setUnitPrice(part.getUnitPrice());
            consumption.setUsedQuantity(0);
            consumptionMap.put(part.getId(), consumption);
        }

        return new ArrayList<>(consumptionMap.values());
    }

    private Map<String, Integer> calculateFaultCategoryStats(List<AftersaleOrder> orders) {
        Map<String, Integer> stats = new HashMap<>();
        for (AftersaleOrder order : orders) {
            String category = order.getFaultCategory() != null ? order.getFaultCategory() : "未分类";
            stats.put(category, stats.getOrDefault(category, 0) + 1);
        }
        return stats;
    }

    private Map<String, Integer> calculateStationStats(List<AftersaleOrder> orders) {
        Map<String, Integer> stats = new HashMap<>();
        for (AftersaleOrder order : orders) {
            String station = order.getStationName() != null ? order.getStationName() : "未分配";
            stats.put(station, stats.getOrDefault(station, 0) + 1);
        }
        return stats;
    }

    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();
        
        stats.setTotalProducts(dataStore.getProducts().size());
        stats.setTotalStations(dataStore.getStations().size());
        stats.setTotalSpareParts(dataStore.getSpareParts().values().stream()
                .mapToInt(SparePart::getStockQuantity).sum());
        stats.setTotalOrders(dataStore.getOrders().size());
        
        long pendingOrders = dataStore.getOrders().values().stream()
                .filter(o -> !"已完成".equals(o.getStatus()) && !"拒保".equals(o.getStatus()))
                .count();
        stats.setPendingOrders((int) pendingOrders);
        
        long completedOrders = dataStore.getOrders().values().stream()
                .filter(o -> "已完成".equals(o.getStatus()))
                .count();
        stats.setCompletedOrders((int) completedOrders);
        
        int lowStockCount = dataStore.getSpareParts().values().stream()
                .filter(p -> p.getStockQuantity() <= p.getMinStock())
                .toArray().length;
        stats.setLowStockParts(lowStockCount);
        
        stats.setActiveCoupons((int) dataStore.getCoupons().values().stream()
                .filter(c -> "已发放".equals(c.getStatus()))
                .count());
        
        return stats;
    }

    public static class RepairTimeStats {
        BigDecimal avgHours = BigDecimal.ZERO;
        BigDecimal minHours = BigDecimal.ZERO;
        BigDecimal maxHours = BigDecimal.ZERO;
    }

    public static class MonthlyReport {
        private int year;
        private int month;
        private LocalDateTime generatedAt;
        private int totalOrders;
        private int completedOrders;
        private int exchangeOrders;
        private BigDecimal exchangeRate;
        private BigDecimal totalRevenue;
        private BigDecimal avgRepairHours;
        private BigDecimal minRepairHours;
        private BigDecimal maxRepairHours;
        private List<SparePartConsumption> sparePartConsumptions;
        private BigDecimal totalPartsCost;
        private Map<String, Integer> faultCategoryStats;
        private Map<String, Integer> stationStats;

        public int getYear() {
            return year;
        }

        public void setYear(int year) {
            this.year = year;
        }

        public int getMonth() {
            return month;
        }

        public void setMonth(int month) {
            this.month = month;
        }

        public LocalDateTime getGeneratedAt() {
            return generatedAt;
        }

        public void setGeneratedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
        }

        public int getTotalOrders() {
            return totalOrders;
        }

        public void setTotalOrders(int totalOrders) {
            this.totalOrders = totalOrders;
        }

        public int getCompletedOrders() {
            return completedOrders;
        }

        public void setCompletedOrders(int completedOrders) {
            this.completedOrders = completedOrders;
        }

        public int getExchangeOrders() {
            return exchangeOrders;
        }

        public void setExchangeOrders(int exchangeOrders) {
            this.exchangeOrders = exchangeOrders;
        }

        public BigDecimal getExchangeRate() {
            return exchangeRate;
        }

        public void setExchangeRate(BigDecimal exchangeRate) {
            this.exchangeRate = exchangeRate;
        }

        public BigDecimal getTotalRevenue() {
            return totalRevenue;
        }

        public void setTotalRevenue(BigDecimal totalRevenue) {
            this.totalRevenue = totalRevenue;
        }

        public BigDecimal getAvgRepairHours() {
            return avgRepairHours;
        }

        public void setAvgRepairHours(BigDecimal avgRepairHours) {
            this.avgRepairHours = avgRepairHours;
        }

        public BigDecimal getMinRepairHours() {
            return minRepairHours;
        }

        public void setMinRepairHours(BigDecimal minRepairHours) {
            this.minRepairHours = minRepairHours;
        }

        public BigDecimal getMaxRepairHours() {
            return maxRepairHours;
        }

        public void setMaxRepairHours(BigDecimal maxRepairHours) {
            this.maxRepairHours = maxRepairHours;
        }

        public List<SparePartConsumption> getSparePartConsumptions() {
            return sparePartConsumptions;
        }

        public void setSparePartConsumptions(List<SparePartConsumption> sparePartConsumptions) {
            this.sparePartConsumptions = sparePartConsumptions;
        }

        public BigDecimal getTotalPartsCost() {
            return totalPartsCost;
        }

        public void setTotalPartsCost(BigDecimal totalPartsCost) {
            this.totalPartsCost = totalPartsCost;
        }

        public Map<String, Integer> getFaultCategoryStats() {
            return faultCategoryStats;
        }

        public void setFaultCategoryStats(Map<String, Integer> faultCategoryStats) {
            this.faultCategoryStats = faultCategoryStats;
        }

        public Map<String, Integer> getStationStats() {
            return stationStats;
        }

        public void setStationStats(Map<String, Integer> stationStats) {
            this.stationStats = stationStats;
        }
    }

    public static class SparePartConsumption {
        private String partId;
        private String partCode;
        private String partName;
        private BigDecimal unitPrice;
        private Integer usedQuantity;

        public String getPartId() {
            return partId;
        }

        public void setPartId(String partId) {
            this.partId = partId;
        }

        public String getPartCode() {
            return partCode;
        }

        public void setPartCode(String partCode) {
            this.partCode = partCode;
        }

        public String getPartName() {
            return partName;
        }

        public void setPartName(String partName) {
            this.partName = partName;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }

        public Integer getUsedQuantity() {
            return usedQuantity;
        }

        public void setUsedQuantity(Integer usedQuantity) {
            this.usedQuantity = usedQuantity;
        }

        public BigDecimal getTotalCost() {
            if (unitPrice == null || usedQuantity == null) {
                return BigDecimal.ZERO;
            }
            return unitPrice.multiply(BigDecimal.valueOf(usedQuantity));
        }
    }

    public static class DashboardStats {
        private int totalProducts;
        private int totalStations;
        private int totalSpareParts;
        private int totalOrders;
        private int pendingOrders;
        private int completedOrders;
        private int lowStockParts;
        private int activeCoupons;

        public int getTotalProducts() {
            return totalProducts;
        }

        public void setTotalProducts(int totalProducts) {
            this.totalProducts = totalProducts;
        }

        public int getTotalStations() {
            return totalStations;
        }

        public void setTotalStations(int totalStations) {
            this.totalStations = totalStations;
        }

        public int getTotalSpareParts() {
            return totalSpareParts;
        }

        public void setTotalSpareParts(int totalSpareParts) {
            this.totalSpareParts = totalSpareParts;
        }

        public int getTotalOrders() {
            return totalOrders;
        }

        public void setTotalOrders(int totalOrders) {
            this.totalOrders = totalOrders;
        }

        public int getPendingOrders() {
            return pendingOrders;
        }

        public void setPendingOrders(int pendingOrders) {
            this.pendingOrders = pendingOrders;
        }

        public int getCompletedOrders() {
            return completedOrders;
        }

        public void setCompletedOrders(int completedOrders) {
            this.completedOrders = completedOrders;
        }

        public int getLowStockParts() {
            return lowStockParts;
        }

        public void setLowStockParts(int lowStockParts) {
            this.lowStockParts = lowStockParts;
        }

        public int getActiveCoupons() {
            return activeCoupons;
        }

        public void setActiveCoupons(int activeCoupons) {
            this.activeCoupons = activeCoupons;
        }
    }
}
