package com.carRentalSpring.carRentalSpring.services.admin;

import com.carRentalSpring.carRentalSpring.dto.BrandDto;
import com.carRentalSpring.carRentalSpring.dto.CarDto;
import com.carRentalSpring.carRentalSpring.entity.Brand;

import java.util.List;

public interface BrandService {

    Brand createBrand(BrandDto brandDto);

    List<Brand> getAllBrands();

    void deleteBrandById(Long id);

    Brand getBrandById(Long id);

    List<CarDto> getCarsByBrand(String name);

    Brand updateBrand(Long id, BrandDto brandDto);

}
