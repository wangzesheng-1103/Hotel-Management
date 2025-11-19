package com.hotel.service;

import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.enums.OrderStatus;
import com.hotel.enums.RoomStatus;
import com.hotel.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RoomService roomService;
    
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }
    
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
    }
    
    public List<Booking> getBookingsByStatus(OrderStatus status) {
        return bookingRepository.findByStatus(status);
    }
    
    public List<Booking> getBookingsByCustomer(Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }
    
    public List<Booking> getBookingsByRoom(Long roomId) {
        return bookingRepository.findByRoomId(roomId);
    }
    
    @Transactional
    public Booking createBooking(Booking booking) {
        // 生成订单号
        String orderNumber = generateOrderNumber();
        booking.setOrderNumber(orderNumber);
        
        // 更新房间状态为已预订
        Room room = booking.getRoom();
        roomService.updateRoomStatus(room.getId(), RoomStatus.RESERVED);
        
        return bookingRepository.save(booking);
    }
    
    @Transactional
    public Booking updateBooking(Long id, Booking booking) {
        Booking existingBooking = getBookingById(id);
        existingBooking.setCustomer(booking.getCustomer());
        existingBooking.setRoom(booking.getRoom());
        existingBooking.setCheckInDate(booking.getCheckInDate());
        existingBooking.setCheckOutDate(booking.getCheckOutDate());
        existingBooking.setNights(booking.getNights());
        existingBooking.setGuests(booking.getGuests());
        existingBooking.setTotalPrice(booking.getTotalPrice());
        existingBooking.setDeposit(booking.getDeposit());
        existingBooking.setPaidAmount(booking.getPaidAmount());
        existingBooking.setRemarks(booking.getRemarks());
        return bookingRepository.save(existingBooking);
    }
    
    @Transactional
    public Booking confirmBooking(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus(OrderStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }
    
    @Transactional
    public Booking checkIn(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus(OrderStatus.CHECKED_IN);
        booking.setCheckInTime(LocalDateTime.now());
        
        // 更新房间状态为已入住
        roomService.updateRoomStatus(booking.getRoom().getId(), RoomStatus.OCCUPIED);
        
        return bookingRepository.save(booking);
    }
    
    @Transactional
    public Booking checkOut(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus(OrderStatus.CHECKED_OUT);
        booking.setCheckOutTime(LocalDateTime.now());
        
        // 更新房间状态为打扫中
        roomService.updateRoomStatus(booking.getRoom().getId(), RoomStatus.CLEANING);
        
        return bookingRepository.save(booking);
    }
    
    @Transactional
    public Booking cancelBooking(Long id) {
        Booking booking = getBookingById(id);
        booking.setStatus(OrderStatus.CANCELLED);
        
        // 如果房间是已预订状态，更新为空闲
        Room room = booking.getRoom();
        if (room.getStatus() == RoomStatus.RESERVED) {
            roomService.updateRoomStatus(room.getId(), RoomStatus.AVAILABLE);
        }
        
        return bookingRepository.save(booking);
    }
    
    @Transactional
    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }
    
    private String generateOrderNumber() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        int random = (int) (Math.random() * 1000);
        return "ORD" + timestamp + String.format("%03d", random);
    }
}

