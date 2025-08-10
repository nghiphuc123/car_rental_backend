package com.carRentalSpring.carRentalSpring.dto;

import com.carRentalSpring.carRentalSpring.enums.BookCarStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.Date;

@Data
public class BookACarDto {
    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fromDate;

    @JsonFormat (pattern = "yyyy-MM-dd")
    private Date toDate;

    private Long days;

    private Long price;

    private BookCarStatus bookCarStatus;

    private Long carId;

    private Long userId;

    private String username;

    private String email;

    private Long quantity;

    private String carName;

    private String brandName;

    private Long unitPrice;

    private String address;

    private String driverLicenseImage;

    private String identityCardImage;

//    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "UTC")
    private OffsetDateTime createdDate;

    private Boolean isSelfDriving;

}
