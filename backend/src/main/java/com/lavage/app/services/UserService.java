package com.lavage.app.services;

import com.lavage.app.models.User;
import com.lavage.app.models.Vehicle;
import com.lavage.app.payload.request.PasswordChangeRequest;
import com.lavage.app.payload.request.ProfileUpdateRequest;
import com.lavage.app.payload.request.VehicleRequest;
import com.lavage.app.payload.response.UserProfileResponse;
import com.lavage.app.payload.response.VehicleResponse;
import com.lavage.app.repository.UserRepository;
import com.lavage.app.repository.VehicleRepository;
import com.lavage.app.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User getCurrentUser() {
        UserDetailsImpl userDetails = (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Error: User not found."));
    }

    public UserProfileResponse getUserProfile() {
        User user = getCurrentUser();
        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());

        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getAvatarUrl(),
                user.getLoyaltyPoints(),
                roles
        );
    }

    @Transactional
    public void updateProfile(ProfileUpdateRequest request) {
        User user = getCurrentUser();
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setAvatarUrl(request.getAvatarUrl());
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(PasswordChangeRequest request) {
        User user = getCurrentUser();
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Error: Incorrect old password.");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    public List<VehicleResponse> getVehicles() {
        User user = getCurrentUser();
        return vehicleRepository.findByUserId(user.getId()).stream()
                .map(this::mapToVehicleResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public VehicleResponse addVehicle(VehicleRequest request) {
        User user = getCurrentUser();
        
        if (vehicleRepository.countByUserId(user.getId()) >= 5) {
            throw new RuntimeException("Error: Maximum 5 vehicles allowed.");
        }

        if (vehicleRepository.existsByLicensePlateAndUserId(request.getLicensePlate(), user.getId())) {
            throw new RuntimeException("Error: Vehicle with this license plate already exists.");
        }

        Vehicle vehicle = new Vehicle(
                request.getLicensePlate(),
                request.getBrand(),
                request.getModel(),
                request.getColor(),
                request.getYear(),
                user
        );

        // If it's the first vehicle, make it default
        if (vehicleRepository.countByUserId(user.getId()) == 0) {
            vehicle.setIsDefault(true);
        }

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToVehicleResponse(saved);
    }

    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleRequest request) {
        User user = getCurrentUser();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Vehicle not found."));

        if (!vehicle.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized.");
        }

        // Check if new license plate already exists for this user (excluding current vehicle)
        if (!vehicle.getLicensePlate().equals(request.getLicensePlate()) && 
            vehicleRepository.existsByLicensePlateAndUserId(request.getLicensePlate(), user.getId())) {
            throw new RuntimeException("Error: Vehicle with this license plate already exists.");
        }

        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setColor(request.getColor());
        vehicle.setYear(request.getYear());

        Vehicle saved = vehicleRepository.save(vehicle);
        return mapToVehicleResponse(saved);
    }

    @Transactional
    public void deleteVehicle(Long id) {
        User user = getCurrentUser();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Vehicle not found."));

        if (!vehicle.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized.");
        }

        boolean wasDefault = vehicle.getIsDefault();
        vehicleRepository.delete(vehicle);

        // If we deleted the default vehicle, make another one default if possible
        if (wasDefault) {
            List<Vehicle> others = vehicleRepository.findByUserId(user.getId());
            if (!others.isEmpty()) {
                Vehicle newDefault = others.get(0);
                newDefault.setIsDefault(true);
                vehicleRepository.save(newDefault);
            }
        }
    }

    @Transactional
    public void setDefaultVehicle(Long id) {
        User user = getCurrentUser();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Vehicle not found."));

        if (!vehicle.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized.");
        }

        // Unset old default
        vehicleRepository.findByUserIdAndIsDefaultTrue(user.getId())
                .ifPresent(v -> {
                    v.setIsDefault(false);
                    vehicleRepository.save(v);
                });

        vehicle.setIsDefault(true);
        vehicleRepository.save(vehicle);
    }

    private VehicleResponse mapToVehicleResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getLicensePlate(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getColor(),
                vehicle.getYear(),
                vehicle.getIsDefault()
        );
    }
}
