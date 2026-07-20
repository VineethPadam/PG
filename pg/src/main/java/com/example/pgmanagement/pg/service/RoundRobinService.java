package com.example.pgmanagement.pg.service;

import com.example.pgmanagement.pg.dto.RoomResponseDto;

public interface RoundRobinService {
    RoomResponseDto suggestNextRoom();
}
