package com.aftersale.service;

import com.aftersale.model.SparePart;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SparePartService {

    @Autowired
    private DataStore dataStore;

    public List<SparePart> getAllSpareParts() {
        return new ArrayList<>(dataStore.getSpareParts().values());
    }

    public SparePart getSparePartById(String id) {
        return dataStore.getSpareParts().get(id);
    }

    public SparePart getSparePartByCode(String code) {
        return dataStore.getSpareParts().values().stream()
                .filter(sp -> sp.getPartCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public SparePart createSparePart(SparePart sparePart) {
        sparePart.setId(UUID.randomUUID().toString());
        sparePart.setCreatedAt(LocalDateTime.now());
        sparePart.setUpdatedAt(LocalDateTime.now());
        if (sparePart.getStatus() == null) {
            sparePart.setStatus("正常");
        }
        if (sparePart.getStockQuantity() == null) {
            sparePart.setStockQuantity(0);
        }
        dataStore.getSpareParts().put(sparePart.getId(), sparePart);
        return sparePart;
    }

    public SparePart updateSparePart(String id, SparePart sparePart) {
        SparePart existing = dataStore.getSpareParts().get(id);
        if (existing != null) {
            if (sparePart.getPartCode() != null) {
                existing.setPartCode(sparePart.getPartCode());
            }
            if (sparePart.getPartName() != null) {
                existing.setPartName(sparePart.getPartName());
            }
            if (sparePart.getPartModel() != null) {
                existing.setPartModel(sparePart.getPartModel());
            }
            if (sparePart.getCategory() != null) {
                existing.setCategory(sparePart.getCategory());
            }
            if (sparePart.getStockQuantity() != null) {
                existing.setStockQuantity(sparePart.getStockQuantity());
            }
            if (sparePart.getMinStock() != null) {
                existing.setMinStock(sparePart.getMinStock());
            }
            if (sparePart.getMaxStock() != null) {
                existing.setMaxStock(sparePart.getMaxStock());
            }
            if (sparePart.getUnitPrice() != null) {
                existing.setUnitPrice(sparePart.getUnitPrice());
            }
            if (sparePart.getUnit() != null) {
                existing.setUnit(sparePart.getUnit());
            }
            if (sparePart.getLocation() != null) {
                existing.setLocation(sparePart.getLocation());
            }
            if (sparePart.getStatus() != null) {
                existing.setStatus(sparePart.getStatus());
            }
            existing.setUpdatedAt(LocalDateTime.now());
            dataStore.getSpareParts().put(id, existing);
            return existing;
        }
        return null;
    }

    public boolean allocatePart(String partId, int quantity) {
        SparePart part = getSparePartById(partId);
        if (part == null || part.getStockQuantity() < quantity) {
            return false;
        }
        part.setStockQuantity(part.getStockQuantity() - quantity);
        part.setUpdatedAt(LocalDateTime.now());
        dataStore.getSpareParts().put(partId, part);
        return true;
    }

    public void returnPart(String partId, int quantity) {
        SparePart part = getSparePartById(partId);
        if (part != null) {
            part.setStockQuantity(part.getStockQuantity() + quantity);
            part.setUpdatedAt(LocalDateTime.now());
            dataStore.getSpareParts().put(partId, part);
        }
    }

    public List<SparePart> getLowStockParts() {
        List<SparePart> result = new ArrayList<>();
        for (SparePart part : dataStore.getSpareParts().values()) {
            if (part.getStockQuantity() <= part.getMinStock()) {
                result.add(part);
            }
        }
        return result;
    }

    public List<PurchaseSuggestion> getPurchaseSuggestions() {
        List<PurchaseSuggestion> suggestions = new ArrayList<>();
        for (SparePart part : dataStore.getSpareParts().values()) {
            if (part.getStockQuantity() <= part.getMinStock()) {
                PurchaseSuggestion suggestion = new PurchaseSuggestion();
                suggestion.setPartId(part.getId());
                suggestion.setPartCode(part.getPartCode());
                suggestion.setPartName(part.getPartName());
                suggestion.setCurrentStock(part.getStockQuantity());
                suggestion.setMinStock(part.getMinStock());
                suggestion.setSuggestedQuantity(part.getMaxStock() - part.getStockQuantity());
                suggestion.setUnitPrice(part.getUnitPrice());
                suggestion.setTotalPrice(part.getUnitPrice().multiply(
                        BigDecimal.valueOf(suggestion.getSuggestedQuantity())));
                suggestions.add(suggestion);
            }
        }
        return suggestions;
    }

    public List<TransferSuggestion> getTransferSuggestions() {
        List<TransferSuggestion> suggestions = new ArrayList<>();
        for (SparePart part : dataStore.getSpareParts().values()) {
            if (part.getStockQuantity() <= part.getMinStock()) {
                TransferSuggestion suggestion = new TransferSuggestion();
                suggestion.setPartId(part.getId());
                suggestion.setPartCode(part.getPartCode());
                suggestion.setPartName(part.getPartName());
                suggestion.setCurrentStock(part.getStockQuantity());
                suggestion.setRequiredQuantity(part.getMinStock() - part.getStockQuantity() + 10);
                suggestions.add(suggestion);
            }
        }
        return suggestions;
    }

    public static class PurchaseSuggestion {
        private String partId;
        private String partCode;
        private String partName;
        private Integer currentStock;
        private Integer minStock;
        private Integer suggestedQuantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;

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

        public Integer getCurrentStock() {
            return currentStock;
        }

        public void setCurrentStock(Integer currentStock) {
            this.currentStock = currentStock;
        }

        public Integer getMinStock() {
            return minStock;
        }

        public void setMinStock(Integer minStock) {
            this.minStock = minStock;
        }

        public Integer getSuggestedQuantity() {
            return suggestedQuantity;
        }

        public void setSuggestedQuantity(Integer suggestedQuantity) {
            this.suggestedQuantity = suggestedQuantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }

        public BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }
    }

    public static class TransferSuggestion {
        private String partId;
        private String partCode;
        private String partName;
        private Integer currentStock;
        private Integer requiredQuantity;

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

        public Integer getCurrentStock() {
            return currentStock;
        }

        public void setCurrentStock(Integer currentStock) {
            this.currentStock = currentStock;
        }

        public Integer getRequiredQuantity() {
            return requiredQuantity;
        }

        public void setRequiredQuantity(Integer requiredQuantity) {
            this.requiredQuantity = requiredQuantity;
        }
    }
}
