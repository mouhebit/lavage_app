package com.lavage.app.controllers;

import com.lavage.app.payload.request.WashTypeRequest;
import com.lavage.app.payload.response.MessageResponse;
import com.lavage.app.payload.response.WashTypeResponse;
import com.lavage.app.service.WashTypeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/washtypes")
public class WashTypeController {

    @Autowired
    private WashTypeService washTypeService;

    @PostMapping("")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> createWashType(@Valid @RequestBody WashTypeRequest request) {
        try {
            WashTypeResponse response = washTypeService.createWashType(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/carwash/{carWashId}")
    public ResponseEntity<List<WashTypeResponse>> getWashTypesByCarWash(@PathVariable("carWashId") Long carWashId) {
        return ResponseEntity.ok(washTypeService.getWashTypesByCarWash(carWashId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> deleteWashType(@PathVariable("id") Long id) {
        try {
            washTypeService.deleteWashType(id);
            return ResponseEntity.ok(new MessageResponse("Wash Type deleted successfully!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
