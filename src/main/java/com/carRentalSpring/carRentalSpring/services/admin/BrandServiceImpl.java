package com.carRentalSpring.carRentalSpring.services.admin;

import com.carRentalSpring.carRentalSpring.dto.BrandDto;
import com.carRentalSpring.carRentalSpring.dto.CarDto;
import com.carRentalSpring.carRentalSpring.entity.Brand;
import com.carRentalSpring.carRentalSpring.entity.Car;
import com.carRentalSpring.carRentalSpring.repository.BrandRepository;
import com.carRentalSpring.carRentalSpring.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService{

    private final BrandRepository brandRepository;

    private final CarRepository carRepository;

    @Override
    public Brand createBrand(BrandDto brandDTO) {
        if (brandRepository.existsByName(brandDTO.getName())) {
            throw new RuntimeException("Brand already exists");
        }

        Brand brand = Brand.builder()
                .name(brandDTO.getName())
                .image(processImage(brandDTO))
                .noidung(brandDTO.getNoidung())
                .build();

        return brandRepository.save(brand);
    }

    @Override
    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }

    @Override
    public void deleteBrandById(Long id) {
        // Kiểm tra brand có tồn tại không
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy brand với ID này: " + id));

        // Kiểm tra xem còn xe nào thuộc brand này không
        if (carRepository.existsByBrand(brand)) {
            throw new RuntimeException("Không thể xoá brand vì vẫn còn xe thuộc brand này.");
        }

        // Nếu không còn xe, xoá brand
        brandRepository.deleteById(id);
    }


    private byte[] processImage(BrandDto dto) {
        try {
            return dto.getImage().getBytes();
        } catch (Exception e) {
            throw new RuntimeException("Image processing failed", e);
        }
    }

    public Brand getBrandById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Brand not found with id: " + id));
    }

    @Override
    public List<CarDto> getCarsByBrand(String name) {
        return carRepository.findByBrand_Name(name)
                .stream()
                .map(Car::getCarDto)
                .toList();
    }

    @Override
    public Brand updateBrand(Long id, BrandDto brandDto) {
        Brand existingBrand = brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thương hiệu với id: " + id));

        existingBrand.setName(brandDto.getName());
        existingBrand.setNoidung(brandDto.getNoidung());

        MultipartFile imageFile = brandDto.getImage();
        if (imageFile != null && !imageFile.isEmpty()) {
            byte[] imageBytes = saveImageAsBytes(imageFile);
            existingBrand.setImage(imageBytes);
        }

        return brandRepository.save(existingBrand);
    }

    private byte[] saveImageAsBytes(MultipartFile file) {
        try {
            return file.getBytes(); // ✅ Lấy dữ liệu nhị phân từ ảnh
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi đọc ảnh: " + e.getMessage());
        }
    }

}
