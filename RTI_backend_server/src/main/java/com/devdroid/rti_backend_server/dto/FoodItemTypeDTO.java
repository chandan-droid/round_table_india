package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodItemTypeDTO {
    private Long itemTypeId;
    private String name;
    private String description;
    private Boolean isActive;
}

