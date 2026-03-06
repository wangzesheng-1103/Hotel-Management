package com.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "room_type")
public class RoomType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String typeName; // 房型名称
    
    @Column(columnDefinition = "TEXT")
    private String description; // 房型描述
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice; // 基础价格
    
    @Column(precision = 10, scale = 2)
    private BigDecimal weekendPrice; // 周末价格
    
    @Column(precision = 10, scale = 2)
    private BigDecimal holidayPrice; // 节假日价格
    
    @Column(nullable = false)
    private Integer maxOccupancy; // 最大入住人数
    
    @Column(nullable = false)
    private Double area; // 面积(平方米)
    
    private String bedType; // 床型
    
    private String facilities; // 设施(JSON格式存储)
    
    private String imageUrl; // 图片URL
    
    @Column(nullable = false)
    private Boolean active = true; // 是否启用
    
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

