package com.aftersale.service;

import com.aftersale.model.ServiceStation;
import com.aftersale.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class StationService {

    @Autowired
    private DataStore dataStore;

    public List<ServiceStation> getAllStations() {
        return new ArrayList<>(dataStore.getStations().values());
    }

    public ServiceStation getStationById(String id) {
        return dataStore.getStations().get(id);
    }

    public ServiceStation getStationByCode(String code) {
        return dataStore.getStations().values().stream()
                .filter(s -> s.getStationCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public ServiceStation createStation(ServiceStation station) {
        station.setId(UUID.randomUUID().toString());
        station.setCreatedAt(LocalDateTime.now());
        station.setUpdatedAt(LocalDateTime.now());
        if (station.getStatus() == null) {
            station.setStatus("正常营业");
        }
        dataStore.getStations().put(station.getId(), station);
        return station;
    }

    public ServiceStation updateStation(String id, ServiceStation station) {
        ServiceStation existing = dataStore.getStations().get(id);
        if (existing != null) {
            if (station.getStationName() != null) {
                existing.setStationName(station.getStationName());
            }
            if (station.getStationCode() != null) {
                existing.setStationCode(station.getStationCode());
            }
            if (station.getProvince() != null) {
                existing.setProvince(station.getProvince());
            }
            if (station.getCity() != null) {
                existing.setCity(station.getCity());
            }
            if (station.getDistrict() != null) {
                existing.setDistrict(station.getDistrict());
            }
            if (station.getAddress() != null) {
                existing.setAddress(station.getAddress());
            }
            if (station.getContactPerson() != null) {
                existing.setContactPerson(station.getContactPerson());
            }
            if (station.getContactPhone() != null) {
                existing.setContactPhone(station.getContactPhone());
            }
            if (station.getStatus() != null) {
                existing.setStatus(station.getStatus());
            }
            if (station.getLatitude() != null) {
                existing.setLatitude(station.getLatitude());
            }
            if (station.getLongitude() != null) {
                existing.setLongitude(station.getLongitude());
            }
            if (station.getMaxDailyOrders() != null) {
                existing.setMaxDailyOrders(station.getMaxDailyOrders());
            }
            existing.setUpdatedAt(LocalDateTime.now());
            dataStore.getStations().put(id, existing);
            return existing;
        }
        return null;
    }

    public ServiceStation assignStationByAddress(String province, String city, String district) {
        List<ServiceStation> stations = new ArrayList<>(dataStore.getStations().values());
        
        for (ServiceStation station : stations) {
            if ("正常营业".equals(station.getStatus())) {
                if (station.getCity() != null && station.getCity().contains(city != null ? city : "")) {
                    return station;
                }
                if (station.getProvince() != null && station.getProvince().contains(province != null ? province : "")) {
                    return station;
                }
            }
        }
        
        for (ServiceStation station : stations) {
            if ("正常营业".equals(station.getStatus())) {
                return station;
            }
        }
        
        return null;
    }

    public List<ServiceStation> getStationsByProvince(String province) {
        List<ServiceStation> result = new ArrayList<>();
        for (ServiceStation station : dataStore.getStations().values()) {
            if (station.getProvince() != null && station.getProvince().contains(province)) {
                result.add(station);
            }
        }
        return result;
    }
}
