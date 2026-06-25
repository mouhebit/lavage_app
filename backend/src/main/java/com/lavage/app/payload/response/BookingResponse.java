package com.lavage.app.payload.response;

import java.time.LocalDate;
import java.time.LocalTime;

public class BookingResponse {
    private Long id;
    private Long carWashId;
    private String carWashName;
    private Long washTypeId;
    private String washTypeName;
    private Long userId;
    private String username;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private Long vehicleId;
    private String vehicleLicensePlate;
    private Double price;

    public BookingResponse(Long id, Long carWashId, String carWashName, Long washTypeId, String washTypeName, Long userId, String username, LocalDate bookingDate, LocalTime startTime, LocalTime endTime, String status, Long vehicleId, String vehicleLicensePlate, Double price) {
        this.id = id;
        this.carWashId = carWashId;
        this.carWashName = carWashName;
        this.washTypeId = washTypeId;
        this.washTypeName = washTypeName;
        this.userId = userId;
        this.username = username;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.vehicleId = vehicleId;
        this.vehicleLicensePlate = vehicleLicensePlate;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCarWashId() {
        return carWashId;
    }

    public void setCarWashId(Long carWashId) {
        this.carWashId = carWashId;
    }

    public String getCarWashName() {
        return carWashName;
    }

    public void setCarWashName(String carWashName) {
        this.carWashName = carWashName;
    }

    public Long getWashTypeId() {
        return washTypeId;
    }

    public void setWashTypeId(Long washTypeId) {
        this.washTypeId = washTypeId;
    }

    public String getWashTypeName() {
        return washTypeName;
    }

    public void setWashTypeName(String washTypeName) {
        this.washTypeName = washTypeName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleLicensePlate() {
        return vehicleLicensePlate;
    }

    public void setVehicleLicensePlate(String vehicleLicensePlate) {
        this.vehicleLicensePlate = vehicleLicensePlate;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
