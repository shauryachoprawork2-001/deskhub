package com.kannan.project.DeskHub.repository;

import com.kannan.project.DeskHub.Entity.DeskInventory;
import com.kannan.project.DeskHub.Entity.DeskType;
import com.kannan.project.DeskHub.Entity.Space;
import com.kannan.project.DeskHub.dto.DeskTypePriceDto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DeskInventoryRepository extends JpaRepository<DeskInventory, Long> {

    void deleteByDeskType(DeskType deskType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i FROM DeskInventory i
            WHERE i.deskType.id = :deskTypeId
              AND i.date BETWEEN :startDate AND :endDate
              AND i.closed = false
              AND (i.totalCount - i.bookedCount - i.reservedCount) >= :desksCount
            """)
    List<DeskInventory> findAndLockAvailableInventory(
            @Param("deskTypeId") Long deskTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("desksCount") Integer desksCount
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i FROM DeskInventory i
            WHERE i.deskType.id = :deskTypeId
              AND i.date BETWEEN :startDate AND :endDate
              AND (i.totalCount - i.bookedCount) >= :desksCount
              AND i.closed = false
            """)
    List<DeskInventory> findAndLockReservedInventory(
            @Param("deskTypeId") Long deskTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("desksCount") int desksCount
    );

    @Modifying
    @Query("""
            UPDATE DeskInventory i
            SET i.reservedCount = i.reservedCount + :desksCount
            WHERE i.deskType.id = :deskTypeId
              AND i.date BETWEEN :startDate AND :endDate
              AND (i.totalCount - i.bookedCount - i.reservedCount) >= :desksCount
              AND i.closed = false
            """)
    void initReservation(
            @Param("deskTypeId") Long deskTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("desksCount") int desksCount
    );

    @Modifying
    @Query("""
            UPDATE DeskInventory i
            SET i.reservedCount = i.reservedCount - :desksCount,
                i.bookedCount   = i.bookedCount   + :desksCount
            WHERE i.deskType.id = :deskTypeId
              AND i.date BETWEEN :startDate AND :endDate
              AND (i.totalCount - i.bookedCount) >= :desksCount
              AND i.reservedCount >= :desksCount
              AND i.closed = false
            """)
    void confirmReservation(
            @Param("deskTypeId") Long deskTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("desksCount") int desksCount
    );

    @Modifying
    @Query("""
            UPDATE DeskInventory i
            SET i.bookedCount = i.bookedCount - :desksCount
            WHERE i.deskType.id = :deskTypeId
              AND i.date BETWEEN :startDate AND :endDate
              AND (i.totalCount - i.bookedCount) >= :desksCount
              AND i.closed = false
            """)
    void cancelReservation(
            @Param("deskTypeId") Long deskTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("desksCount") int desksCount
    );

    List<DeskInventory> findBySpaceAndDateBetween(Space space, LocalDate startDate, LocalDate endDate);

    List<DeskInventory> findByDeskTypeOrderByDate(DeskType deskType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i FROM DeskInventory i
            WHERE i.deskType.id = :deskTypeId
              AND i.date BETWEEN :startDate AND :endDate
            """)
    List<DeskInventory> getInventoryAndLockBeforeUpdate(
            @Param("deskTypeId") Long deskTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Modifying
    @Query("""
            UPDATE DeskInventory i
            SET i.surgeFactor = :surgeFactor,
                i.closed      = :closed
            WHERE i.deskType.id = :deskTypeId
              AND i.date BETWEEN :startDate AND :endDate
            """)
    void updateInventory(
            @Param("deskTypeId") Long deskTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("closed") boolean closed,
            @Param("surgeFactor") BigDecimal surgeFactor
    );

    @Query("""
            SELECT new com.kannan.project.DeskHub.dto.DeskTypePriceDto(
                i.deskType,
                CASE
                    WHEN COUNT(i) = :dateCount THEN AVG(i.price)
                    ELSE NULL
                END
            )
            FROM DeskInventory i
            WHERE i.space.id = :spaceId
              AND i.date BETWEEN :startDate AND :endDate
              AND (i.totalCount - i.bookedCount) >= :desksCount
              AND i.closed = false
            GROUP BY i.deskType
            """)
    List<DeskTypePriceDto> findDeskTypeAveragePrice(
            @Param("spaceId") Long spaceId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("desksCount") Long desksCount,
            @Param("dateCount") Long dateCount
    );
}
