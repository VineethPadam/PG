package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.dto.RoomRequestDto;
import com.example.pgmanagement.pg.dto.RoomResponseDto;
import com.example.pgmanagement.pg.entity.Room;
import com.example.pgmanagement.pg.enums.AllocationStatus;
import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.enums.SharingType;
import com.example.pgmanagement.pg.exception.DuplicateResourceException;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.AllocationRepository;
import com.example.pgmanagement.pg.repository.RoomRepository;
import com.example.pgmanagement.pg.service.RoomService;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for Room Management.
 */
@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final AllocationRepository allocationRepository;
    private final ModelMapper modelMapper;

    // Constructor Injection (no @Autowired needed)
    public RoomServiceImpl(RoomRepository roomRepository,
                           AllocationRepository allocationRepository,
                           ModelMapper modelMapper) {
        this.roomRepository = roomRepository;
        this.allocationRepository = allocationRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public RoomResponseDto createRoom(RoomRequestDto roomRequestDto) {
        // 1. Check for duplicate room number
        if (roomRepository.existsByRoomNumber(roomRequestDto.getRoomNumber())) {
            throw new DuplicateResourceException(
                    "Room number '" + roomRequestDto.getRoomNumber() + "' already exists"
            );
        }

        // 2. Map DTO to Entity
        Room room = modelMapper.map(roomRequestDto, Room.class);

        // 3. Save Entity
        Room savedRoom = roomRepository.save(room);

        // 4. Map Entity to Response DTO & return
        return convertToResponseDto(savedRoom);
    }

    @Override
    @Transactional
    public RoomResponseDto updateRoom(Long roomId, RoomRequestDto roomRequestDto) {
        // 1. Fetch existing room or throw 404
        Room existingRoom = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));

        // 2. Check duplicate room number if the room number is changing
        if (!existingRoom.getRoomNumber().equalsIgnoreCase(roomRequestDto.getRoomNumber())
                && roomRepository.existsByRoomNumber(roomRequestDto.getRoomNumber())) {
            throw new DuplicateResourceException(
                    "Room number '" + roomRequestDto.getRoomNumber() + "' already exists"
            );
        }

        // 3. Update fields
        existingRoom.setRoomNumber(roomRequestDto.getRoomNumber());
        existingRoom.setFloor(roomRequestDto.getFloor());
        existingRoom.setSharingType(roomRequestDto.getSharingType());
        existingRoom.setTotalBeds(roomRequestDto.getTotalBeds());
        existingRoom.setMonthlyRent(roomRequestDto.getMonthlyRent());
        existingRoom.setStatus(roomRequestDto.getStatus());

        // 4. Save and return DTO
        Room updatedRoom = roomRepository.save(existingRoom);
        return convertToResponseDto(updatedRoom);
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponseDto getRoomById(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
        return convertToResponseDto(room);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoomResponseDto> getRooms(Integer floor,
                                         SharingType sharingType,
                                         RoomStatus status,
                                         String search,
                                         int page,
                                         int size,
                                         String sortBy,
                                         String sortDir) {
        // Create sort object
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        // Create pageable request
        Pageable pageable = PageRequest.of(page, size, sort);

        // Fetch paginated rooms
        Page<Room> roomsPage = roomRepository.findByFilters(floor, sharingType, status, search, pageable);

        // Convert page of entity to page of response DTOs
        return roomsPage.map(this::convertToResponseDto);
    }

    @Override
    @Transactional
    public void deleteRoom(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));

        // TODO: In subsequent modules, check if room has active allocations. 
        // If it does, we should prevent deletion or throw a validation exception.
        
        roomRepository.delete(room);
    }

    // ───────────────────────── Helper Methods ─────────────────────────

    /**
     * Map Room entity to RoomResponseDto and dynamically calculate occupancy.
     */
    private RoomResponseDto convertToResponseDto(Room room) {
        RoomResponseDto responseDto = modelMapper.map(room, RoomResponseDto.class);

        // Dynamic Occupancy Calculation from active allocations
        int occupied = (int) allocationRepository.countByRoomRoomIdAndAllocationStatus(
                room.getRoomId(), AllocationStatus.ACTIVE);
        int available = room.getTotalBeds() - occupied;

        responseDto.setOccupiedBeds(occupied);
        responseDto.setAvailableBeds(available);

        return responseDto;
    }
}
