package com.carRentalSpring.carRentalSpring.services.customer;

import com.carRentalSpring.carRentalSpring.dto.BookACarDto;
import com.carRentalSpring.carRentalSpring.dto.CarDto;
import com.carRentalSpring.carRentalSpring.dto.CarDtoListDto;
import com.carRentalSpring.carRentalSpring.dto.SearchCarDto;

import java.util.List;

public interface CustomerService {

    List<CarDto> getAllCars();

    boolean bookACar(BookACarDto bookACarDto);

    CarDto getCarById(Long carId);

    List<BookACarDto> getBookingsByUserId(Long userId);

    CarDtoListDto searchCar(SearchCarDto searchCarDto);

    boolean cancelBooking(Long bookingId, Long userId);
}
