package com.carRentalSpring.carRentalSpring.dto;

import lombok.Data;

@Data
public class SearchCarDto {

    private String name;

    private String brand;

    private String type;

    private String transmission;

    private String color;

    private Integer seats;

    private Boolean available;

    private Long minPrice;

    private Long maxPrice;

}
