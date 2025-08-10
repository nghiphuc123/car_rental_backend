package com.carRentalSpring.carRentalSpring.controller;

import com.carRentalSpring.carRentalSpring.dto.BookACarDto;
import com.carRentalSpring.carRentalSpring.dto.CarDto;
import com.carRentalSpring.carRentalSpring.dto.SearchCarDto;
import com.carRentalSpring.carRentalSpring.repository.BookACarRepository;
import com.carRentalSpring.carRentalSpring.services.admin.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/car")
    public ResponseEntity<?> postCar(@ModelAttribute CarDto carDto) throws IOException{
        boolean success = adminService.postCar(carDto);
        if(success){
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }else{
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/cars")
    public ResponseEntity<?> getAllCars(){
        return ResponseEntity.ok(adminService.getAllCars());
    }

    @DeleteMapping("/car/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id){
        adminService.deleteCar(id);
        return ResponseEntity.ok(null);
    }

    @GetMapping("/car/{id}")
    public ResponseEntity<CarDto> getCarById(@PathVariable Long id) {
        CarDto carDto = adminService.getCarById(id);
        return ResponseEntity.ok(carDto);
    }


    @PutMapping("/car/{carId}")
    public ResponseEntity<Void> updateCar(@PathVariable Long carId, @ModelAttribute CarDto carDto) throws IOException {
        try {
            boolean success = adminService.updateCar(carId, carDto);
            if(success) return ResponseEntity.status(HttpStatus.OK).build();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/car/bookings")
    public ResponseEntity<List<BookACarDto>> getBookings() {
        return ResponseEntity.ok(adminService.getBookings());
    }

    @GetMapping("/car/booking/{bookingId}/{status}")
    public ResponseEntity<?> changeBookingStatus(@PathVariable Long bookingId, @PathVariable String status) {
        boolean success = adminService.changeBookingStatus(bookingId, status);
        if( success) return ResponseEntity.ok().build();
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/car/bookings/{userId}")
    public ResponseEntity<List<BookACarDto>> getBookingsByUserId(@PathVariable Long userId){
        return ResponseEntity.ok(adminService.getBookingsByUserId(userId));
    }


    @GetMapping("/booking/{id}")
    public ResponseEntity<BookACarDto> getBookingById(@PathVariable Long id) {
        try {
            BookACarDto booking = adminService.getBookingById(id);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();

        }
    }


    @PostMapping("/car/search")
    public ResponseEntity<?> searchCar(@RequestBody SearchCarDto searchCarDto) {
        return ResponseEntity.ok(adminService.searchCar(searchCarDto));
    }


    @PutMapping("/booking/{bookingId}/approve-cancel")
    public ResponseEntity<?> approveCancel(@PathVariable Long bookingId) {
        boolean result = adminService.approveCancelBooking(bookingId);
        if (result) {
            return ResponseEntity.ok("Yêu cầu hủy đã được phê duyệt.");
        } else {
            return ResponseEntity.badRequest().body("Không thể phê duyệt yêu cầu hủy.");
        }
    }

    @DeleteMapping("/cars/delete-many")
    public ResponseEntity<Map<String, String>> deleteManyCars(@RequestBody List<Long> ids) {
        adminService.deleteManyCars(ids);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đã xóa các xe thành công.");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/booking/{bookingId}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long bookingId) {
        try {
            adminService.deleteBookACar(bookingId);
            return ResponseEntity.ok().body("Xóa đơn đặt xe thành công.");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/bookings/auto-return")
    public ResponseEntity<String> testAutoReturnCars() {
        adminService.autoReturnCars();
        return ResponseEntity.ok("Đã chạy hàm autoReturnCars()");
    }
}
