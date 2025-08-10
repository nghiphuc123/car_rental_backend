package com.carRentalSpring.carRentalSpring.services.admin;


import com.carRentalSpring.carRentalSpring.dto.*;
import com.carRentalSpring.carRentalSpring.entity.BookACar;
import com.carRentalSpring.carRentalSpring.entity.Brand;
import com.carRentalSpring.carRentalSpring.entity.Car;
import com.carRentalSpring.carRentalSpring.entity.CarImage;
import com.carRentalSpring.carRentalSpring.enums.BookCarStatus;
import com.carRentalSpring.carRentalSpring.repository.BookACarRepository;
import com.carRentalSpring.carRentalSpring.repository.BrandRepository;
import com.carRentalSpring.carRentalSpring.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.carRentalSpring.carRentalSpring.services.admin.CarSpecification.*;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService{

    private final CarRepository carRepository;

    private final BookACarRepository bookACarRepository;

    private final BrandRepository brandRepository;

    @Override
    public boolean postCar(CarDto carDto) throws IOException {
        try {
            Car car = new Car();
            car.setName(carDto.getName());
            boolean exists = carRepository.existsByNameIgnoreCaseAndBrandId(carDto.getName(), carDto.getBrandId());
            if (exists) {
                throw new RuntimeException("Xe đã tồn tại trong thương hiệu này.");
            }
            Optional<Brand> brand = brandRepository.findById(carDto.getBrandId());
            if (brand.isPresent()) {
                car.setBrand(brand.get());

                if (carDto.getYear().after(new Date())) {
                    throw new IllegalArgumentException("Năm sản xuất không được lớn hơn hiện tại");
                }
            } else {
                return false; // không có brand hợp lệ
            }
            car.setColor(carDto.getColor());
            car.setPrice(carDto.getPrice());
            car.setYear(carDto.getYear());
            car.setType(carDto.getType());
            car.setSeats(carDto.getSeats());
            car.setDescription(carDto.getDescription());
            car.setTransmission(carDto.getTransmission());
            car.setQuantity(carDto.getQuantity());
            car.setAvailable(true);

            // Xử lý danh sách hình ảnh
            if (carDto.getImages() != null && !carDto.getImages().isEmpty()) {
                for (MultipartFile multipartFile : carDto.getImages()) {
                    CarImage carImage = new CarImage();
                    carImage.setImage(multipartFile.getBytes());
                    carImage.setCar(car);
                    car.getImages().add(carImage);
                }
            }

            carRepository.save(car);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    @Override
    public List<CarDto> getAllCars() {
        return carRepository.findAll().stream().map(Car::getCarDto).collect(Collectors.toList());
    }

    @Override
    public void deleteCar(Long id) {
        carRepository.deleteById(id);
    }

    @Override
    public CarDto getCarById(Long id) {
        Optional<Car> optionalCar = carRepository.findById(id);

        return optionalCar.map(Car::getCarDto).orElse(null);
    }

    @Override
    public BookACarDto getBookingById(Long bookingId) {
        return bookACarRepository.findById(bookingId)
                .map(BookACar::getBookACarDto)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đặt xe với ID: " + bookingId));
    }

    @Override
    public void deleteManyCars(List<Long> carIds) {
        carRepository.deleteAllById(carIds);
    }


    @Override
    public void deleteBookACar(Long bookingId) {
        Optional<BookACar> optional = bookACarRepository.findById(bookingId);
        if (optional.isPresent()) {
            BookACar booking = optional.get();

            // Chỉ cho phép xóa nếu trạng thái nằm trong các trạng thái cho phép
            BookCarStatus status = booking.getBookCarStatus();
            if (status == BookCarStatus.REJECTED
                    || status == BookCarStatus.CANCELLED_BY_USER
                    || status == BookCarStatus.CANCELLED_BY_ADMIN) {

                bookACarRepository.deleteById(bookingId);
            } else {
                throw new IllegalStateException("Không thể xóa đơn đặt xe ở trạng thái: " + status);
            }
        } else {
            throw new RuntimeException("Không tìm thấy đơn đặt xe với ID: " + bookingId);
        }
    }



    @Override
    public boolean updateCar(Long carId, CarDto carDto) throws IOException {
        Optional<Car> optionalCar = carRepository.findById(carId);
        if (optionalCar.isPresent()) {
            Car existingCar = optionalCar.get();
            if (carDto.getName() != null && carDto.getBrandId() != null) {
                Optional<Car> duplicateCar = carRepository.findByNameAndBrand_Id(carDto.getName(), carDto.getBrandId());

                if (duplicateCar.isPresent() && !Objects.equals(duplicateCar.get().getId(), carId)) {
                    // Có một xe khác trùng tên và hãng
                    return false;
                }
            }

            // Cập nhật dữ liệu cơ bản
            if (carDto.getPrice() != null) existingCar.setPrice(carDto.getPrice());
            if (carDto.getYear() != null) existingCar.setYear(carDto.getYear());
            if (carDto.getType() != null) existingCar.setType(carDto.getType());
            if (carDto.getDescription() != null) existingCar.setDescription(carDto.getDescription());
            if (carDto.getTransmission() != null) existingCar.setTransmission(carDto.getTransmission());
            if (carDto.getColor() != null) existingCar.setColor(carDto.getColor());
            if (carDto.getQuantity() != null) existingCar.setQuantity(carDto.getQuantity());
            if (carDto.getName() != null) existingCar.setName(carDto.getName());
            if (carDto.getBrandId() != null) {
                Optional<Brand> brand = brandRepository.findById(carDto.getBrandId());
                brand.ifPresent(existingCar::setBrand);
            }
            if (carDto.getSeats() != null) existingCar.setSeats(carDto.getSeats());

            // Cập nhật hình ảnh mới (nếu có)
            if (carDto.getImages() != null && !carDto.getImages().isEmpty()) {
                // Xóa hết ảnh cũ (nếu bạn muốn giữ ảnh cũ thì bỏ đoạn này)
                existingCar.getImages().clear();

                for (MultipartFile multipartFile : carDto.getImages()) {
                    CarImage newImage = new CarImage();
                    newImage.setImage(multipartFile.getBytes());
                    newImage.setCar(existingCar);
                    existingCar.getImages().add(newImage);
                }
            }

            carRepository.save(existingCar);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public List<BookACarDto> getBookings() {
        return bookACarRepository.findAll().stream().map(BookACar::getBookACarDto).collect(Collectors.toList());
    }

    @Override
    public boolean changeBookingStatus(Long bookingId, String status) {
        Optional<BookACar> optionalBookACar = bookACarRepository.findById(bookingId);
        if (optionalBookACar.isPresent()) {
            BookACar approvedBooking = optionalBookACar.get();
            Car car = approvedBooking.getCar();

            if (Objects.equals(status, "Approve")) {
                if (car.getQuantity() < approvedBooking.getQuantity()) {
                    approvedBooking.setBookCarStatus(BookCarStatus.REJECTED);
                    bookACarRepository.save(approvedBooking);
                    return false;
                }

                // Trừ số lượng xe khi duyệt
                car.setQuantity(car.getQuantity() - approvedBooking.getQuantity());
                car.setAvailable(car.getQuantity() > 0);

                approvedBooking.setBookCarStatus(BookCarStatus.APPROVED);
                carRepository.save(car);
                bookACarRepository.save(approvedBooking);

                // Sau khi duyệt, từ chối các đơn còn lại cùng xe, trùng ngày, trạng thái PENDING
                List<BookACar> pendingBookings = bookACarRepository
                        .findAllByCarIdAndBookCarStatus(car.getId(), BookCarStatus.PENDING);

                long remainingQuantity = car.getQuantity();

                for (BookACar pending : pendingBookings) {
                    // Kiểm tra trùng ngày
                    if (isDateOverlapped(
                            approvedBooking.getFromDate(), approvedBooking.getToDate(),
                            pending.getFromDate(), pending.getToDate()
                    )) {
                        int quantityRequested = pending.getQuantity() != null ? pending.getQuantity().intValue() : 0;
                        if (quantityRequested <= remainingQuantity) {
                            remainingQuantity -= quantityRequested;
                            // Giữ nguyên trạng thái PENDING để admin duyệt sau
                        } else {
                            pending.setBookCarStatus(BookCarStatus.REJECTED);
                            bookACarRepository.save(pending);
                        }
                    }
                }


                return true;
            }

            else if (Objects.equals(status, "Reject")) {
                approvedBooking.setBookCarStatus(BookCarStatus.REJECTED);

                if (car != null) {
                    car.setAvailable(true);
                    carRepository.save(car);
                }

                bookACarRepository.save(approvedBooking);
                return true;
            }
        }

        return false;
    }


    // Hàm kiểm tra trùng ngày
    private boolean isDateOverlapped(Date start1, Date end1, Date start2, Date end2) {
        return !(end1.before(start2) || start1.after(end2));
    }

    @Scheduled(cron = "0 0 0 * * *") // Chạy lúc 00:00 mỗi ngày
    public void autoReturnCars() {
        List<BookACar> bookings = bookACarRepository.findAllByBookCarStatus(BookCarStatus.APPROVED);
        Date now = new Date();

        for (BookACar booking : bookings) {
            if (booking.getToDate().before(now)) {
                Car car = booking.getCar();

                if (car != null) {
                    // Trả lại số lượng xe
                    long currentQuantity = car.getQuantity();
                    long returnQuantity = booking.getQuantity();
                    long newQuantity = currentQuantity + returnQuantity;
                    car.setQuantity(newQuantity);

                    // Nếu sau khi trả có xe thì set lại available
                    if (newQuantity > 0) {
                        car.setAvailable(true);
                    }

                    carRepository.save(car);
                }

                // Cập nhật trạng thái đơn thành COMPLETED
                booking.setBookCarStatus(BookCarStatus.COMPLETED);
                bookACarRepository.save(booking);
            }
        }
    }


    @Override
    public boolean approveCancelBooking(Long bookingId) {
        Optional<BookACar> optional = bookACarRepository.findById(bookingId);
        if (optional.isPresent()) {
            BookACar booking = optional.get();

            if (booking.getBookCarStatus() == BookCarStatus.WAITING_FOR_CANCEL_APPROVAL) {
                booking.setBookCarStatus(BookCarStatus.CANCELLED_BY_ADMIN);

                Car car = booking.getCar();
                if (car != null) {
                    // Tăng lại số lượng xe
                    if (car.getQuantity() != null && booking.getQuantity() != null) {
                        car.setQuantity(car.getQuantity() + booking.getQuantity());
                    }

                    // Nếu quantity > 0 thì available = true
                    if (car.getQuantity() != null && car.getQuantity() > 0) {
                        car.setAvailable(true);
                    }

                    carRepository.save(car);
                }

                bookACarRepository.save(booking);
                return true;
            }
        }
        return false;
    }


    @Override
    public List<BookACarDto> getBookingsByUserId(Long userId) {
        return bookACarRepository.findAllByUserId(userId).stream().map(BookACar::getBookACarDto).collect(Collectors.toList());
    }


    @Override
    public CarDtoListDto searchCar(SearchCarDto searchCarDto) {
        Specification<Car> spec = Specification
                .where(nameContains(searchCarDto.getName()))
                .and(brandContains(searchCarDto.getBrand()))
                .and(typeContains(searchCarDto.getType()))
                .and(transmissionContains(searchCarDto.getTransmission()))
                .and(colorContains(searchCarDto.getColor()))
                .and(seatEquals(searchCarDto.getSeats()))
                .and(availableEquals(searchCarDto.getAvailable()));

        List<Car> carList = carRepository.findAll(spec);

        CarDtoListDto result = new CarDtoListDto();
        result.setCarDtoList(carList.stream().map(Car::getCarDto).collect(Collectors.toList()));
        return result;
    }

}
