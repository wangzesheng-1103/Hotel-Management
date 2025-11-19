package com.hotel.entity;

import com.hotel.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "booking")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String orderNumber; // 订单号
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer; // 客户
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room; // 房间
    
    @Column(nullable = false)
    private LocalDate checkInDate; // 入住日期
    
    @Column(nullable = false)
    private LocalDate checkOutDate; // 退房日期
    
    @Column(nullable = false)
    private Integer nights; // 入住天数
    
    @Column(nullable = false)
    private Integer guests; // 入住人数
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice; // 总价
    
    @Column(precision = 10, scale = 2)
    private BigDecimal deposit; // 押金
    
    @Column(precision = 10, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO; // 已支付金额
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING; // 订单状态
    
    private LocalDateTime checkInTime; // 实际入住时间
    
    private LocalDateTime checkOutTime; // 实际退房时间
    
    @Column(columnDefinition = "TEXT")
    private String remarks; // 备注
    
    @Column(updatable = false)
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

