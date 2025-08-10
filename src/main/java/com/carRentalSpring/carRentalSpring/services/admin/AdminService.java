package com.carRentalSpring.carRentalSpring.services.admin;

import com.carRentalSpring.carRentalSpring.dto.*;

import java.io.IOException;
import java.util.List;

public interface AdminService {

    boolean postCar(CarDto carDto) throws IOException;

    List<CarDto> getAllCars();

    void deleteCar(Long id);

    CarDto getCarById(Long id);

    boolean updateCar(Long carId, CarDto carDto) throws IOException;

    List<BookACarDto> getBookings();

    boolean changeBookingStatus(Long bookingId, String status);

    CarDtoListDto searchCar(SearchCarDto searchCarDto);

    boolean approveCancelBooking(Long bookingId);

    List<BookACarDto> getBookingsByUserId(Long userId);

    BookACarDto getBookingById(Long bookingId);

    void deleteManyCars(List<Long> carIds);

    void deleteBookACar(Long bookingId);

    void autoReturnCars();
}
