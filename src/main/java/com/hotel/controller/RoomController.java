package com.hotel.controller;

import com.hotel.dto.Result;
import com.hotel.entity.Room;
import com.hotel.enums.RoomStatus;
import com.hotel.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/rooms")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;
    
    @GetMapping
    public Result<List<Room>> getAllRooms() {
        return Result.success(roomService.getAllRooms());
    }
    
    @GetMapping("/active")
    public Result<List<Room>> getActiveRooms() {
        return Result.success(roomService.getActiveRooms());
    }
    
    @GetMapping("/{id}")
    public Result<Room> getRoomById(@PathVariable Long id) {
        return Result.success(roomService.getRoomById(id));
    }
    
    @GetMapping("/status/{status}")
    public Result<List<Room>> getRoomsByStatus(@PathVariable RoomStatus status) {
        return Result.success(roomService.getRoomsByStatus(status));
    }
    
    @GetMapping("/room-type/{roomTypeId}")
    public Result<List<Room>> getRoomsByRoomType(@PathVariable Long roomTypeId) {
        return Result.success(roomService.getRoomsByRoomType(roomTypeId));
    }
    
    @GetMapping("/statistics")
    public Result<Map<String, Long>> getRoomStatusStatistics() {
        return Result.success(roomService.getRoomStatusStatistics());
    }
    
    @PostMapping
    public Result<Room> createRoom(@RequestBody Room room) {
        return Result.success(roomService.createRoom(room));
    }
    
    @PutMapping("/{id}")
    public Result<Room> updateRoom(@PathVariable Long id, @RequestBody Room room) {
        return Result.success(roomService.updateRoom(id, room));
    }
    
    @PatchMapping("/{id}/status")
    public Result<Room> updateRoomStatus(@PathVariable Long id, @RequestParam RoomStatus status) {
        return Result.success(roomService.updateRoomStatus(id, status));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return Result.success(null);
    }
}

