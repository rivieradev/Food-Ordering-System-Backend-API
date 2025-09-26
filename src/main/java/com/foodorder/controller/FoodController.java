package com.foodorder.controller;

import com.foodorder.dto.FoodDTO;
import com.foodorder.entity.Food;
import com.foodorder.service.FoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/foods")
@Tag(name = "Food Management", description = "APIs for managing food items")
public class FoodController {

    private final FoodService foodService;

    @Autowired
    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping
    @Operation(summary = "Get all foods", description = "Retrieve a list of all food items")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved food items")
    public ResponseEntity<List<FoodDTO>> getAllFoods() {
        List<FoodDTO> foods = foodService.getAllFoods();
        return ResponseEntity.ok(foods);
    }

    @GetMapping("/available")
    @Operation(summary = "Get available foods", description = "Retrieve a list of available food items")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved available food items")
    public ResponseEntity<List<FoodDTO>> getAvailableFoods() {
        List<FoodDTO> foods = foodService.getAvailableFoods();
        return ResponseEntity.ok(foods);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get foods by category", description = "Retrieve food items by category")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved food items by category")
    @ApiResponse(responseCode = "400", description = "Invalid category")
    public ResponseEntity<List<FoodDTO>> getFoodsByCategory(@PathVariable Food.FoodCategory category) {
        List<FoodDTO> foods = foodService.getFoodsByCategory(category);
        return ResponseEntity.ok(foods);
    }

    @GetMapping("/category/{category}/available")
    @Operation(summary = "Get available foods by category", description = "Retrieve available food items by category")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved available food items by category")
    @ApiResponse(responseCode = "400", description = "Invalid category")
    public ResponseEntity<List<FoodDTO>> getAvailableFoodsByCategory(@PathVariable Food.FoodCategory category) {
        List<FoodDTO> foods = foodService.getAvailableFoodsByCategory(category);
        return ResponseEntity.ok(foods);
    }

    @GetMapping("/search")
    @Operation(summary = "Search foods by name", description = "Search for food items by name (case-insensitive)")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved matching food items")
    public ResponseEntity<List<FoodDTO>> searchFoodsByName(@RequestParam String name) {
        List<FoodDTO> foods = foodService.searchFoodsByName(name);
        return ResponseEntity.ok(foods);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get food by ID", description = "Retrieve a food item by its ID")
    @ApiResponse(responseCode = "200", description = "Food item found")
    @ApiResponse(responseCode = "404", description = "Food item not found")
    public ResponseEntity<FoodDTO> getFoodById(@PathVariable Long id) {
        return foodService.getFoodById(id)
                .map(food -> ResponseEntity.ok(food))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new food item", description = "Add a new food item to the menu")
    @ApiResponse(responseCode = "201", description = "Food item created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    public ResponseEntity<FoodDTO> createFood(@Valid @RequestBody FoodDTO foodDTO) {
        FoodDTO createdFood = foodService.createFood(foodDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdFood);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update food item", description = "Update an existing food item")
    @ApiResponse(responseCode = "200", description = "Food item updated successfully")
    @ApiResponse(responseCode = "404", description = "Food item not found")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    public ResponseEntity<FoodDTO> updateFood(@PathVariable Long id, @Valid @RequestBody FoodDTO foodDTO) {
        return foodService.updateFood(id, foodDTO)
                .map(food -> ResponseEntity.ok(food))
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/availability")
    @Operation(summary = "Update food availability", description = "Update the availability status of a food item")
    @ApiResponse(responseCode = "200", description = "Food availability updated successfully")
    @ApiResponse(responseCode = "404", description = "Food item not found")
    public ResponseEntity<FoodDTO> updateFoodAvailability(@PathVariable Long id, @RequestParam boolean available) {
        return foodService.updateFoodAvailability(id, available)
                .map(food -> ResponseEntity.ok(food))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete food item", description = "Remove a food item from the menu")
    @ApiResponse(responseCode = "204", description = "Food item deleted successfully")
    @ApiResponse(responseCode = "404", description = "Food item not found")
    public ResponseEntity<Void> deleteFood(@PathVariable Long id) {
        if (foodService.deleteFood(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Check if food exists", description = "Check if a food item exists by ID")
    @ApiResponse(responseCode = "200", description = "Returns existence status")
    public ResponseEntity<Boolean> foodExists(@PathVariable Long id) {
        boolean exists = foodService.existsById(id);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all food categories", description = "Retrieve all available food categories")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved food categories")
    public ResponseEntity<Food.FoodCategory[]> getAllCategories() {
        return ResponseEntity.ok(Food.FoodCategory.values());
    }
}