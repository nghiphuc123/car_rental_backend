package com.carRentalSpring.carRentalSpring.entity;

import com.carRentalSpring.carRentalSpring.dto.UserDto;
import com.carRentalSpring.carRentalSpring.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Data
@Table(name = "users")
@Getter
@Setter
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String email;

    private String password;

    private String address;

    private String phone;

    private UserRole userRole;

    private Boolean isSelfDrive;

    @Column(columnDefinition = "LONGTEXT")
    private String driverLicenseImage;

    @Column(columnDefinition = "LONGTEXT")
    private String identityCardImage;

    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(userRole.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    public UserDto getUserDto(){
        UserDto userDto = new UserDto();
        userDto.setId(id);
        userDto.setName(name);
        userDto.setEmail(email);
        userDto.setAddress(address);
        userDto.setPhone(phone);
        userDto.setUserRole(userRole);
        userDto.setDriverLicenseImage(driverLicenseImage);
        userDto.setIdentityCardImage(identityCardImage);
//        userDto.setIsSelfDrive(isSelfDrive);
        return userDto;
    }

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Comment> comments;
}
