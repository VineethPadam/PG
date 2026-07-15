package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.dto.RoomRequestDto;
import com.example.pgmanagement.pg.dto.RoomResponseDto;
import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.enums.SharingType;
import org.springframework.data.domain.Page;

/**
 * Service interface for Room Management operations.
 */
public interface RoomService {

    /**
     * Create a new Room.
     *
     * @param roomRequestDto the room details
     * @return the created room details
     */
    RoomResponseDto createRoom(RoomRequestDto roomRequestDto);

    /**
     * Update an existing Room.
     *
     * @param roomId         the ID of the room to update
     * @param roomRequestDto the new room details
     * @return the updated room details
     */
    RoomResponseDto updateRoom(Long roomId, RoomRequestDto roomRequestDto);

    /**
     * Get Room details by ID.
     *
     * @param roomId the room ID
     * @return the room details
     */
    RoomResponseDto getRoomById(Long roomId);

    /**
     * Retrieve paginated, sorted, and filtered list of Rooms.
     */
    Page<RoomResponseDto> getRooms(Integer floor,
                                   SharingType sharingType,
                                   RoomStatus status,
                                   String search,
                                   int page,
                                   int size,
                                   String sortBy,
                                   String sortDir);

    /**
     * Delete a Room.
     *
     * @param roomId the ID of the room to delete
     */
    void deleteRoom(Long roomId);
}
