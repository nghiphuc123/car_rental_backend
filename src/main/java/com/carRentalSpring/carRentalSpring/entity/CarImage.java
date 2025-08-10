package com.carRentalSpring.carRentalSpring.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "car_images")
public class CarImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(columnDefinition = "longblob")
    private byte[] image;

    @ManyToOne
    @JoinColumn(name = "car_id")
    private Car car;
}
