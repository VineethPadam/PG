package com.example.pgmanagement.pg.dto;

import com.example.pgmanagement.pg.enums.MealType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class FoodMenuRequestDto {

    @NotBlank(message = "Day of week is required")
    private String dayOfWeek;

    @NotNull(message = "Meal type is required")
    private MealType mealType;

    @NotBlank(message = "Items cannot be blank")
    private String items;

    public FoodMenuRequestDto() {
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
}
