package tech.ada.resource;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;

import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

@QuarkusTest
public class BookingResourceIntegrationTest {
    private final LocalDate today = LocalDate.now();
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

    private static Long createBooking() throws JsonProcessingException {
        Long vehicleId = createVehicle();
        LocalDate today = LocalDate.now();
        String locationHeader = RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                         {
                           "vehicleId": %d,
                           "customerName": "João Teste",
                           "startDate": "%s",
                           "endDate": "%s"
                         }
                        """.formatted(vehicleId,today,today.plusDays(2)))
                .post( "api/v1/bookings")
                .then()
                .statusCode(201).extract().header("Location");

        Long bookingId = Long.parseLong(locationHeader.substring(locationHeader.lastIndexOf("/") + 1));

        return  bookingId;
    }

    @Test
    void shouldCreateBooking() throws JsonProcessingException {
        Long vehicleId = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                         {
                           "vehicleId": %d,
                           "customerName": "João Teste",
                           "startDate": "%s",
                           "endDate": "%s"
                         }
                        """.formatted(vehicleId,today,today.plusDays(2)))
                .post( "api/v1/bookings")
                .then()
                .statusCode(201);
    }

    @Test
    void ShouldNotCreateWithWrongData () throws JsonProcessingException {
        Long vehicleId = createVehicle();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                         {
                           "vehicleId": %d,
                           "customerName": "João Teste",
                           "startDate": "%s",
                           "endDate": "%s"
                         }
                        """.formatted(vehicleId,today,today.plusMonths(-1)))
                .post( "api/v1/bookings")
                .then()
                .statusCode(400);
    }

    @Test
    void ShouldCancelBooking() throws JsonProcessingException {


        Long bookingId = createBooking();
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                         {
                             "status":"CANCELED"
                         }
                        """)
                .patch( "api/v1/bookings/" + bookingId )
                .then()
                .statusCode(204);
    }

    @Test
    void ShouldFinishBooking() throws JsonProcessingException {
        Long bookingId = createBooking();

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                         {
                             "status":"FINISHED"
                         }
                        """)
                .patch( "api/v1/bookings/" + bookingId)
                .then()
                .statusCode(204);
    }

    @Test
    void shouldThrowsBookingWithInicialDateBeforeToday() throws JsonProcessingException {

           Long vehicleId = createVehicle();

           Response response = RestAssured.given()
            .contentType(ContentType.JSON)
            .body("""
                     {
                       "vehicleId": %d,
                       "customerName": "João Teste",
                       "startDate": "%s",
                       "endDate": "%s"
                     }
                    """.formatted(vehicleId,today.minusDays(2),today.plusDays(30)))
            .post( "api/v1/bookings");
//            .then()
//            .statusCode(201);
            String message = response.getBody().asString();
            Assertions.assertEquals(400, response.getStatusCode());

            Assertions.assertTrue(message.contains("A data de início não pode ser anterior ao dia de hoje"));

    }

    @Test
    void shouldThrowsBookingWithEndDateBeforeInicialDate() throws JsonProcessingException {

        Long vehicleId = createVehicle();

        Response response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body("""
                     {
                       "vehicleId": %d,
                       "customerName": "João Teste",
                       "startDate": "%s",
                       "endDate": "%s"
                     }
                    """.formatted(vehicleId,today.plusDays(30),today))
                .post( "api/v1/bookings");
//            .then()
//            .statusCode(201);
        String message = response.getBody().asString();
        Assertions.assertEquals(400, response.getStatusCode());

        Assertions.assertTrue(message.contains("Data final do aluguel menor que Data inicial!"));

    }

}
