package tech.ada.repository;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import tech.ada.model.Vehicle;

@ApplicationScoped
public class VehicleDAO implements PanacheRepository<Vehicle> {
}
