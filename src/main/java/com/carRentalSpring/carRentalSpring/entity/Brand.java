package com.carRentalSpring.carRentalSpring.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Entity
@Data
@Table(name = "brands")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Lob // Chỉ định đây là một đối tượng lớn (BLOB hoặc CLOB tùy thuộc vào kiểu)
    @Column(columnDefinition = "LONGBLOB")
    private byte[] image;

    private String noidung;

}
