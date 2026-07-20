package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.MealType;
import java.time.LocalDate;

public class FoodMenuResponseDto {

    private Long menuItemId;
    private String dayOfWeek;
    private MealType mealType;
    private String items;
    private LocalDate updatedAt;

    public FoodMenuResponseDto() {
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(Long menuItemId) {
        this.menuItemId = menuItemId;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public MealType getMealType() {
        return mealType;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

    public String getItems() {
        return items;
    }

    public void setItems(String items) {
        this.items = items;
    }

    public LocalDate getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDate updatedAt) {
        this.updatedAt = updatedAt;
    }
}
