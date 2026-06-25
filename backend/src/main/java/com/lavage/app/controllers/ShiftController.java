package com.lavage.app.controllers;

import com.lavage.app.payload.request.ShiftRequest;
import com.lavage.app.payload.response.MessageResponse;
import com.lavage.app.payload.response.ShiftResponse;
import com.lavage.app.service.ShiftService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/shifts")
public class ShiftController {

    @Autowired
    private ShiftService shiftService;

    @PostMapping("")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> createShift(@Valid @RequestBody ShiftRequest request) {
        try {
            ShiftResponse response = shiftService.createShift(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/carwash/{carWashId}")
    public ResponseEntity<List<ShiftResponse>> getShiftsByCarWash(@PathVariable("carWashId") Long carWashId) {
        return ResponseEntity.ok(shiftService.getShiftsByCarWash(carWashId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN_LAVAGE')")
    public ResponseEntity<?> deleteShift(@PathVariable("id") Long id) {
        try {
            shiftService.deleteShift(id);
            return ResponseEntity.ok(new MessageResponse("Shift deleted successfully!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
