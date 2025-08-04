package tech.ada.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import tech.ada.model.Vehicle;

@RegisterRestClient(configKey = "vehicle-api")
public interface VehicleApiClient {
    @GET
    @Path("/api/v1/vehicles/{vehicleId}")
    Vehicle findById(@PathParam("vehicleId") Long id);
}
