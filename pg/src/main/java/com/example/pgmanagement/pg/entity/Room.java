package com.example.pgmanagement.pg.entity;

import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.enums.SharingType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

/**
 * Represents a PG Room.
 * availableBeds is calculated dynamically and is NOT stored in the database.
 */
@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long roomId;

    @Column(name = "room_number", nullable = false, unique = true, length = 20)
    private String roomNumber;

    @Column(name = "floor", nullable = false)
    private Integer floor;

    @Enumerated(EnumType.STRING)
    @Column(name = "sharing_type", nullable = false, length = 20)
    private SharingType sharingType;

    @Column(name = "total_beds", nullable = false)
    private Integer totalBeds;

    @Column(name = "monthly_rent", nullable = false)
    private Double monthlyRent;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RoomStatus status;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // ───────────────────────── Constructors ─────────────────────────

    public Room() {
    }

    public Room(Long roomId, String roomNumber, Integer floor, SharingType sharingType, Integer totalBeds, Double monthlyRent, RoomStatus status, String imageUrl) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.sharingType = sharingType;
        this.totalBeds = totalBeds;
        this.monthlyRent = monthlyRent;
        this.status = status;
        this.imageUrl = imageUrl;
    }

    public Room(String roomNumber, Integer floor, SharingType sharingType, Integer totalBeds, Double monthlyRent, RoomStatus status, String imageUrl) {
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.sharingType = sharingType;
        this.totalBeds = totalBeds;
        this.monthlyRent = monthlyRent;
        this.status = status;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // ───────────────────────── equals, hashCode, toString ─────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Room room = (Room) o;
        return Objects.equals(roomId, room.roomId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomId);
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomId=" + roomId +
                ", roomNumber='" + roomNumber + '\'' +
                ", floor=" + floor +
                ", sharingType=" + sharingType +
                ", totalBeds=" + totalBeds +
                ", monthlyRent=" + monthlyRent +
                ", status=" + status +
                '}';
    }
}
