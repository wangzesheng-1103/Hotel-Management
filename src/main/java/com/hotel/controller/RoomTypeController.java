package com.hotel.controller;

import com.hotel.dto.Result;
import com.hotel.entity.RoomType;
import com.hotel.service.RoomTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/room-types")
@RequiredArgsConstructor
public class RoomTypeController {
    private final RoomTypeService roomTypeService;
    
    @GetMapping
    public Result<List<RoomType>> getAllRoomTypes() {
        return Result.success(roomTypeService.getAllRoomTypes());
    }
    
    @GetMapping("/active")
    public Result<List<RoomType>> getActiveRoomTypes() {
        return Result.success(roomTypeService.getActiveRoomTypes());
    }
    
    @GetMapping("/{id}")
    public Result<RoomType> getRoomTypeById(@PathVariable Long id) {
        return Result.success(roomTypeService.getRoomTypeById(id));
    }
    
    @PostMapping
    public Result<RoomType> createRoomType(@RequestBody RoomType roomType) {
        return Result.success(roomTypeService.createRoomType(roomType));
    }
    
    @PutMapping("/{id}")
    public Result<RoomType> updateRoomType(@PathVariable Long id, @RequestBody RoomType roomType) {
        return Result.success(roomTypeService.updateRoomType(id, roomType));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteRoomType(@PathVariable Long id) {
        roomTypeService.deleteRoomType(id);
        return Result.success(null);
    }
}

