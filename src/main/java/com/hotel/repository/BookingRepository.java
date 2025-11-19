package com.hotel.repository;

import com.hotel.entity.Booking;
import com.hotel.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStatus(OrderStatus status);
    
    List<Booking> findByCustomerId(Long customerId);
    
    List<Booking> findByRoomId(Long roomId);
    
    @Query("SELECT b FROM Booking b WHERE b.checkInDate <= :date AND b.checkOutDate >= :date AND b.status IN :statuses")
    List<Booking> findBookingsByDateAndStatuses(@Param("date") LocalDate date, @Param("statuses") List<OrderStatus> statuses);
    
    @Query("SELECT SUM(b.paidAmount) FROM Booking b WHERE b.status = :status AND b.createTime BETWEEN :startTime AND :endTime")
    BigDecimal sumPaidAmountByStatusAndTimeRange(@Param("status") OrderStatus status, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status AND b.createTime BETWEEN :startTime AND :endTime")
    Long countByStatusAndTimeRange(@Param("status") OrderStatus status, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.createTime BETWEEN :startTime AND :endTime")
    Long countByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}

