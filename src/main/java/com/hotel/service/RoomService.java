package com.hotel.service;

import com.hotel.entity.Room;
import com.hotel.enums.RoomStatus;
import com.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;
    
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }
    
    public List<Room> getActiveRooms() {
        return roomRepository.findByActiveTrue();
    }
    
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房间不存在"));
    }
    
    public List<Room> getRoomsByStatus(RoomStatus status) {
        return roomRepository.findByStatus(status);
    }
    
    public List<Room> getRoomsByRoomType(Long roomTypeId) {
        return roomRepository.findByRoomTypeId(roomTypeId);
    }
    
    public Map<String, Long> getRoomStatusStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        for (RoomStatus status : RoomStatus.values()) {
            statistics.put(status.name(), roomRepository.countByStatus(status));
        }
        return statistics;
    }
    
    @Transactional
    public Room createRoom(Room room) {
        return roomRepository.save(room);
    }
    
    @Transactional
    public Room updateRoom(Long id, Room room) {
        Room existingRoom = getRoomById(id);
        existingRoom.setRoomNumber(room.getRoomNumber());
        existingRoom.setRoomType(room.getRoomType());
        existingRoom.setFloor(room.getFloor());
        existingRoom.setStatus(room.getStatus());
        existingRoom.setRemarks(room.getRemarks());
        existingRoom.setActive(room.getActive());
        return roomRepository.save(existingRoom);
    }
    
    @Transactional
    public Room updateRoomStatus(Long id, RoomStatus status) {
        Room room = getRoomById(id);
        room.setStatus(status);
        return roomRepository.save(room);
    }
    
    @Transactional
    public void deleteRoom(Long id) {
        roomRepository.deleteById(id);
    }
}

