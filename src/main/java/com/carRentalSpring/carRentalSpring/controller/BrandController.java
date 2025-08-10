package com.carRentalSpring.carRentalSpring.controller;


import com.carRentalSpring.carRentalSpring.dto.BrandDto;
import com.carRentalSpring.carRentalSpring.entity.Brand;
import com.carRentalSpring.carRentalSpring.services.admin.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class BrandController {

    @Autowired
    private final BrandService brandService;

    @PostMapping("/brands")
    public ResponseEntity<Brand> createBrand(
            @RequestParam("name") String name,
            @RequestParam("image") MultipartFile image,
            @RequestParam("noidung") String noidung
    ) {
        BrandDto brandDto = new BrandDto(name, image, noidung);
        Brand created = brandService.createBrand(brandDto);
        return ResponseEntity.ok(created);
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<Brand>> getAllBrands() {
        List<Brand> brands = brandService.getAllBrands();
        return ResponseEntity.ok(brands);
    }

    @DeleteMapping("/brands/{id}")
    public ResponseEntity<String> deleteBrand(@PathVariable Long id) {
        try {
            brandService.deleteBrandById(id);
            return ResponseEntity.ok("Xóa thương hiệu thành công");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/brand/{id}")
    public ResponseEntity<Brand> getBrandById(@PathVariable Long id) {
        Brand brand = brandService.getBrandById(id);
        return ResponseEntity.ok(brand);
    }

    @PutMapping(value = "/brands/{id}", consumes = "multipart/form-data")
    public ResponseEntity<?> updateBrand(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam("noidung") String noidung
    ) {
        try {
            BrandDto brandDto = new BrandDto(name, image, noidung);
            Brand updated = brandService.updateBrand(id, brandDto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

}
