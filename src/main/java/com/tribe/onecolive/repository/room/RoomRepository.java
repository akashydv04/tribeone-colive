package com.tribe.onecolive.repository.room;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tribe.onecolive.model.room.Room;
import com.tribe.onecolive.model.room.RoomStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    /**
     * Find all rooms by property ID
     */
    @Query("SELECT r FROM Room r WHERE r.property.id = :propertyId")
    List<Room> findByPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * Find all available rooms by property ID
     */
    @Query("SELECT r FROM Room r WHERE r.property.id = :propertyId AND r.status = :status")
    List<Room> findByPropertyIdAndStatus(@Param("propertyId") Long propertyId, @Param("status") RoomStatus status);
    
    /**
     * Find all available rooms by property ID
     */
    @Query("SELECT r FROM Room r WHERE r.property.id = :propertyId AND r.status = 'AVAILABLE'")
    List<Room> findAvailableRoomsByPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * Find rooms that can accommodate more tenants (not fully occupied)
     */
    @Query("SELECT r FROM Room r WHERE r.property.id = :propertyId AND r.currentOccupancy < r.maxOccupancy")
    List<Room> findRoomsWithAvailableSpace(@Param("propertyId") Long propertyId);
    
    /**
     * Find room by unique room ID
     */
    Optional<Room> findByUniqueRoomId(String uniqueRoomId);
    
    /**
     * Find room by property ID and room number
     */
    @Query("SELECT r FROM Room r WHERE r.property.id = :propertyId AND r.roomNumber = :roomNumber")
    Optional<Room> findByPropertyIdAndRoomNumber(@Param("propertyId") Long propertyId, @Param("roomNumber") String roomNumber);
    
    /**
     * Check if room exists and is available
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Room r WHERE r.property.id = :propertyId AND r.roomNumber = :roomNumber AND r.status = 'AVAILABLE'")
    boolean isRoomAvailable(@Param("propertyId") Long propertyId, @Param("roomNumber") String roomNumber);
    
    /**
     * Check if room exists and can accommodate more tenants
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Room r WHERE r.property.id = :propertyId AND r.roomNumber = :roomNumber AND r.currentOccupancy < r.maxOccupancy")
    boolean canRoomAccommodateMoreTenants(@Param("propertyId") Long propertyId, @Param("roomNumber") String roomNumber);
    
    /**
     * Get total available rooms count for a property
     */
    @Query("SELECT COUNT(r) FROM Room r WHERE r.property.id = :propertyId AND r.status = 'AVAILABLE'")
    long countAvailableRoomsByPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * Get total occupied rooms count for a property
     */
    @Query("SELECT COUNT(r) FROM Room r WHERE r.property.id = :propertyId AND r.status = 'OCCUPIED'")
    long countOccupiedRoomsByPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * Find rooms by status
     */
    List<Room> findByStatus(RoomStatus status);
    
    /**
     * Update room occupancy
     */
    @Query("UPDATE Room r SET r.currentOccupancy = :occupancy WHERE r.id = :roomId")
    void updateRoomOccupancy(@Param("roomId") Long roomId, @Param("occupancy") Integer occupancy);
    
    /**
     * Update room status
     */
    @Query("UPDATE Room r SET r.status = :status WHERE r.id = :roomId")
    void updateRoomStatus(@Param("roomId") Long roomId, @Param("status") RoomStatus status);
    
    /**
     * Delete all rooms for a property
     */
    @Query("DELETE FROM Room r WHERE r.property.id = :propertyId")
    void deleteByPropertyId(@Param("propertyId") Long propertyId);
}