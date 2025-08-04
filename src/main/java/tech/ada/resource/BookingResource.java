package tech.ada.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tech.ada.dto.BookingRequestBody;
import tech.ada.dto.BookingResponseBody;
import tech.ada.dto.UpdateBookingStatusRequestBody;
import tech.ada.model.Booking;
import tech.ada.service.BookingService;

import java.net.URI;
import java.util.List;

@Path("api/v1/bookings")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

    BookingService bookingService;

    public BookingResource(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @POST
    public Response create(
        BookingRequestBody body
    ){
        try{
            Booking booking = bookingService.create(body);
            return Response.created(URI.create("api/v1/bookings/" + booking.getId())).build();
        }catch(IllegalArgumentException e){
            return Response.status( Response.Status.CONFLICT ).build();
        }

    }

    @GET
    @Path("{id}")
    public Response findById(@PathParam("id") Long id){
        Booking booking = bookingService.findById(id);

        if (booking == null) {
            return Response.status(404).build();
        }

        BookingResponseBody bookingResponseBody = new BookingResponseBody(booking);

        return Response.ok(
                bookingResponseBody
        ).build();
    }

    @GET
    public List<BookingResponseBody> findAll( @QueryParam("page") @DefaultValue("0") Integer page,
                                              @QueryParam("size") @DefaultValue("10") Integer size){
        return bookingService.listAll(page,size);
    }

    @PATCH
    @Path("{id}")
    public Response changeBooking(@PathParam("id") Long id, UpdateBookingStatusRequestBody body){
        Booking booking = bookingService.findById(id);
        if (booking==null) {
            return Response.status(404).build();
        }

        try{
            booking.setStatus(body.status());
        }catch( RuntimeException e){
            return Response.status( Response.Status.CONFLICT).build();
        }

        bookingService.update(id,body);

        return Response.noContent().build();
    }

    @DELETE
    @Path("{id}")
    public Response deleteBooking(@PathParam("id") Long id ){
        bookingService.delete(id);
        return Response.noContent().build();
    }
}
