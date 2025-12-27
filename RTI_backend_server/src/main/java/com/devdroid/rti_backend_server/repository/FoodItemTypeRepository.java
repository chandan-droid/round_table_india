package com.devdroid.rti_backend_server.repository;

import com.devdroid.rti_backend_server.entity.FoodItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodItemTypeRepository extends JpaRepository<FoodItemType, Long> {
    Optional<FoodItemType> findByName(String name);
    List<FoodItemType> findByIsActive(Boolean isActive);
}

