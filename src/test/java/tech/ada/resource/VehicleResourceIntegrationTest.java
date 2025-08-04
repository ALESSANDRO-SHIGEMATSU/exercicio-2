package tech.ada.resource;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class VehicleResourceIntegrationTest {

    private static Long createVehicle() throws JsonProcessingException {
        String locationHeader = RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                         {
                           "brand": "Fiatfd",
                           "model": "Mobi",
                           "year": 2002,
                           "engine": "1.0"
                         }
                        """)
                .post( "api/v1/vehicles")
                .then()
                .statusCode(201).extract().header("Location");

        Long vehicleId = Long.parseLong(locationHeader.substring(locationHeader.lastIndexOf("/") + 1));

        return vehicleId;
    }

    @Test
    void shouldNotBeNullModelBrandAndEngine() throws JsonProcessingException{


        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                           "brand": "",
                           "model": "Mobi",
                           "year": 2002,
                           "engine": "1.0"
                         }
                        """)
                .post( "api/v1/vehicles" )
                .then()
                .statusCode(400);
    }

    @Test
    void shouldRentedWhenCurrentStatusIsAvaliable() throws JsonProcessingException{
        Long idVehicle = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "RENTED"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);
    }

    @Test
    void shouldUmderMaintenanceWhenCurrentStatusIsAvaliable() throws JsonProcessingException{
        Long idVehicle = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "UNDER_MAINTENANCE"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);
    }

    @Test
    void shouldNotRentedWhenCurrentStatusIsUnderMaintenance() throws JsonProcessingException{
        Long idVehicle = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "UNDER_MAINTENANCE"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "RENTED"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(409);
    }

    @Test
    void shouldAvailableWhenCurrentStatusIsUnderMaintenance() throws JsonProcessingException{
        Long idVehicle = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "UNDER_MAINTENANCE"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "AVAILABLE"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);
    }

    @Test
    void shouldUnderMaintenanceWhenCurrentStatusIsRented() throws JsonProcessingException{
        Long idVehicle = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "RENTED"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "UNDER_MAINTENANCE"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);
    }

    @Test
    void shouldAvailableWhenCurrentStatusIsRented() throws JsonProcessingException{
        Long idVehicle = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "RENTED"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                          {
                            "status": "AVAILABLE"
                          }
                        """)
                .patch( "api/v1/vehicles/" + idVehicle )
                .then()
                .statusCode(204);
    }

    @Test
    void shouldReturnStatus201WhenValidVehicle() throws JsonProcessingException{
        RestAssured.given()
                .contentType("application/json")
                .body("""
                         {
                           "brand": "Fiatfd",
                           "model": "Mobi",
                           "year": 2002,
                           "engine": "1.0"
                         }
                        """)
                .post( "api/v1/vehicles")
                .then()
                .statusCode(201);


    }

    @Test
    void shouldReturnStatus200WhenListAllVehicle() throws JsonProcessingException{
        RestAssured.given()
                .get( "api/v1/vehicles")
                .then()
                .statusCode(200);


    }

    @Test
    void shouldReturnStatus404WhenVehicleNotFound() throws JsonProcessingException{
        RestAssured.given()
                .get( "api/v1/vehicles/123")
                .then()
                .statusCode(404);


    }
}
