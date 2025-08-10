package com.carRentalSpring.carRentalSpring.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;

@Data
public class CarDto {
    private Long id;

    private String brand;

    private Long brandId;

    private String color;

    private String name;

    private String type;

    private String transmission;

    private String description;

    private Long price;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date year;

    private Integer seats;

    private Long quantity;

    private boolean available;

    // Sử dụng cho việc upload nhiều hình ảnh
    private List<MultipartFile> images;

    // Dùng để trả dữ liệu hình ảnh dưới dạng byte[] cho client (nếu cần)
    private List<byte[]> returnedImages;
}
