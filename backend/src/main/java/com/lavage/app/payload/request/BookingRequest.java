package com.lavage.app.payload.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public class BookingRequest {

    @NotNull(message = "carWashId is required")
    private Long carWashId;

    @NotNull(message = "washTypeId is required")
    private Long washTypeId;

    @NotNull(message = "bookingDate is required")
    private LocalDate bookingDate;

    @NotNull(message = "startTime is required")
    private LocalTime startTime;

    private Long vehicleId;

    public Long getCarWashId() {
        return carWashId;
    }

    public void setCarWashId(Long carWashId) {
        this.carWashId = carWashId;
    }

    public Long getWashTypeId() {
        return washTypeId;
    }

    public void setWashTypeId(Long washTypeId) {
        this.washTypeId = washTypeId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }
}
