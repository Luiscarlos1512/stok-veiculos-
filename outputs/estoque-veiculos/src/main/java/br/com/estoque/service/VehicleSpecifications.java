package br.com.estoque.service;

import br.com.estoque.domain.Vehicle;
import br.com.estoque.domain.VehicleStatus;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class VehicleSpecifications {

    private VehicleSpecifications() {
    }

    public static Specification<Vehicle> brand(Long brandId) {
        return (root, query, cb) -> brandId == null ? null
                : cb.equal(root.get("model").get("brand").get("id"), brandId);
    }

    public static Specification<Vehicle> model(Long modelId) {
        return (root, query, cb) -> modelId == null ? null
                : cb.equal(root.get("model").get("id"), modelId);
    }

    public static Specification<Vehicle> minimumPrice(BigDecimal value) {
        return (root, query, cb) -> value == null ? null
                : cb.greaterThanOrEqualTo(root.get("price"), value);
    }

    public static Specification<Vehicle> maximumPrice(BigDecimal value) {
        return (root, query, cb) -> value == null ? null
                : cb.lessThanOrEqualTo(root.get("price"), value);
    }

    public static Specification<Vehicle> year(Integer value) {
        return (root, query, cb) -> value == null ? null : cb.equal(root.get("year"), value);
    }

    public static Specification<Vehicle> status(VehicleStatus value) {
        return (root, query, cb) -> value == null ? null : cb.equal(root.get("status"), value);
    }
}
