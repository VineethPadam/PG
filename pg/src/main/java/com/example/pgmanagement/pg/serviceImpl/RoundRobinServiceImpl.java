package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.dto.RoomResponseDto;
import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.service.RoomService;
import com.example.pgmanagement.pg.service.RoundRobinService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RoundRobinServiceImpl implements RoundRobinService {

    private final RoomService roomService;
    private final AtomicInteger lastAllocatedIndex = new AtomicInteger(0);

    public RoundRobinServiceImpl(RoomService roomService) {
        this.roomService = roomService;
    }

    @Override
    public RoomResponseDto suggestNextRoom() {
        // Get all available rooms sorted by ID
        List<RoomResponseDto> availableRooms = roomService.getRooms(
                null, null, RoomStatus.AVAILABLE, null, 0, 1000, "roomId", "ASC").getContent();

        if (availableRooms.isEmpty()) {
            return null;
        }

        // Filter rooms that actually have available beds
        List<RoomResponseDto> roomsWithCapacity = availableRooms.stream()
                .filter(room -> room.getAvailableBeds() > 0)
                .toList();

        if (roomsWithCapacity.isEmpty()) {
            return null;
        }

        int nextIndex = lastAllocatedIndex.incrementAndGet() % roomsWithCapacity.size();
        return roomsWithCapacity.get(nextIndex);
    }
}
