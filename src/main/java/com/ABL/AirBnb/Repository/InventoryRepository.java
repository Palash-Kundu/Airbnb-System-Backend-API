package com.ABL.AirBnb.Repository;

import com.ABL.AirBnb.Entity.Hotel;
import com.ABL.AirBnb.Entity.Inventory;
import com.ABL.AirBnb.Entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory,Long> {
    void deleteByRoomId(Room room);
    @Query("""
            SELECT DISTINCT i.hotelId
            FROM Inventory i
            WHERE i.city = :city
            AND  i.date BETWEEN :startDate AND :endDate
            AND (i.totalCount - i.bookedCount >= :roomCount)
            AND i.closed = false
            GROUP BY i.hotelId , i.roomId
            HAVING COUNT(i.date) >= :dateCount
            """)
    Page<Hotel> searchAvailableInventoriesBasedOnInput
                                      (Pageable pageable,
                                       String city,
                                       LocalDate startDate,
                                       LocalDate endDate,
                                       Integer roomCount,
                                       Long dateCount );

    @Query("""
            SELECT i
            FROM Inventory i
            WHERE i.hotelId.id = :hotelId
            AND i.roomId.id = :roomId
            AND i.date BETWEEN :checkinDate AND :checkoutDate
            AND i.closed = false
            AND (i.totalCount - i.bookedCount - i.reservedCount>= :roomCount)
            """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAvailableInventoriesAndLock(Long hotelId, Long roomId,
                                                    LocalDate checkinDate, LocalDate checkoutDate,
                                                    Integer roomCount);

    List<Inventory> findByHotelIdAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);

    @Query("""
            SELECT i
            FROM Inventory i
            WHERE i.hotelId.id = :hotelId
            AND i.roomId.id = :roomId
            AND i.date BETWEEN :checkinDate AND :checkoutDate
            AND i.closed = false
            AND (i.totalCount - i.bookedCount >= :roomCount)
            """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Inventory> findAndLockReservedInventories(Long hotelId, Long roomId,
                                                    LocalDate checkinDate, LocalDate checkoutDate,
                                                    Integer roomCount);
    @Modifying
    @Query("""
            UPDATE Inventory i
                SET i.bookedCount = i.bookedCount + :roomCount,
                    i.reservedCount = i.reservedCount - :roomCount
            WHERE  i.hotelId.id = :hotelId
                AND i.roomId.id = :roomId
                AND i.date BETWEEN :checkinDate AND :checkoutDate
                AND i.totalCount - i.bookedCount >= :roomCount
                AND i.reservedCount >= :roomCount
                AND i.closed = false
            """)
    Integer confirmBooking(Long hotelId, Long roomId,
                                   LocalDate checkinDate, LocalDate checkoutDate,
                                   Integer roomCount);

    @Modifying
    @Query("""
            UPDATE Inventory i
                SET i.bookedCount = i.bookedCount - :roomCount
            WHERE  i.hotelId.id = :hotelId
                AND i.roomId.id = :roomId
                AND i.date BETWEEN :checkinDate AND :checkoutDate
                AND i.totalCount - i.bookedCount >= :roomCount
                AND i.closed = false
            """)
    Integer cancelBooking(Long hotelId, Long roomId,
                           LocalDate checkinDate, LocalDate checkoutDate,
                           Integer roomCount);
}
