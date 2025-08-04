package tech.ada.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import tech.ada.model.VehicleStatus;

import java.time.Year;

public class VehicleRequestBody {

    @NotBlank(message = "model não pode ser vazio ou nulo")
    @Column(nullable = false)
    private String model;

    private VehicleStatus status;

    @PastOrPresent
    @NotNull(message = "Year não pode nulo")
    @Column(nullable = false)
    private Year year;

    @NotBlank(message = "engine não pode ser vazio ou vazio")
    @Column(nullable = false)
    private String engine;

    @NotBlank(message = "brand não pode servazio ou  vazio")
    @Column(nullable = false)
    private String brand;


    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public Year getYear() {
        return year;
    }

    public void setYear(Year year) {
        this.year = year;
    }

    public String getEngine() {
        return engine;
    }

    public void setEngine(String engine) {
        this.engine = engine;
    }

    public String getBrand() { return brand; }

    public void setBrand(String brand){ this.brand = brand;}
}
