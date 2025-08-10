package com.carRentalSpring.carRentalSpring.entity;


import com.carRentalSpring.carRentalSpring.dto.BookACarDto;
import com.carRentalSpring.carRentalSpring.enums.BookCarStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.OffsetDateTime;
import java.util.Date;

@Entity
@Data
public class BookACar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Temporal(TemporalType.DATE)
    private Date toDate;

    @Temporal(TemporalType.DATE)
    private Date fromDate;

    private Long days;

    private Long price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookCarStatus bookCarStatus;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private Car car;

    private Long quantity;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private OffsetDateTime createdDate;

    private Boolean isSelfDriving;

    public BookACarDto getBookACarDto(){
        BookACarDto bookACarDto = new BookACarDto();
        bookACarDto.setId(id);
        bookACarDto.setDays(days);
        bookACarDto.setBookCarStatus(bookCarStatus);
        bookACarDto.setPrice(price);
        bookACarDto.setToDate(toDate);
        bookACarDto.setFromDate(fromDate);
        bookACarDto.setEmail(user.getEmail());
        bookACarDto.setUsername(user.getName());
        bookACarDto.setUserId(user.getId());
        bookACarDto.setCarId(car.getId());
        bookACarDto.setQuantity(quantity);
        bookACarDto.setCarName(this.getCar().getName());
        bookACarDto.setBrandName(this.getCar().getBrand().getName());
        bookACarDto.setUnitPrice(this.getCar().getPrice());
        bookACarDto.setAddress(user.getAddress());
        bookACarDto.setDriverLicenseImage(user.getDriverLicenseImage());
        bookACarDto.setIdentityCardImage(user.getIdentityCardImage());
        bookACarDto.setCreatedDate(createdDate);
        bookACarDto.setIsSelfDriving(isSelfDriving);
        return bookACarDto;
    }
}
