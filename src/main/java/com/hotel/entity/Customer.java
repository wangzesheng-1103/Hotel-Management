package com.hotel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "customer")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    private String name; // 姓名
    
    @Column(length = 20)
    private String phone; // 电话
    
    @Column(length = 18)
    private String idCard; // 身份证号
    
    @Column(length = 100)
    private String email; // 邮箱
    
    @Column(length = 10)
    private String gender; // 性别
    
    @Column(columnDefinition = "TEXT")
    private String address; // 地址
    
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

