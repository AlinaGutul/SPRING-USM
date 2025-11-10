package com.example.carbooking.specifications;

import com.example.carbooking.models.Vehicle;
import org.springframework.data.jpa.domain.Specification;

import java.util.function.BiFunction;

public class VehicleSpecificationBuilder {

    private Specification<Vehicle> spec;

    public VehicleSpecificationBuilder() {
        this.spec = Specification.where(null);
    }

    public <T> VehicleSpecificationBuilder apply(BiFunction<VehicleSpecificationBuilder, T, Specification<Vehicle>> function, T value) {
        if (value != null) {
            Specification<Vehicle> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and(newSpec);
            }
        }
        return this;
    }

    public <T> VehicleSpecificationBuilder negate(BiFunction<VehicleSpecificationBuilder, T, Specification<Vehicle>> function, T value) {
        if (value != null) {
            Specification<Vehicle> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and((root, query, cb) ->
                        cb.not(newSpec.toPredicate(root, query, cb)));
            }
        }
        return this;
    }

    public Specification<Vehicle> withVendor(String vendor) {
        return (vendor != null && !vendor.isEmpty()) ? (root, query, cb) ->
                cb.equal(root.get("vendor"), vendor) : null;
    }

    public Specification<Vehicle> withModel(String model) {
        return (model != null && !model.isEmpty()) ? (root, query, cb) ->
                cb.equal(root.get("model"), model) : null;
    }

    public Specification<Vehicle> build() {
        return spec;
    }
}
