package com.example.pgmanagement.pg.controller;

import com.example.pgmanagement.pg.dto.ApiResponse;
import com.example.pgmanagement.pg.dto.PgImageResponseDto;
import com.example.pgmanagement.pg.entity.PgImage;
import com.example.pgmanagement.pg.entity.Room;
import com.example.pgmanagement.pg.enums.ImageType;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.PgImageRepository;
import com.example.pgmanagement.pg.repository.RoomRepository;
import com.example.pgmanagement.pg.service.CloudinaryService;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/images")
@PreAuthorize("hasRole('ADMIN')")
public class AdminImageController {

    private final CloudinaryService cloudinaryService;
    private final PgImageRepository pgImageRepository;
    private final RoomRepository roomRepository;
    private final ModelMapper modelMapper;

    public AdminImageController(CloudinaryService cloudinaryService, PgImageRepository pgImageRepository, RoomRepository roomRepository, ModelMapper modelMapper) {
        this.cloudinaryService = cloudinaryService;
        this.pgImageRepository = pgImageRepository;
        this.roomRepository = roomRepository;
        this.modelMapper = modelMapper;
    }

    @PostMapping("/pg")
    public ResponseEntity<ApiResponse<PgImageResponseDto>> uploadPgImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "caption", required = false) String caption,
            @RequestParam("imageType") ImageType imageType,
            @RequestParam(value = "displayOrder", required = false, defaultValue = "0") Integer displayOrder) {
        
        String imageUrl = cloudinaryService.uploadImage(file, "pg-images");
        
        PgImage pgImage = new PgImage(imageUrl, caption, imageType, displayOrder, LocalDate.now());
        PgImage savedImage = pgImageRepository.save(pgImage);
        
        PgImageResponseDto dto = modelMapper.map(savedImage, PgImageResponseDto.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "PG image uploaded successfully", dto));
    }

    @DeleteMapping("/pg/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePgImage(@PathVariable Long id) {
        PgImage pgImage = pgImageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PG image not found"));
                
        // Extract publicId from URL to delete from Cloudinary
        String publicId = extractPublicId(pgImage.getImageUrl());
        if (publicId != null) {
            cloudinaryService.deleteImage(publicId);
        }
        
        pgImageRepository.delete(pgImage);
        return ResponseEntity.ok(new ApiResponse<>(true, "PG image deleted successfully", null));
    }

    @GetMapping("/pg")
    public ResponseEntity<ApiResponse<List<PgImageResponseDto>>> getAllPgImages() {
        List<PgImage> images = pgImageRepository.findAllByOrderByDisplayOrderAsc();
        List<PgImageResponseDto> dtos = images.stream()
                .map(img -> modelMapper.map(img, PgImageResponseDto.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(true, "PG images retrieved successfully", dtos));
    }

    @PostMapping("/room/{roomId}")
    public ResponseEntity<ApiResponse<Void>> uploadRoomImage(
            @PathVariable Long roomId,
            @RequestParam("file") MultipartFile file) {
            
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
                
        // Delete old image if it exists
        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty()) {
            String oldPublicId = extractPublicId(room.getImageUrl());
            if (oldPublicId != null) {
                cloudinaryService.deleteImage(oldPublicId);
            }
        }
        
        String imageUrl = cloudinaryService.uploadImage(file, "room-images");
        room.setImageUrl(imageUrl);
        roomRepository.save(room);
        
        return ResponseEntity.ok(new ApiResponse<>(true, "Room image uploaded successfully", null));
    }

    @DeleteMapping("/room/{roomId}")
    public ResponseEntity<ApiResponse<Void>> deleteRoomImage(@PathVariable Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
                
        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty()) {
            String publicId = extractPublicId(room.getImageUrl());
            if (publicId != null) {
                cloudinaryService.deleteImage(publicId);
            }
            room.setImageUrl(null);
            roomRepository.save(room);
        }
        
        return ResponseEntity.ok(new ApiResponse<>(true, "Room image deleted successfully", null));
    }

    private String extractPublicId(String url) {
        if (url == null) return null;
        if (url.startsWith("/uploads/")) {
            return url;
        }
        if (!url.contains("/upload/")) return null;
        try {
            String[] parts = url.split("/upload/")[1].split("/");
            String pathWithExtension = parts[parts.length - 2] + "/" + parts[parts.length - 1];
            return pathWithExtension.substring(0, pathWithExtension.lastIndexOf('.'));
        } catch (Exception e) {
            return null;
        }
    }
}
