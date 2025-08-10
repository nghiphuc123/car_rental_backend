package com.carRentalSpring.carRentalSpring.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class BrandResponseDto {
    private Long id;

    private String name;

    private byte[] image;

}
