package br.com.estoque.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private VehicleModel model;

    @Column(name = "manufacture_year", nullable = false)
    private Integer year;

    @Column(nullable = false, length = 40)
    private String color;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Long mileage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VehicleStatus status;

    protected Vehicle() {
    }

    public Vehicle(VehicleModel model, Integer year, String color, BigDecimal price,
                   Long mileage, VehicleStatus status) {
        update(model, year, color, price, mileage, status);
    }

    public void update(VehicleModel model, Integer year, String color, BigDecimal price,
                       Long mileage, VehicleStatus status) {
        this.model = model;
        this.year = year;
        this.color = color;
        this.price = price;
        this.mileage = mileage;
        this.status = status;
    }

    public Long getId() { return id; }
    public VehicleModel getModel() { return model; }
    public Integer getYear() { return year; }
    public String getColor() { return color; }
    public BigDecimal getPrice() { return price; }
    public Long getMileage() { return mileage; }
    public VehicleStatus getStatus() { return status; }
}
