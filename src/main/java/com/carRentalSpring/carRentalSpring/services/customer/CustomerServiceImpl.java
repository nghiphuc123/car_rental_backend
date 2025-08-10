    package com.carRentalSpring.carRentalSpring.services.customer;
    
    import com.carRentalSpring.carRentalSpring.dto.BookACarDto;
    import com.carRentalSpring.carRentalSpring.dto.CarDto;
    import com.carRentalSpring.carRentalSpring.dto.CarDtoListDto;
    import com.carRentalSpring.carRentalSpring.dto.SearchCarDto;
    import com.carRentalSpring.carRentalSpring.entity.BookACar;
    import com.carRentalSpring.carRentalSpring.entity.Car;
    import com.carRentalSpring.carRentalSpring.entity.User;
    import com.carRentalSpring.carRentalSpring.enums.BookCarStatus;
    import com.carRentalSpring.carRentalSpring.repository.BookACarRepository;
    import com.carRentalSpring.carRentalSpring.repository.CarRepository;
    import com.carRentalSpring.carRentalSpring.repository.UserRepository;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.data.jpa.domain.Specification;
    import org.springframework.stereotype.Service;

    import java.util.*;
    import java.util.concurrent.TimeUnit;
    import java.util.stream.Collectors;
    
    import static com.carRentalSpring.carRentalSpring.services.admin.CarSpecification.*;
    import static com.carRentalSpring.carRentalSpring.services.admin.CarSpecification.seatEquals;
    
    @Slf4j
    @Service
    @RequiredArgsConstructor
    public class CustomerServiceImpl implements CustomerService{
        private  final CarRepository carRepository;
    
        private final UserRepository userRepository;
    
        private final BookACarRepository bookACarRepository;
    
        @Override
        public List<CarDto> getAllCars() {
            return carRepository.findAll().stream().map(Car::getCarDto).collect(Collectors.toList());
        }
    
        @Override
        public boolean bookACar(BookACarDto bookACarDto) {
            Date today = new Date();
    
            Optional<Car> optionalCar = carRepository.findById(bookACarDto.getCarId());
            Optional<User> optionalUser = userRepository.findById(bookACarDto.getUserId());
    
            if (optionalCar.isPresent() && optionalUser.isPresent()) {
                Car existingCar = optionalCar.get();
                User user = optionalUser.get();
    
                // Kiểm tra ngày nhập vào
                if (bookACarDto.getFromDate() == null || bookACarDto.getToDate() == null) {
                    throw new IllegalArgumentException("fromDate và toDate không được để trống");
                }
                if (bookACarDto.getFromDate().before(today)) {
                    throw new IllegalArgumentException("fromDate không được là ngày trong quá khứ");
                }
                if (bookACarDto.getToDate().before(bookACarDto.getFromDate())) {
                    throw new IllegalArgumentException("toDate không được trước fromDate");
                }
    
                // Kiểm tra riêng đơn đã duyệt của CHÍNH XE đang đặt

                List<BookACar> approvedBookings = bookACarRepository.findByCarIdAndBookCarStatus(
                        existingCar.getId(), BookCarStatus.APPROVED

                );
                log.info("===[DEBUG] Approved bookings in DB: {}", approvedBookings.size());


                // Tổng số xe đã được duyệt trong thời gian trùng
                long approvedQuantityInSamePeriod = approvedBookings.stream()
                        .filter(approved -> isDateOverlapped(
                                approved.getFromDate(), approved.getToDate(),
                                bookACarDto.getFromDate(), bookACarDto.getToDate()))
                        .mapToLong(BookACar::getQuantity)
                        .sum();

                log.info("===[DEBUG] Booking Request: carId={}, from={}, to={}, quantity={}",
                        bookACarDto.getCarId(), bookACarDto.getFromDate(), bookACarDto.getToDate(), bookACarDto.getQuantity());

                log.info("===[DEBUG] Xe gốc - Quantity: {}", existingCar.getQuantity());

                approvedBookings.forEach(b -> {
                    log.info("===[DEBUG] Đơn đã duyệt: bookingId={}, from={}, to={}, quantity={}, status={}",
                            b.getId(), b.getFromDate(), b.getToDate(), b.getQuantity(), b.getBookCarStatus());
                });


                // Kiểm tra số lượng còn lại trong kho
                if (bookACarDto.getQuantity() > existingCar.getQuantity()) {
                    throw new IllegalArgumentException("Số lượng đặt xe vượt quá số xe còn lại.");
                }


                // Kiểm tra số lượng
                if (bookACarDto.getQuantity() == null || bookACarDto.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Số lượng đặt xe không hợp lệ");
                }
                if (bookACarDto.getQuantity() > existingCar.getQuantity()) {
                    throw new IllegalArgumentException("Số lượng đặt xe vượt quá số xe còn lại");
                }

                if (Boolean.TRUE.equals(bookACarDto.getIsSelfDriving())) {
                    // Trường hợp TỰ LÁI
                    if (user.getDriverLicenseImage() == null || user.getDriverLicenseImage().isEmpty()) {
                        throw new IllegalArgumentException("Bạn cần cập nhật ảnh giấy phép lái xe trước khi đặt xe tự lái.");
                    }
                    if (user.getIdentityCardImage() == null || user.getIdentityCardImage().isEmpty()) {
                        throw new IllegalArgumentException("Bạn cần cập nhật ảnh CMND/CCCD trước khi đặt xe tự lái.");
                    }
                    if (user.getPhone() == null || user.getPhone().isEmpty() || user.getAddress() == null || user.getAddress().isEmpty()) {
                        throw new IllegalArgumentException("Vui lòng cập nhật số điện thoại và địa chỉ trước khi đặt xe tự lái.");
                    }
                } else {
                    // Trường hợp THUÊ CÓ TÀI XẾ
                    if (user.getIdentityCardImage() == null || user.getIdentityCardImage().isEmpty()) {
                        throw new IllegalArgumentException("Bạn cần cập nhật ảnh CMND/CCCD trước khi đặt xe có tài xế.");
                    }
                    if (user.getName() == null || user.getName().isEmpty()) {
                        throw new IllegalArgumentException("Vui lòng cập nhật họ tên trước khi đặt xe có tài xế.");
                    }
                    if (user.getEmail() == null || user.getEmail().isEmpty()) {
                        throw new IllegalArgumentException("Vui lòng cập nhật email trước khi đặt xe có tài xế.");
                    }
                    if (user.getPhone() == null || user.getPhone().isEmpty() || user.getAddress() == null || user.getAddress().isEmpty()) {
                        throw new IllegalArgumentException("Vui lòng cập nhật số điện thoại và địa chỉ trước khi đặt xe có tài xế.");
                    }
                }



                // Tính số ngày và tạo đơn
                long days = TimeUnit.MILLISECONDS.toDays(
                        bookACarDto.getToDate().getTime() - bookACarDto.getFromDate().getTime()
                ) + 1;
    
                BookACar bookACar = new BookACar();
                bookACar.setUser(user);
                bookACar.setCar(existingCar);
                bookACar.setBookCarStatus(BookCarStatus.PENDING);
                bookACar.setFromDate(bookACarDto.getFromDate());
                bookACar.setToDate(bookACarDto.getToDate());
                bookACar.setDays(days);
                bookACar.setIsSelfDriving(bookACarDto.getIsSelfDriving());
                bookACar.setCreatedDate(bookACarDto.getCreatedDate());
                bookACar.setQuantity(bookACarDto.getQuantity());
                bookACar.setPrice(existingCar.getPrice() * days * bookACarDto.getQuantity());
                bookACarRepository.save(bookACar);
                return true;
            }
    
            return false;
        }
    
        // Hàm kiểm tra ngày có trùng
        private boolean isDateOverlapped(Date start1, Date end1, Date start2, Date end2) {
            return !(end1.before(start2) || start1.after(end2));
        }


        private boolean isCarAvailableInDateRange(Car car, Date fromDate, Date toDate, long requestedQuantity) {
            List<BookACar> approvedBookings = bookACarRepository.findByCarIdAndBookCarStatus(car.getId(), BookCarStatus.APPROVED);

            for (Date date = normalizeDate(fromDate); !date.after(toDate); date = addDays(date, 1)) {
                int bookedOnDate = 0;

                for (BookACar booking : approvedBookings) {
                    Date bookingStart = normalizeDate(booking.getFromDate());
                    Date bookingEnd = normalizeDate(booking.getToDate());

                    if (!date.before(bookingStart) && !date.after(bookingEnd)) {
                        bookedOnDate += booking.getQuantity();
                    }
                }

                log.info("===[DEBUG] Ngày: {}, Đã đặt: {}, Yêu cầu mới: {}, Tổng tối đa: {}",
                        date, bookedOnDate, requestedQuantity, car.getQuantity());

                if (bookedOnDate + requestedQuantity > car.getQuantity()) {
                    log.warn("===[REJECTED] Không đủ xe vào ngày {}: đã đặt {}, yêu cầu thêm {}, tổng tối đa {}",
                            date, bookedOnDate, requestedQuantity, car.getQuantity());
                    return false;
                }
            }

            return true;
        }


        private Date addDays(Date date, int days) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.add(Calendar.DATE, days);
            return cal.getTime();
        }


        private Date normalizeDate(Date date) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTime();
        }


        @Override
        public CarDto getCarById(Long carId) {
            Optional<Car> optionalCar = carRepository.findById(carId);
            return optionalCar.map(Car::getCarDto).orElse(null);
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
                    .and(availableEquals(searchCarDto.getAvailable()))
                    .and(priceGreaterThanOrEqual(searchCarDto.getMinPrice()))
                    .and(priceLessThanOrEqual(searchCarDto.getMaxPrice()));
    
    
            List<Car> carList = carRepository.findAll(spec);
    
            CarDtoListDto result = new CarDtoListDto();
            result.setCarDtoList(carList.stream().map(Car::getCarDto).collect(Collectors.toList()));
    
            return result;
    
        }
    
        @Override
        public boolean cancelBooking(Long bookingId, Long userId) {
            Optional<BookACar> optional = bookACarRepository.findById(bookingId);
            if (optional.isPresent()) {
                BookACar booking = optional.get();
    
                // Kiểm tra người dùng đúng chủ sở hữu
                if (!Objects.equals(booking.getUser().getId(), userId)) return false;
    
                BookCarStatus status = booking.getBookCarStatus();
                if (status == BookCarStatus.PENDING) {
                    booking.setBookCarStatus(BookCarStatus.CANCELLED_BY_USER);
                    bookACarRepository.save(booking);
                    return true;
                } else if (status == BookCarStatus.APPROVED) {
                    booking.setBookCarStatus(BookCarStatus.WAITING_FOR_CANCEL_APPROVAL);
                    bookACarRepository.save(booking);
                    return true;
                }
            }
            return false;
        }
    }
