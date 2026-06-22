package com.fittrackpro.diet.repository;

import com.fittrackpro.diet.entity.FoodCatalogItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodCatalogItemRepository extends JpaRepository<FoodCatalogItem, Long> {

    boolean existsByFoodNameIgnoreCase(String foodName);

    Optional<FoodCatalogItem> findByFoodNameIgnoreCase(String foodName);

    List<FoodCatalogItem> findAllByOrderByFoodNameAsc();
}
