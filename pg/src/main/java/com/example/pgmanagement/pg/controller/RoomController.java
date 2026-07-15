package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.RoomRequestDto;
import com.example.pgmanagement.pg.dto.RoomResponseDto;
import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.enums.SharingType;
import com.example.pgmanagement.pg.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for Admin Room Management.
 * All paths under /api/admin/** require ADMIN role.
 */
@RestController
@RequestMapping("/api/admin/rooms")
@PreAuthorize("hasRole('ADMIN')")
public class RoomController {

    private final RoomService roomService;

    // Constructor Injection
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Create a new room.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<RoomResponseDto>> createRoom(
            @Valid @RequestBody RoomRequestDto roomRequestDto) {
        RoomResponseDto response = roomService.createRoom(roomRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Room created successfully", response));
    }

    /**
     * Update an existing room.
     */
    @PutMapping("/{roomId}")
    public ResponseEntity<ApiResponse<RoomResponseDto>> updateRoom(
            @PathVariable Long roomId,
            @Valid @RequestBody RoomRequestDto roomRequestDto) {
        RoomResponseDto response = roomService.updateRoom(roomId, roomRequestDto);
        return ResponseEntity.ok(
                ApiResponse.success("Room updated successfully", response)
        );
    }

    /**
     * Get a room by ID.
     */
    @GetMapping("/{roomId}")
    public ResponseEntity<ApiResponse<RoomResponseDto>> getRoomById(@PathVariable Long roomId) {
        RoomResponseDto response = roomService.getRoomById(roomId);
        return ResponseEntity.ok(
                ApiResponse.success("Room retrieved successfully", response)
        );
    }

    /**
     * Get a list of rooms with optional filters, pagination, and sorting.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<RoomResponseDto>>> getRooms(
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) SharingType sharingType,
            @RequestParam(required = false) RoomStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "roomId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Page<RoomResponseDto> responsePage = roomService.getRooms(
                floor, sharingType, status, search, page, size, sortBy, sortDir
        );
        return ResponseEntity.ok(
                ApiResponse.success("Rooms retrieved successfully", responsePage)
        );
    }

    /**
     * Delete a room.
     */
    @DeleteMapping("/{roomId}")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(@PathVariable Long roomId) {
        roomService.deleteRoom(roomId);
        return ResponseEntity.ok(
                ApiResponse.success("Room deleted successfully")
        );
    }
}
