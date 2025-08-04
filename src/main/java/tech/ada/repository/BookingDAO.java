package tech.ada.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import tech.ada.model.Booking;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class BookingDAO implements PanacheRepository<Booking> {
    public List<Booking> findByVehicleAndDateRange(Long vehicleId, LocalDate start, LocalDate end) {
        return find("vehicleId = ?1 AND startDate BETWEEN ?2 AND ?3", vehicleId, start, end).list();
    }

}
