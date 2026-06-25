package com.lavage.app.service;

import com.lavage.app.models.CarWash;
import com.lavage.app.models.User;
import com.lavage.app.payload.request.CarWashRequest;
import com.lavage.app.payload.response.CarWashResponse;
import com.lavage.app.payload.response.ShiftResponse;
import com.lavage.app.payload.response.WashTypeResponse;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarWashService {

    @Autowired
    private CarWashRepository carWashRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.lavage.app.repository.WashTypeRepository washTypeRepository;

    public CarWashResponse createCarWash(CarWashRequest request) {
        if (carWashRepository.existsByName(request.getName())) {
            throw new RuntimeException("Une station de lavage avec ce nom existe déjà");
        }

        User admin = userRepository.findById(request.getAdminId())
                .orElseThrow(() -> new RuntimeException("Administrateur (User) introuvable avec l'ID: " + request.getAdminId()));

        com.lavage.app.models.Address address = new com.lavage.app.models.Address(request.getAddress(), "Tunis", "1000");
        CarWash carWash = new CarWash(request.getName(), address, admin);
        CarWash savedCarWash = carWashRepository.save(carWash);
        
        return mapToResponse(savedCarWash);
    }

    public List<CarWashResponse> getAllCarWashes() {
        return carWashRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CarWashResponse getCarWashById(Long id) {
        CarWash carWash = carWashRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Station de lavage non trouvée avec l'ID: " + id));
        return mapToResponse(carWash);
    }
    
    public List<CarWashResponse> getCarWashesByAdmin(Long adminId) {
        return carWashRepository.findByAdminId(adminId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CarWashResponse updateCarWash(Long id, CarWashRequest request) {
        CarWash carWash = carWashRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Station de lavage non trouvée avec l'ID: " + id));

        carWash.setName(request.getName());
        if (carWash.getAddress() == null) {
            carWash.setAddress(new com.lavage.app.models.Address());
        }
        carWash.getAddress().setStreet(request.getAddress());
        
        if (request.getAdminId() != null && !carWash.getAdmin().getId().equals(request.getAdminId())) {
            User newAdmin = userRepository.findById(request.getAdminId())
                    .orElseThrow(() -> new RuntimeException("Administrateur introuvable"));
            carWash.setAdmin(newAdmin);
        }

        CarWash updatedCarWash = carWashRepository.save(carWash);
        return mapToResponse(updatedCarWash);
    }

    public void deleteCarWash(Long id) {
        if (!carWashRepository.existsById(id)) {
            throw new RuntimeException("Station de lavage non trouvée");
        }
        carWashRepository.deleteById(id);
    }

    public List<com.lavage.app.models.WashType> getWashTypesByCarWashId(Long carWashId) {
        return washTypeRepository.findByCarWashId(carWashId);
    }

    private CarWashResponse mapToResponse(CarWash carWash) {
        List<WashTypeResponse> washTypeResponses = carWash.getWashTypes().stream()
                .map(w -> new WashTypeResponse(w.getId(), w.getName(), w.getDescription(), w.getPrice(), w.getEstimatedDuration(), carWash.getId()))
                .collect(Collectors.toList());

        List<ShiftResponse> shiftResponses = carWash.getShifts().stream()
                .map(s -> new ShiftResponse(s.getId(), s.getName(), s.getStartTime(), s.getEndTime(), carWash.getId()))
                .collect(Collectors.toList());

        return new CarWashResponse(
                carWash.getId(),
                carWash.getName(),
                carWash.getAddress() != null ? carWash.getAddress().getStreet() + ", " + carWash.getAddress().getCity() + " " + carWash.getAddress().getPostalCode() : "",
                carWash.getAdmin().getId(),
                washTypeResponses,
                shiftResponses,
                carWash.getLatitude(),
                carWash.getLongitude(),
                "LOW" // Valeur par défaut pour l'occupation sur la carte
        );
    }
}
