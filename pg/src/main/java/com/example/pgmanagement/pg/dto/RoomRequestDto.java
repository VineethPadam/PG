package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.enums.SharingType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating or updating a Room.
 */
public class RoomRequestDto {

    @NotBlank(message = "Room number is required")
    @Size(max = 20, message = "Room number cannot exceed 20 characters")
    private String roomNumber;

    @NotNull(message = "Floor is required")
    @Min(value = 0, message = "Floor number cannot be negative")
    private Integer floor;

    @NotNull(message = "Sharing type is required")
    private SharingType sharingType;

    @NotNull(message = "Total beds count is required")
    @Min(value = 1, message = "Total beds must be at least 1")
    private Integer totalBeds;

    @NotNull(message = "Monthly rent is required")
    @Min(value = 0, message = "Monthly rent cannot be negative")
    private Double monthlyRent;

    @NotNull(message = "Room status is required")
    private RoomStatus status;

    // ───────────────────────── Constructors ─────────────────────────

    public RoomRequestDto() {
    }

    public RoomRequestDto(String roomNumber, Integer floor, SharingType sharingType, Integer totalBeds, Double monthlyRent, RoomStatus status) {
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.sharingType = sharingType;
        this.totalBeds = totalBeds;
        this.monthlyRent = monthlyRent;
        this.status = status;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public SharingType getSharingType() {
        return sharingType;
    }

    public void setSharingType(SharingType sharingType) {
        this.sharingType = sharingType;
    }

    public Integer getTotalBeds() {
        return totalBeds;
    }

    public void setTotalBeds(Integer totalBeds) {
        this.totalBeds = totalBeds;
    }

    public Double getMonthlyRent() {
        return monthlyRent;
    }

    public void setMonthlyRent(Double monthlyRent) {
        this.monthlyRent = monthlyRent;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }

    // ───────────────────────── toString ─────────────────────────

    @Override
    public String toString() {
        return "RoomRequestDto{" +
                "roomNumber='" + roomNumber + '\'' +
                ", floor=" + floor +
                ", sharingType=" + sharingType +
                ", totalBeds=" + totalBeds +
                ", monthlyRent=" + monthlyRent +
                ", status=" + status +
                '}';
    }
}
