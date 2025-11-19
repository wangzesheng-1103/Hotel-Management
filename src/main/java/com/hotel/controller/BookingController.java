package com.hotel.controller;

import com.hotel.dto.Result;
import com.hotel.entity.Booking;
import com.hotel.enums.OrderStatus;
import com.hotel.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;
    
    @GetMapping
    public Result<List<Booking>> getAllBookings() {
        return Result.success(bookingService.getAllBookings());
    }
    
    @GetMapping("/{id}")
    public Result<Booking> getBookingById(@PathVariable Long id) {
        return Result.success(bookingService.getBookingById(id));
    }
    
    @GetMapping("/status/{status}")
    public Result<List<Booking>> getBookingsByStatus(@PathVariable OrderStatus status) {
        return Result.success(bookingService.getBookingsByStatus(status));
    }
    
    @GetMapping("/customer/{customerId}")
    public Result<List<Booking>> getBookingsByCustomer(@PathVariable Long customerId) {
        return Result.success(bookingService.getBookingsByCustomer(customerId));
    }
    
    @GetMapping("/room/{roomId}")
    public Result<List<Booking>> getBookingsByRoom(@PathVariable Long roomId) {
        return Result.success(bookingService.getBookingsByRoom(roomId));
    }
    
    @PostMapping
    public Result<Booking> createBooking(@RequestBody Booking booking) {
        return Result.success(bookingService.createBooking(booking));
    }
    
    @PutMapping("/{id}")
    public Result<Booking> updateBooking(@PathVariable Long id, @RequestBody Booking booking) {
        return Result.success(bookingService.updateBooking(id, booking));
    }
    
    @PostMapping("/{id}/confirm")
    public Result<Booking> confirmBooking(@PathVariable Long id) {
        return Result.success(bookingService.confirmBooking(id));
    }
    
    @PostMapping("/{id}/check-in")
    public Result<Booking> checkIn(@PathVariable Long id) {
        return Result.success(bookingService.checkIn(id));
    }
    
    @PostMapping("/{id}/check-out")
    public Result<Booking> checkOut(@PathVariable Long id) {
        return Result.success(bookingService.checkOut(id));
    }
    
    @PostMapping("/{id}/cancel")
    public Result<Booking> cancelBooking(@PathVariable Long id) {
        return Result.success(bookingService.cancelBooking(id));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return Result.success(null);
    }
}

