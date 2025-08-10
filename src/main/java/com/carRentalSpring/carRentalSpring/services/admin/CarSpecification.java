package com.carRentalSpring.carRentalSpring.services.admin;

import com.carRentalSpring.carRentalSpring.entity.Car;
import org.springframework.data.jpa.domain.Specification;

public class CarSpecification {
    public static Specification<Car> nameContains(String name) {
        return (root, query, cb) ->
                name == null ? null : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Car> brandContains(String brand) {
        return (root, query, cb) ->
                brand == null ? null : cb.like(cb.lower(root.get("brand").get("name")), "%" + brand.toLowerCase() + "%");
    }

    public static Specification<Car> typeContains(String type) {
        return (root, query, cb) ->
                type == null ? null : cb.like(cb.lower(root.get("type")), "%" + type.toLowerCase() + "%");
    }

    public static Specification<Car> transmissionContains(String transmission) {
        return (root, query, cb) ->
                transmission == null ? null : cb.like(cb.lower(root.get("transmission")), "%" + transmission.toLowerCase() + "%");
    }

    public static Specification<Car> colorContains(String color) {
        return (root, query, cb) ->
                color == null ? null : cb.like(cb.lower(root.get("color")), "%" + color.toLowerCase() + "%");
    }

    public static Specification<Car> seatEquals(Integer seats) {
        return (root, query, cb) ->
                seats == null ? null : cb.equal(root.get("seats"), seats);
    }

    public static Specification<Car> availableEquals(Boolean available) {
        return (root, query, cb) ->
                available == null ? null : cb.equal(root.get("available"), available);
    }

    public static Specification<Car> priceGreaterThanOrEqual(Long minPrice) {
        return (root, query, cb) ->
                minPrice == null ? null : cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<Car> priceLessThanOrEqual(Long maxPrice) {
        return (root, query, cb) ->
                maxPrice == null ? null : cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

}
