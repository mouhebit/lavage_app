package com.lavage.app.controllers;

import com.lavage.app.payload.request.CarWashRequest;
import com.lavage.app.payload.response.CarWashResponse;
import com.lavage.app.service.CarWashService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/carwashes")
public class CarWashController {

    @Autowired
    private CarWashService carWashService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<CarWashResponse> createCarWash(@Valid @RequestBody CarWashRequest request) {
        CarWashResponse response = carWashService.createCarWash(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CarWashResponse>> getAllCarWashes() {
        return ResponseEntity.ok(carWashService.getAllCarWashes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarWashResponse> getCarWashById(@PathVariable Long id) {
        return ResponseEntity.ok(carWashService.getCarWashById(id));
    }
    
    @GetMapping("/admin/{adminId}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<CarWashResponse>> getCarWashesByAdmin(@PathVariable Long adminId) {
        return ResponseEntity.ok(carWashService.getCarWashesByAdmin(adminId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<CarWashResponse> updateCarWash(@PathVariable Long id, @Valid @RequestBody CarWashRequest request) {
        return ResponseEntity.ok(carWashService.updateCarWash(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteCarWash(@PathVariable Long id) {
        carWashService.deleteCarWash(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/washtypes")
    public ResponseEntity<List<com.lavage.app.models.WashType>> getWashTypes(@PathVariable Long id) {
        return ResponseEntity.ok(carWashService.getWashTypesByCarWashId(id));
    }
}
