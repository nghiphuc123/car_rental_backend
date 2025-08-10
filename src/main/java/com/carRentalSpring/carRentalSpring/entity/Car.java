package com.carRentalSpring.carRentalSpring.entity;

import com.carRentalSpring.carRentalSpring.dto.CarDto;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
@Table(name = "cars")
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    private Brand brand;

    private String color;

    private String name;

    private String type;

    private String transmission;

    private String description;

    private Long price;

    private Date year;

    private Integer seats;

    private Long quantity;

    private boolean available;

//    @Column(columnDefinition = "longblob")
//    private byte[] image;

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CarImage> images = new ArrayList<>();

    public CarDto getCarDto(){
        CarDto carDto = new CarDto();
        carDto.setId(id);
        carDto.setName(name);
        if (brand != null) {
            carDto.setBrand(brand.getName());
            carDto.setBrandId(brand.getId());
        }
        carDto.setColor(color);
        carDto.setPrice(price);
        carDto.setDescription(description);
        carDto.setType(type);
        carDto.setTransmission(transmission);
        carDto.setYear(year);
        carDto.setSeats(seats);
        carDto.setQuantity(quantity);
        carDto.setAvailable(available);
        carDto.setReturnedImages(
                images.stream().map(CarImage::getImage).toList()
        );
        return carDto;
    }

}
