package com.example.pgmanagement.pg.repository;

import com.example.pgmanagement.pg.entity.Room;
import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.enums.SharingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Room entities.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * Find room by room number.
     */
    Optional<Room> findByRoomNumber(String roomNumber);

    /**
     * Check if a room with the given room number already exists.
     */
    boolean existsByRoomNumber(String roomNumber);

    /**
     * Dynamic filtering, searching, and pagination of rooms.
     */
    @Query("SELECT r FROM Room r WHERE " +
            "(:floor IS NULL OR r.floor = :floor) AND " +
            "(:sharingType IS NULL OR r.sharingType = :sharingType) AND " +
            "(:status IS NULL OR r.status = :status) AND " +
            "(:search IS NULL OR LOWER(r.roomNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Room> findByFilters(
            @Param("floor") Integer floor,
            @Param("sharingType") SharingType sharingType,
            @Param("status") RoomStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}
