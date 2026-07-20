package com.example.pgmanagement.pg.serviceImpl;

import com.example.pgmanagement.pg.dto.FoodMenuRequestDto;
import com.example.pgmanagement.pg.dto.FoodMenuResponseDto;
import com.example.pgmanagement.pg.entity.FoodMenuItem;
import com.example.pgmanagement.pg.exception.ResourceNotFoundException;
import com.example.pgmanagement.pg.repository.FoodMenuRepository;
import com.example.pgmanagement.pg.service.FoodMenuService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FoodMenuServiceImpl implements FoodMenuService {

    private final FoodMenuRepository foodMenuRepository;
    private final ModelMapper modelMapper;

    public FoodMenuServiceImpl(FoodMenuRepository foodMenuRepository, ModelMapper modelMapper) {
        this.foodMenuRepository = foodMenuRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public FoodMenuResponseDto createOrUpdateMenuItem(FoodMenuRequestDto requestDto) {
        Optional<FoodMenuItem> existing = foodMenuRepository.findByDayOfWeekAndMealType(
                requestDto.getDayOfWeek().toUpperCase(), requestDto.getMealType());
                
        FoodMenuItem item;
        if (existing.isPresent()) {
            item = existing.get();
            item.setItems(requestDto.getItems());
            item.setUpdatedAt(LocalDate.now());
        } else {
            item = new FoodMenuItem(
                    requestDto.getDayOfWeek().toUpperCase(),
                    requestDto.getMealType(),
                    requestDto.getItems(),
                    LocalDate.now()
            );
        }
        
        FoodMenuItem savedItem = foodMenuRepository.save(item);
        return modelMapper.map(savedItem, FoodMenuResponseDto.class);
    }

    @Override
    public List<FoodMenuResponseDto> getMenuByDay(String dayOfWeek) {
        return foodMenuRepository.findByDayOfWeek(dayOfWeek.toUpperCase())
                .stream()
                .map(item -> modelMapper.map(item, FoodMenuResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<FoodMenuResponseDto> getFullWeekMenu() {
        return foodMenuRepository.findAll()
                .stream()
                .map(item -> modelMapper.map(item, FoodMenuResponseDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteMenuItem(Long id) {
        FoodMenuItem item = foodMenuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
        foodMenuRepository.delete(item);
    }
}
