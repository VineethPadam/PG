package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.FoodMenuResponseDto;
import com.example.pgmanagement.pg.dto.PgImageResponseDto;
import com.example.pgmanagement.pg.dto.RoomResponseDto;
import com.example.pgmanagement.pg.entity.PgImage;
import com.example.pgmanagement.pg.entity.Room;
import com.example.pgmanagement.pg.enums.RoomStatus;
import com.example.pgmanagement.pg.repository.PgImageRepository;
import com.example.pgmanagement.pg.service.FoodMenuService;
import com.example.pgmanagement.pg.service.RoomService;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final PgImageRepository pgImageRepository;
    private final RoomService roomService;
    private final FoodMenuService foodMenuService;
    private final ModelMapper modelMapper;

    public PublicController(PgImageRepository pgImageRepository, RoomService roomService, FoodMenuService foodMenuService, ModelMapper modelMapper) {
        this.pgImageRepository = pgImageRepository;
        this.roomService = roomService;
        this.foodMenuService = foodMenuService;
        this.modelMapper = modelMapper;
    }

    @GetMapping("/pg-info")
    public ResponseEntity<ApiResponse<Map<String, String>>> getPgInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("name", "StayEase PG");
        info.put("description", "Premium Accommodation & Management for students and professionals.");
        info.put("address", "123 Tech Park Road, Silicon Valley");
        info.put("contact", "+1 234 567 8900");
        info.put("email", "info@stayease.com");
        return ResponseEntity.ok(new ApiResponse<>(true, "PG Info retrieved", info));
    }

    @GetMapping("/gallery")
    public ResponseEntity<ApiResponse<List<PgImageResponseDto>>> getGallery() {
        List<PgImage> images = pgImageRepository.findAllByOrderByDisplayOrderAsc();
        List<PgImageResponseDto> dtos = images.stream()
                .map(img -> modelMapper.map(img, PgImageResponseDto.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(true, "Gallery retrieved", dtos));
    }

    @GetMapping("/rooms/summary")
    public ResponseEntity<ApiResponse<List<RoomResponseDto>>> getRoomsSummary() {
        // Fetch all available rooms
        List<RoomResponseDto> rooms = roomService.getRooms(null, null, RoomStatus.AVAILABLE, null, 0, 100, "roomNumber", "ASC").getContent();
        return ResponseEntity.ok(new ApiResponse<>(true, "Rooms summary retrieved", rooms));
    }

    @GetMapping("/food-menu/today")
    public ResponseEntity<ApiResponse<List<FoodMenuResponseDto>>> getTodaysMenu() {
        String today = LocalDate.now().getDayOfWeek().name();
        List<FoodMenuResponseDto> menu = foodMenuService.getMenuByDay(today);
        return ResponseEntity.ok(new ApiResponse<>(true, "Today's food menu retrieved", menu));
    }
}
