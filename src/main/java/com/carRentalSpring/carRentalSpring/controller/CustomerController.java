package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.dto.*;
import com.carRentalSpring.carRentalSpring.entity.Brand;
import com.carRentalSpring.carRentalSpring.entity.Contact;
import com.carRentalSpring.carRentalSpring.repository.ContactRepository;
import com.carRentalSpring.carRentalSpring.services.admin.BrandService;
import com.carRentalSpring.carRentalSpring.services.auth.jwt.UserService;
import com.carRentalSpring.carRentalSpring.services.customer.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    private final BrandService brandService;

    private final UserService userService;

    private final ContactRepository contactRepository;

    @GetMapping("/cars")
    public ResponseEntity<List<CarDto>> getAllCars(){
        List<CarDto> carDtoList = customerService.getAllCars();
        return ResponseEntity.ok(carDtoList);
    }

    @PostMapping("/car/book")
    public ResponseEntity<Void> bookACar(@RequestBody BookACarDto bookACarDto) {
        boolean success = customerService.bookACar(bookACarDto);
        if(success) return ResponseEntity.status(HttpStatus.CREATED).build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @GetMapping("/car/{carId}")
    public ResponseEntity<CarDto> getCarById(@PathVariable Long carId) {
        CarDto carDto = customerService.getCarById(carId);
        if(carDto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(carDto);
    }

    @GetMapping("/car/bookings/{userId}")
    public ResponseEntity<List<BookACarDto>> getBookingsByUserId(@PathVariable Long userId){
        return ResponseEntity.ok(customerService.getBookingsByUserId(userId));
    }

    @GetMapping("/brands")
    public ResponseEntity<List<BrandResponseDto>> getAllBrands() {
        List<Brand> brands = brandService.getAllBrands();
        List<BrandResponseDto> brandDtos = brands.stream()
                .map(brand -> BrandResponseDto.builder()
                        .id(brand.getId())
                        .name(brand.getName())
                        .image(brand.getImage())
                        .build())
                .toList();
        return ResponseEntity.ok(brandDtos);
    }

    @PostMapping("/car/search")
    public ResponseEntity<?> searchCar(@RequestBody SearchCarDto searchCarDto) {
        return ResponseEntity.ok(customerService.searchCar(searchCarDto));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        Optional<UserDto> userDtoOptional = userService.getUserById(id);
        return userDtoOptional.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/brand/{id}")
    public ResponseEntity<Brand> getBrandById(@PathVariable Long id) {
        Brand brand = brandService.getBrandById(id);
        return ResponseEntity.ok(brand);
    }

    @GetMapping("/brand/{id}/cars")
    public ResponseEntity<List<CarDto>> getCarsByBrandId(@PathVariable Long id) {
        Brand brand = brandService.getBrandById(id);
        List<CarDto> cars = brandService.getCarsByBrand(brand.getName());
        return ResponseEntity.ok(cars);
    }

    @PostMapping("/contact")
    public ResponseEntity<String> submitContact(@RequestBody Contact contact) {
        if (contact.getName() == null || contact.getEmail() == null || contact.getNoidung() == null) {
            return ResponseEntity.badRequest().body("Vui lòng điền đầy đủ thông tin liên hệ.");
        }

        contactRepository.save(contact);
        return ResponseEntity.status(HttpStatus.CREATED).body("Liên hệ đã được gửi thành công.");
    }


    @PutMapping("/users/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        try {
            UserDto updatedUser = userService.updateUser(id, userDto);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/car/bookings/{bookingId}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long bookingId, @RequestParam Long userId) {
        boolean success = customerService.cancelBooking(bookingId, userId);
        if (success) {
            return ResponseEntity.ok(
                    Map.of("success", true, "message", "Hủy đặt xe thành công.")
            );
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("success", false, "message", "Không tìm thấy đơn đặt xe.")
            );
        }
    }


}
