package com.foodorder.repository;

import com.foodorder.entity.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findByAvailableTrue();

    List<Food> findByCategory(Food.FoodCategory category);

    List<Food> findByCategoryAndAvailableTrue(Food.FoodCategory category);

    List<Food> findByNameContainingIgnoreCase(String name);
}