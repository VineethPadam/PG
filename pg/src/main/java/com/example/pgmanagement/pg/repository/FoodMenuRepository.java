package com.example.pgmanagement.pg.repository;

import com.example.pgmanagement.pg.entity.FoodMenuItem;
import com.example.pgmanagement.pg.enums.MealType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodMenuRepository extends JpaRepository<FoodMenuItem, Long> {
    List<FoodMenuItem> findByDayOfWeek(String dayOfWeek);
    Optional<FoodMenuItem> findByDayOfWeekAndMealType(String dayOfWeek, MealType mealType);
}
