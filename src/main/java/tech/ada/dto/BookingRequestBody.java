package tech.ada.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public class BookingRequestBody
{
    private Long vehicleId;

    @NotBlank(message = "customerName não pode ser vazio ou nulo")
    @Column(nullable = false)
    private String customerName;

    @FutureOrPresent(message = "A data de início não pode ser anterior ao dia de hoje")
    LocalDate startDate;

    @FutureOrPresent(message = "A data de fim não pode ser anterior ao dia de hoje")
    LocalDate endDate;

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
