package com.lavage.app.service;

import com.lavage.app.models.Booking;
import com.lavage.app.models.CarWash;
import com.lavage.app.models.User;
import com.lavage.app.models.WashType;
import com.lavage.app.payload.request.BookingRequest;
import com.lavage.app.payload.response.BookingResponse;
import com.lavage.app.repository.BookingRepository;
import com.lavage.app.repository.CarWashRepository;
import com.lavage.app.repository.UserRepository;
import com.lavage.app.repository.VehicleRepository;
import com.lavage.app.repository.WashTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CarWashRepository carWashRepository;

    @Autowired
    private WashTypeRepository washTypeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private AvailabilityService availabilityService;

    public BookingResponse createBooking(BookingRequest bookingRequest, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Error: User is not found."));

        CarWash carWash = carWashRepository.findById(bookingRequest.getCarWashId())
                .orElseThrow(() -> new RuntimeException("Error: Station not found."));

        WashType washType = washTypeRepository.findById(bookingRequest.getWashTypeId())
                .orElseThrow(() -> new RuntimeException("Error: Wash Type not found."));

        // Check availability
        List<LocalTime> availableSlots = availabilityService.getAvailableSlots(carWash.getId(), bookingRequest.getBookingDate(), washType.getId());
        
        if (!availableSlots.contains(bookingRequest.getStartTime())) {
            throw new RuntimeException("Error: Selected time slot is no longer available.");
        }

        LocalTime endTime = bookingRequest.getStartTime().plusMinutes(washType.getEstimatedDuration());

        Booking booking = new Booking(
                carWash,
                washType,
                user,
                bookingRequest.getBookingDate(),
                bookingRequest.getStartTime(),
                endTime,
                "PENDING"
        );

        if (bookingRequest.getVehicleId() != null) {
            com.lavage.app.models.Vehicle vehicle = vehicleRepository.findById(bookingRequest.getVehicleId())
                    .orElseThrow(() -> new RuntimeException("Error: Vehicle not found."));
            if (!vehicle.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("Error: Unauthorized vehicle.");
            }
            booking.setVehicle(vehicle);
        }

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }

    public List<BookingResponse> getUserBookings(Long userId) {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        return bookings.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<BookingResponse> getCarWashBookings(Long carWashId) {
        List<Booking> bookings = bookingRepository.findByCarWashId(carWashId);
        return bookings.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public BookingResponse updateBookingStatus(Long bookingId, String status, String callerUsername, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Error: Booking not found."));

        if (!isAdmin) {
            if (!booking.getUser().getUsername().equals(callerUsername)) {
                throw new RuntimeException("Error: Unauthorized to modify this booking.");
            }
            if (!"CANCELLED".equalsIgnoreCase(status)) {
                throw new RuntimeException("Error: Clients can only cancel bookings.");
            }
        }

        // Basic validation for allowed status values
        if (!List.of("PENDING", "CONFIRMED", "COMPLETED", "CANCELLED").contains(status.toUpperCase())) {
            throw new RuntimeException("Error: Invalid status string.");
        }

        booking.setStatus(status.toUpperCase());
        Booking updatedBooking = bookingRepository.save(booking);

        return mapToResponse(updatedBooking);
    }

    private BookingResponse mapToResponse(Booking booking) {
        Long vehicleId = booking.getVehicle() != null ? booking.getVehicle().getId() : null;
        String licensePlate = booking.getVehicle() != null ? booking.getVehicle().getLicensePlate() : null;

        return new BookingResponse(
                booking.getId(),
                booking.getCarWash().getId(),
                booking.getCarWash().getName(),
                booking.getWashType().getId(),
                booking.getWashType().getName(),
                booking.getUser().getId(),
                booking.getUser().getUsername(),
                booking.getBookingDate(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getStatus(),
                vehicleId,
                licensePlate,
                booking.getWashType().getPrice()
        );
    }
}
