package com.hotel.service;

import com.hotel.enums.OrderStatus;
import com.hotel.enums.RoomStatus;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.CustomerRepository;
import com.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final CustomerRepository customerRepository;
    
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 今日数据
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        
        // 本月数据
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime monthStart = LocalDateTime.of(currentMonth.atDay(1), LocalTime.MIN);
        LocalDateTime monthEnd = LocalDateTime.of(currentMonth.atEndOfMonth(), LocalTime.MAX);
        
        // 房间统计
        Long totalRooms = roomRepository.count();
        Long availableRooms = roomRepository.countByStatus(RoomStatus.AVAILABLE);
        Long occupiedRooms = roomRepository.countByStatus(RoomStatus.OCCUPIED);
        Long reservedRooms = roomRepository.countByStatus(RoomStatus.RESERVED);
        
        statistics.put("totalRooms", totalRooms);
        statistics.put("availableRooms", availableRooms);
        statistics.put("occupiedRooms", occupiedRooms);
        statistics.put("reservedRooms", reservedRooms);
        
        // 入住率
        double occupancyRate = totalRooms > 0 ? (double) occupiedRooms / totalRooms * 100 : 0;
        statistics.put("occupancyRate", String.format("%.2f", occupancyRate));
        
        // 今日订单数（统计今天创建的所有订单）
        Long todayOrders = bookingRepository.countByTimeRange(todayStart, todayEnd);
        statistics.put("todayOrders", todayOrders);
        
        // 今日收入
        BigDecimal todayRevenue = bookingRepository.sumPaidAmountByStatusAndTimeRange(
                OrderStatus.CHECKED_OUT, todayStart, todayEnd);
        statistics.put("todayRevenue", todayRevenue != null ? todayRevenue : BigDecimal.ZERO);
        
        // 本月收入
        BigDecimal monthRevenue = bookingRepository.sumPaidAmountByStatusAndTimeRange(
                OrderStatus.CHECKED_OUT, monthStart, monthEnd);
        statistics.put("monthRevenue", monthRevenue != null ? monthRevenue : BigDecimal.ZERO);
        
        // 客户总数
        Long totalCustomers = customerRepository.count();
        statistics.put("totalCustomers", totalCustomers);
        
        // 近7天收入趋势
        List<Map<String, Object>> revenueData = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
            
            BigDecimal dayRevenue = bookingRepository.sumPaidAmountByStatusAndTimeRange(
                    OrderStatus.CHECKED_OUT, dayStart, dayEnd);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("revenue", dayRevenue != null ? dayRevenue : BigDecimal.ZERO);
            revenueData.add(dayData);
        }
        statistics.put("revenueData", revenueData);
        
        return statistics;
    }
}

