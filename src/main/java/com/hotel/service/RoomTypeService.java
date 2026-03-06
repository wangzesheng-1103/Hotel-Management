package com.hotel.service;

import com.hotel.entity.RoomType;
import com.hotel.repository.RoomTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomTypeService {
    private final RoomTypeRepository roomTypeRepository;
    
    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAll();
    }
    
    public List<RoomType> getActiveRoomTypes() {
        return roomTypeRepository.findByActiveTrue();
    }
    
    public RoomType getRoomTypeById(Long id) {
        return roomTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房型不存在"));
    }
    
    @Transactional
    public RoomType createRoomType(RoomType roomType) {
        return roomTypeRepository.save(roomType);
    }
    
    @Transactional
    public RoomType updateRoomType(Long id, RoomType roomType) {
        RoomType existingRoomType = getRoomTypeById(id);
        existingRoomType.setTypeName(roomType.getTypeName());
        existingRoomType.setDescription(roomType.getDescription());
        existingRoomType.setBasePrice(roomType.getBasePrice());
        existingRoomType.setWeekendPrice(roomType.getWeekendPrice());
        existingRoomType.setHolidayPrice(roomType.getHolidayPrice());
        existingRoomType.setMaxOccupancy(roomType.getMaxOccupancy());
        existingRoomType.setArea(roomType.getArea());
        existingRoomType.setBedType(roomType.getBedType());
        existingRoomType.setFacilities(roomType.getFacilities());
        existingRoomType.setImageUrl(roomType.getImageUrl());
        existingRoomType.setActive(roomType.getActive());
        return roomTypeRepository.save(existingRoomType);
    }
    
    @Transactional
    public void deleteRoomType(Long id) {
        roomTypeRepository.deleteById(id);
    }
}

