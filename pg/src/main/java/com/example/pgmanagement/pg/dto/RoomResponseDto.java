package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.enums.SharingType;

/**
 * DTO for sending Room details in API responses.
 * Includes calculated occupancy metrics.
 */
public class RoomResponseDto {

    private Long roomId;
    private String roomNumber;
    private Integer floor;
    private SharingType sharingType;
    private Integer totalBeds;
    private Double monthlyRent;
    private RoomStatus status;
    private Integer occupiedBeds;
    private Integer availableBeds;
    private String imageUrl;

    // ───────────────────────── Constructors ─────────────────────────

    public RoomResponseDto() {
    }

    public RoomResponseDto(Long roomId, String roomNumber, Integer floor, SharingType sharingType, Integer totalBeds, Double monthlyRent, RoomStatus status, Integer occupiedBeds, Integer availableBeds, String imageUrl) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.sharingType = sharingType;
        this.totalBeds = totalBeds;
        this.monthlyRent = monthlyRent;
        this.status = status;
        this.occupiedBeds = occupiedBeds;
        this.availableBeds = availableBeds;
        this.imageUrl = imageUrl;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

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

    public Integer getOccupiedBeds() {
        return occupiedBeds;
    }

    public void setOccupiedBeds(Integer occupiedBeds) {
        this.occupiedBeds = occupiedBeds;
    }

    public Integer getAvailableBeds() {
        return availableBeds;
    }

    public void setAvailableBeds(Integer availableBeds) {
        this.availableBeds = availableBeds;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // ───────────────────────── toString ─────────────────────────

    @Override
    public String toString() {
        return "RoomResponseDto{" +
                "roomId=" + roomId +
                ", roomNumber='" + roomNumber + '\'' +
                ", floor=" + floor +
                ", sharingType=" + sharingType +
                ", totalBeds=" + totalBeds +
                ", monthlyRent=" + monthlyRent +
                ", status=" + status +
                ", occupiedBeds=" + occupiedBeds +
                ", availableBeds=" + availableBeds +
                '}';
    }
}
