package com.example.pgmanagement.pg.entity;

import com.example.pgmanagement.pg.enums.MealType;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "food_menu_items")
public class FoodMenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "menu_item_id")
    private Long menuItemId;

    @Column(name = "day_of_week", nullable = false, length = 20)
    private String dayOfWeek;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 20)
    private MealType mealType;

    @Column(name = "items", nullable = false, length = 500)
    private String items;

    @Column(name = "updated_at")
    private LocalDate updatedAt;

    public FoodMenuItem() {
    }

    public FoodMenuItem(String dayOfWeek, MealType mealType, String items, LocalDate updatedAt) {
        this.dayOfWeek = dayOfWeek;
        this.mealType = mealType;
        this.items = items;
        this.updatedAt = updatedAt;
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
