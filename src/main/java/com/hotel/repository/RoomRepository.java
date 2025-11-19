package com.hotel.repository;

import com.hotel.entity.Room;
import com.hotel.enums.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByActiveTrue();
    
    List<Room> findByStatus(RoomStatus status);
    
    List<Room> findByRoomTypeId(Long roomTypeId);
    
    @Query("SELECT COUNT(r) FROM Room r WHERE r.status = ?1")
    Long countByStatus(RoomStatus status);
}

