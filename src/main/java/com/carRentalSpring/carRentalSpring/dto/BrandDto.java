package com.carRentalSpring.carRentalSpring.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@Builder
public class BrandDto {

    private String name;

    private MultipartFile image;

    private String noidung;
}
