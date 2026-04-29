package com.aftersale.controller;

import com.aftersale.model.ServiceStation;
import com.aftersale.service.StationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
@CrossOrigin(origins = "*")
public class StationController {

    @Autowired
    private StationService stationService;

    @GetMapping
    public ResponseEntity<List<ServiceStation>> getAllStations() {
        return ResponseEntity.ok(stationService.getAllStations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceStation> getStationById(@PathVariable String id) {
        ServiceStation station = stationService.getStationById(id);
        if (station == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(station);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ServiceStation> getStationByCode(@PathVariable String code) {
        ServiceStation station = stationService.getStationByCode(code);
        if (station == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(station);
    }

    @GetMapping("/assign")
    public ResponseEntity<ServiceStation> assignStation(
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district) {
        ServiceStation station = stationService.assignStationByAddress(province, city, district);
        if (station == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(station);
    }

    @PostMapping
    public ResponseEntity<ServiceStation> createStation(@RequestBody ServiceStation station) {
        ServiceStation created = stationService.createStation(station);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceStation> updateStation(@PathVariable String id, @RequestBody ServiceStation station) {
        ServiceStation updated = stationService.updateStation(id, station);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }
}
