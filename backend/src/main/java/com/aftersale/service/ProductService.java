package com.aftersale.service;

import com.aftersale.model.Product;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private DataStore dataStore;

    public List<Product> getAllProducts() {
        return new ArrayList<>(dataStore.getProducts().values());
    }

    public Product getProductById(String id) {
        return dataStore.getProducts().get(id);
    }

    public Product getProductBySerialNumber(String serialNumber) {
        if (serialNumber == null) {
            return null;
        }
        final String targetSn = serialNumber.trim().toUpperCase();
        return dataStore.getProducts().values().stream()
                .filter(p -> p.getSerialNumber() != null && p.getSerialNumber().trim().toUpperCase().equals(targetSn))
                .findFirst()
                .orElse(null);
    }

    public Product createProduct(Product product) {
        product.setId(UUID.randomUUID().toString());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        if (product.getStatus() == null) {
            product.setStatus("正常");
        }
        if (product.getWarrantyStartDate() == null) {
            product.setWarrantyStartDate(product.getPurchaseDate());
        }
        if (product.getWarrantyEndDate() == null && product.getWarrantyMonths() != null) {
            product.setWarrantyEndDate(product.getWarrantyStartDate().plusMonths(product.getWarrantyMonths()));
        }
        dataStore.getProducts().put(product.getId(), product);
        return product;
    }

    public Product updateProduct(String id, Product product) {
        Product existing = dataStore.getProducts().get(id);
        if (existing != null) {
            if (product.getSerialNumber() != null) {
                existing.setSerialNumber(product.getSerialNumber());
            }
            if (product.getProductName() != null) {
                existing.setProductName(product.getProductName());
            }
            if (product.getProductModel() != null) {
                existing.setProductModel(product.getProductModel());
            }
            if (product.getPurchaseDate() != null) {
                existing.setPurchaseDate(product.getPurchaseDate());
            }
            if (product.getWarrantyStartDate() != null) {
                existing.setWarrantyStartDate(product.getWarrantyStartDate());
            }
            if (product.getWarrantyEndDate() != null) {
                existing.setWarrantyEndDate(product.getWarrantyEndDate());
            }
            if (product.getWarrantyPolicy() != null) {
                existing.setWarrantyPolicy(product.getWarrantyPolicy());
            }
            if (product.getWarrantyMonths() != null) {
                existing.setWarrantyMonths(product.getWarrantyMonths());
            }
            if (product.getStatus() != null) {
                existing.setStatus(product.getStatus());
            }
            existing.setUpdatedAt(LocalDateTime.now());
            dataStore.getProducts().put(id, existing);
            return existing;
        }
        return null;
    }

    public boolean checkWarranty(String serialNumber) {
        Product product = getProductBySerialNumber(serialNumber);
        if (product == null) {
            return false;
        }
        LocalDate now = LocalDate.now();
        return !now.isAfter(product.getWarrantyEndDate());
    }

    public String getWarrantyStatus(String serialNumber) {
        Product product = getProductBySerialNumber(serialNumber);
        if (product == null) {
            return "产品不存在";
        }
        LocalDate now = LocalDate.now();
        if (now.isAfter(product.getWarrantyEndDate())) {
            return "已过保";
        }
        if (now.isBefore(product.getWarrantyStartDate())) {
            return "未生效";
        }
        return "在保";
    }
}
