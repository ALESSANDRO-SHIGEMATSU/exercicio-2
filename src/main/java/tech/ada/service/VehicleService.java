        package tech.ada.service;

        import io.quarkus.panache.common.Page;
        import jakarta.enterprise.context.ApplicationScoped;
        import jakarta.transaction.Transactional;
        import jakarta.validation.Valid;
        import jakarta.ws.rs.DefaultValue;
        import jakarta.ws.rs.QueryParam;
        import tech.ada.dto.VehicleRequestBody;
        import tech.ada.dto.VehicleResponseBody;
        import tech.ada.model.Vehicle;
        import tech.ada.repository.VehicleDAO;

        import java.util.List;

        @ApplicationScoped
        public class VehicleService {

            VehicleDAO vehicleDAO;

            public VehicleService(VehicleDAO vehicleDAO) {
                this.vehicleDAO = vehicleDAO;
            }

            @Transactional
            public Vehicle create(@Valid VehicleRequestBody body){
                Vehicle vehicle = new Vehicle(
                        body.getModel(),
                        body.getYear(),
                        body.getEngine(),
                        body.getBrand()
                );

                vehicleDAO.persist(vehicle);
                return vehicle;
            }

            @Transactional
            public List<VehicleResponseBody> listAll(Integer page,Integer size){
                List<Vehicle> vehicles = vehicleDAO.findAll()
                        .page(Page.of(page, size))
                        .list();

                return vehicles
                        .stream()
                        .map(vehicle -> {
                            return new VehicleResponseBody(vehicle);
                        })
                        .toList();
//
            }

            @Transactional
            public Vehicle findById( Long id ){
                return vehicleDAO.findById(id);
            }

            @Transactional
            public void  delete(Long id){
                vehicleDAO.deleteById(id);
            }

            @Transactional
            public void update(Long id, Vehicle vehicle){
                Vehicle foundVehicle = vehicleDAO.findById(id);

                if(foundVehicle == null) return;

                if (vehicle.getModel() != null) {
                    foundVehicle.setModel(vehicle.getModel());
                }

                if (vehicle.getYear() != null) {
                    foundVehicle.setYear( vehicle.getYear() );
                }
                if (vehicle.getEngine() != null) {
                    foundVehicle.setEngine( vehicle.getEngine() );
                }
                if (vehicle.getStatus() != null) {
                    foundVehicle.setStatus( vehicle.getStatus() );
                }
            }

        }
