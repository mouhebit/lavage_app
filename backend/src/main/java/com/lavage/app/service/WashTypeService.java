package com.lavage.app.service;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.WashType;
import com.lavage.app.payload.request.WashTypeRequest;
import com.lavage.app.payload.response.WashTypeResponse;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.WashTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WashTypeService {

    @Autowired
    private WashTypeRepository washTypeRepository;

    @Autowired
    private CarWashRepository carWashRepository;

    public WashTypeResponse createWashType(WashTypeRequest request) {
        CarWash carWash = carWashRepository.findById(request.getCarWashId())
                .orElseThrow(() -> new RuntimeException("Error: Car Wash not found."));

        WashType washType = new WashType();
        washType.setName(request.getName());
        washType.setPrice(request.getPrice());
        washType.setEstimatedDuration(request.getEstimatedDuration());
        washType.setCarWash(carWash);

        WashType savedWashType = washTypeRepository.save(washType);
        return mapToResponse(savedWashType);
    }

    public List<WashTypeResponse> getWashTypesByCarWash(Long carWashId) {
        List<WashType> washTypes = washTypeRepository.findByCarWashId(carWashId);
        return washTypes.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public void deleteWashType(Long id) {
        washTypeRepository.deleteById(id);
    }

    private WashTypeResponse mapToResponse(WashType washType) {
        WashTypeResponse response = new WashTypeResponse();
        response.setId(washType.getId());
        response.setName(washType.getName());
        response.setPrice(washType.getPrice());
        response.setEstimatedDuration(washType.getEstimatedDuration());
        response.setCarWashId(washType.getCarWash().getId());
        return response;
    }
}
