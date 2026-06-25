package com.lavage.app.service;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.Shift;
import com.lavage.app.payload.request.ShiftRequest;
import com.lavage.app.payload.response.ShiftResponse;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.ShiftRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShiftService {

    @Autowired
    private ShiftRepository shiftRepository;

    @Autowired
    private CarWashRepository carWashRepository;

    public ShiftResponse createShift(ShiftRequest request) {
        CarWash carWash = carWashRepository.findById(request.getCarWashId())
                .orElseThrow(() -> new RuntimeException("Error: Car Wash not found."));

        Shift shift = new Shift();
        shift.setName(request.getName());
        shift.setStartTime(request.getStartTime());
        shift.setEndTime(request.getEndTime());
        // Fix based on capacity, assuming the model has capacity - if not this defaults
        // Let's add capacity if it exists in request or just default to 1 for MVP
        shift.setCapacity(1); // Defaulting capacity
        shift.setCarWash(carWash);

        Shift savedShift = shiftRepository.save(shift);
        return mapToResponse(savedShift);
    }

    public List<ShiftResponse> getShiftsByCarWash(Long carWashId) {
        List<Shift> shifts = shiftRepository.findByCarWashId(carWashId);
        return shifts.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public void deleteShift(Long id) {
        shiftRepository.deleteById(id);
    }

    private ShiftResponse mapToResponse(Shift shift) {
        ShiftResponse response = new ShiftResponse();
        response.setId(shift.getId());
        response.setName(shift.getName());
        response.setStartTime(shift.getStartTime());
        response.setEndTime(shift.getEndTime());
        response.setCarWashId(shift.getCarWash().getId());
        return response;
    }
}
