package com.aftersale.store;

import com.aftersale.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private DataStore dataStore;

    @Override
    public void run(String... args) {
        initProducts();
        initStations();
        initSpareParts();
    }

    private void initProducts() {
        Product p1 = new Product();
        p1.setId(UUID.randomUUID().toString());
        p1.setSerialNumber("SN001");
        p1.setProductName("智能手机 Pro 15");
        p1.setProductModel("Pro-15-256G");
        p1.setPurchaseDate(LocalDate.of(2026, 1, 15));
        p1.setWarrantyStartDate(LocalDate.of(2026, 1, 15));
        p1.setWarrantyEndDate(LocalDate.of(2027, 1, 14));
        p1.setWarrantyPolicy("标准保修 - 1年");
        p1.setWarrantyMonths(12);
        p1.setStatus("正常");
        p1.setCreatedAt(LocalDateTime.now());
        p1.setUpdatedAt(LocalDateTime.now());
        dataStore.getProducts().put(p1.getId(), p1);

        Product p2 = new Product();
        p2.setId(UUID.randomUUID().toString());
        p2.setSerialNumber("SN002");
        p2.setProductName("笔记本电脑 Air 13");
        p2.setProductModel("Air-13-512G");
        p2.setPurchaseDate(LocalDate.of(2025, 3, 20));
        p2.setWarrantyStartDate(LocalDate.of(2025, 3, 20));
        p2.setWarrantyEndDate(LocalDate.of(2027, 3, 19));
        p2.setWarrantyPolicy("高级保修 - 2年");
        p2.setWarrantyMonths(24);
        p2.setStatus("正常");
        p2.setCreatedAt(LocalDateTime.now());
        p2.setUpdatedAt(LocalDateTime.now());
        dataStore.getProducts().put(p2.getId(), p2);

        Product p3 = new Product();
        p3.setId(UUID.randomUUID().toString());
        p3.setSerialNumber("SN003");
        p3.setProductName("智能手表 Ultra");
        p3.setProductModel("Watch-Ultra-1");
        p3.setPurchaseDate(LocalDate.of(2026, 2, 1));
        p3.setWarrantyStartDate(LocalDate.of(2026, 2, 1));
        p3.setWarrantyEndDate(LocalDate.of(2027, 1, 31));
        p3.setWarrantyPolicy("标准保修 - 1年");
        p3.setWarrantyMonths(12);
        p3.setStatus("正常");
        p3.setCreatedAt(LocalDateTime.now());
        p3.setUpdatedAt(LocalDateTime.now());
        dataStore.getProducts().put(p3.getId(), p3);

        Product p4 = new Product();
        p4.setId(UUID.randomUUID().toString());
        p4.setSerialNumber("SN004");
        p4.setProductName("平板电脑 Pro 12");
        p4.setProductModel("Pad-Pro-12-1T");
        p4.setPurchaseDate(LocalDate.of(2025, 9, 10));
        p4.setWarrantyStartDate(LocalDate.of(2025, 9, 10));
        p4.setWarrantyEndDate(LocalDate.of(2027, 9, 9));
        p4.setWarrantyPolicy("延保服务 - 2年");
        p4.setWarrantyMonths(24);
        p4.setStatus("正常");
        p4.setCreatedAt(LocalDateTime.now());
        p4.setUpdatedAt(LocalDateTime.now());
        dataStore.getProducts().put(p4.getId(), p4);

        Product p5 = new Product();
        p5.setId(UUID.randomUUID().toString());
        p5.setSerialNumber("SN005");
        p5.setProductName("无线耳机 Max");
        p5.setProductModel("Headphones-Max");
        p5.setPurchaseDate(LocalDate.of(2026, 3, 5));
        p5.setWarrantyStartDate(LocalDate.of(2026, 3, 5));
        p5.setWarrantyEndDate(LocalDate.of(2027, 3, 4));
        p5.setWarrantyPolicy("标准保修 - 1年");
        p5.setWarrantyMonths(12);
        p5.setStatus("正常");
        p5.setCreatedAt(LocalDateTime.now());
        p5.setUpdatedAt(LocalDateTime.now());
        dataStore.getProducts().put(p5.getId(), p5);
    }

    private void initStations() {
        ServiceStation s1 = new ServiceStation();
        s1.setId(UUID.randomUUID().toString());
        s1.setStationName("北京朝阳维修中心");
        s1.setStationCode("ST-BJ-001");
        s1.setProvince("北京市");
        s1.setCity("北京市");
        s1.setDistrict("朝阳区");
        s1.setAddress("朝阳区建国路88号");
        s1.setContactPerson("张经理");
        s1.setContactPhone("010-12345678");
        s1.setStatus("正常营业");
        s1.setLatitude(39.9042);
        s1.setLongitude(116.4074);
        s1.setMaxDailyOrders(50);
        s1.setCreatedAt(LocalDateTime.now());
        s1.setUpdatedAt(LocalDateTime.now());
        dataStore.getStations().put(s1.getId(), s1);

        ServiceStation s2 = new ServiceStation();
        s2.setId(UUID.randomUUID().toString());
        s2.setStationName("上海浦东维修中心");
        s2.setStationCode("ST-SH-001");
        s2.setProvince("上海市");
        s2.setCity("上海市");
        s2.setDistrict("浦东新区");
        s2.setAddress("浦东新区陆家嘴环路100号");
        s2.setContactPerson("李经理");
        s2.setContactPhone("021-87654321");
        s2.setStatus("正常营业");
        s2.setLatitude(31.2304);
        s2.setLongitude(121.4737);
        s2.setMaxDailyOrders(60);
        s2.setCreatedAt(LocalDateTime.now());
        s2.setUpdatedAt(LocalDateTime.now());
        dataStore.getStations().put(s2.getId(), s2);

        ServiceStation s3 = new ServiceStation();
        s3.setId(UUID.randomUUID().toString());
        s3.setStationName("广州天河维修中心");
        s3.setStationCode("ST-GZ-001");
        s3.setProvince("广东省");
        s3.setCity("广州市");
        s3.setDistrict("天河区");
        s3.setAddress("天河区体育西路50号");
        s3.setContactPerson("王经理");
        s3.setContactPhone("020-11223344");
        s3.setStatus("正常营业");
        s3.setLatitude(23.1291);
        s3.setLongitude(113.2644);
        s3.setMaxDailyOrders(45);
        s3.setCreatedAt(LocalDateTime.now());
        s3.setUpdatedAt(LocalDateTime.now());
        dataStore.getStations().put(s3.getId(), s3);

        ServiceStation s4 = new ServiceStation();
        s4.setId(UUID.randomUUID().toString());
        s4.setStationName("深圳南山维修中心");
        s4.setStationCode("ST-SZ-001");
        s4.setProvince("广东省");
        s4.setCity("深圳市");
        s4.setDistrict("南山区");
        s4.setAddress("南山区科技园南路88号");
        s4.setContactPerson("赵经理");
        s4.setContactPhone("0755-55667788");
        s4.setStatus("正常营业");
        s4.setLatitude(22.5431);
        s4.setLongitude(114.0579);
        s4.setMaxDailyOrders(55);
        s4.setCreatedAt(LocalDateTime.now());
        s4.setUpdatedAt(LocalDateTime.now());
        dataStore.getStations().put(s4.getId(), s4);
    }

    private void initSpareParts() {
        SparePart sp1 = new SparePart();
        sp1.setId(UUID.randomUUID().toString());
        sp1.setPartCode("SP-DISP-001");
        sp1.setPartName("手机屏幕总成");
        sp1.setPartModel("DISP-PRO15-OLED");
        sp1.setCategory("显示屏");
        sp1.setStockQuantity(25);
        sp1.setMinStock(10);
        sp1.setMaxStock(100);
        sp1.setUnitPrice(new BigDecimal("1299.00"));
        sp1.setUnit("个");
        sp1.setLocation("A-01-01");
        sp1.setStatus("正常");
        sp1.setCreatedAt(LocalDateTime.now());
        sp1.setUpdatedAt(LocalDateTime.now());
        dataStore.getSpareParts().put(sp1.getId(), sp1);

        SparePart sp2 = new SparePart();
        sp2.setId(UUID.randomUUID().toString());
        sp2.setPartCode("SP-BATT-001");
        sp2.setPartName("手机电池");
        sp2.setPartModel("BATT-PRO15-4000");
        sp2.setCategory("电池");
        sp2.setStockQuantity(50);
        sp2.setMinStock(20);
        sp2.setMaxStock(200);
        sp2.setUnitPrice(new BigDecimal("399.00"));
        sp2.setUnit("个");
        sp2.setLocation("A-02-01");
        sp2.setStatus("正常");
        sp2.setCreatedAt(LocalDateTime.now());
        sp2.setUpdatedAt(LocalDateTime.now());
        dataStore.getSpareParts().put(sp2.getId(), sp2);

        SparePart sp3 = new SparePart();
        sp3.setId(UUID.randomUUID().toString());
        sp3.setPartCode("SP-CAM-001");
        sp3.setPartName("后置摄像头模块");
        sp3.setPartModel("CAM-PRO15-48M");
        sp3.setCategory("摄像头");
        sp3.setStockQuantity(15);
        sp3.setMinStock(5);
        sp3.setMaxStock(50);
        sp3.setUnitPrice(new BigDecimal("599.00"));
        sp3.setUnit("个");
        sp3.setLocation("A-03-01");
        sp3.setStatus("正常");
        sp3.setCreatedAt(LocalDateTime.now());
        sp3.setUpdatedAt(LocalDateTime.now());
        dataStore.getSpareParts().put(sp3.getId(), sp3);

        SparePart sp4 = new SparePart();
        sp4.setId(UUID.randomUUID().toString());
        sp4.setPartCode("SP-KEYB-001");
        sp4.setPartName("笔记本键盘");
        sp4.setPartModel("KEYB-AIR13-CH");
        sp4.setCategory("输入设备");
        sp4.setStockQuantity(10);
        sp4.setMinStock(3);
        sp4.setMaxStock(30);
        sp4.setUnitPrice(new BigDecimal("299.00"));
        sp4.setUnit("个");
        sp4.setLocation("B-01-01");
        sp4.setStatus("正常");
        sp4.setCreatedAt(LocalDateTime.now());
        sp4.setUpdatedAt(LocalDateTime.now());
        dataStore.getSpareParts().put(sp4.getId(), sp4);

        SparePart sp5 = new SparePart();
        sp5.setId(UUID.randomUUID().toString());
        sp5.setPartCode("SP-MB-001");
        sp5.setPartName("笔记本主板");
        sp5.setPartModel("MB-AIR13-I5");
        sp5.setCategory("主板");
        sp5.setStockQuantity(5);
        sp5.setMinStock(2);
        sp5.setMaxStock(10);
        sp5.setUnitPrice(new BigDecimal("2599.00"));
        sp5.setUnit("个");
        sp5.setLocation("B-02-01");
        sp5.setStatus("正常");
        sp5.setCreatedAt(LocalDateTime.now());
        sp5.setUpdatedAt(LocalDateTime.now());
        dataStore.getSpareParts().put(sp5.getId(), sp5);
    }
}
