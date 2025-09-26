package com.foodorder.service;

import com.foodorder.dto.FoodDTO;
import com.foodorder.entity.Food;
import com.foodorder.repository.FoodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FoodService {

    private final FoodRepository foodRepository;

    @Autowired
    public FoodService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public List<FoodDTO> getAllFoods() {
        return foodRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FoodDTO> getAvailableFoods() {
        return foodRepository.findByAvailableTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FoodDTO> getFoodsByCategory(Food.FoodCategory category) {
        return foodRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FoodDTO> getAvailableFoodsByCategory(Food.FoodCategory category) {
        return foodRepository.findByCategoryAndAvailableTrue(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FoodDTO> searchFoodsByName(String name) {
        return foodRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<FoodDTO> getFoodById(Long id) {
        return foodRepository.findById(id)
                .map(this::convertToDTO);
    }

    public FoodDTO createFood(FoodDTO foodDTO) {
        Food food = convertToEntity(foodDTO);
        Food savedFood = foodRepository.save(food);
        return convertToDTO(savedFood);
    }

    public Optional<FoodDTO> updateFood(Long id, FoodDTO foodDTO) {
        return foodRepository.findById(id)
                .map(existingFood -> {
                    existingFood.setName(foodDTO.getName());
                    existingFood.setDescription(foodDTO.getDescription());
                    existingFood.setPrice(foodDTO.getPrice());
                    existingFood.setCategory(foodDTO.getCategory());
                    existingFood.setAvailable(foodDTO.getAvailable());
                    existingFood.setImageUrl(foodDTO.getImageUrl());

                    Food updatedFood = foodRepository.save(existingFood);
                    return convertToDTO(updatedFood);
                });
    }

    public Optional<FoodDTO> updateFoodAvailability(Long id, boolean available) {
        return foodRepository.findById(id)
                .map(food -> {
                    food.setAvailable(available);
                    Food updatedFood = foodRepository.save(food);
                    return convertToDTO(updatedFood);
                });
    }

    public boolean deleteFood(Long id) {
        if (foodRepository.existsById(id)) {
            foodRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(Long id) {
        return foodRepository.existsById(id);
    }

    // Helper methods for conversion
    private FoodDTO convertToDTO(Food food) {
        FoodDTO dto = new FoodDTO();
        dto.setId(food.getId());
        dto.setName(food.getName());
        dto.setDescription(food.getDescription());
        dto.setPrice(food.getPrice());
        dto.setCategory(food.getCategory());
        dto.setAvailable(food.getAvailable());
        dto.setImageUrl(food.getImageUrl());
        return dto;
    }

    private Food convertToEntity(FoodDTO dto) {
        Food food = new Food();
        food.setName(dto.getName());
        food.setDescription(dto.getDescription());
        food.setPrice(dto.getPrice());
        food.setCategory(dto.getCategory());
        food.setAvailable(dto.getAvailable());
        food.setImageUrl(dto.getImageUrl());
        return food;
    }
}