package com.carRentalSpring.carRentalSpring.repository;

import com.carRentalSpring.carRentalSpring.entity.Brand;
import com.carRentalSpring.carRentalSpring.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {
    // Tìm theo đối tượng Brand
    List<Car> findByBrand(Brand brand);

    // Hoặc tìm theo tên brand trong Brand entity (brand.name)
    List<Car> findByBrand_Name(String name);

    // Kiểm tra xem có xe nào thuộc brand đó không (dựa vào brand.name)
    boolean existsByBrand_Name(String name);

    // Hoặc nếu bạn có đối tượng Brand trong tay
    boolean existsByBrand(Brand brand);

    Optional<Car> findByNameAndBrand_Id(String name, Long brandId);

    boolean existsByNameIgnoreCaseAndBrandId(String name, Long brandId);

}
