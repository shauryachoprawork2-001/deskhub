package com.kannan.project.DeskHub.repository;

import com.kannan.project.DeskHub.Entity.Space;
import com.kannan.project.DeskHub.Entity.SpaceMinPrice;
import com.kannan.project.DeskHub.dto.SpacePriceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface SpaceMinPriceRepository extends JpaRepository<SpaceMinPrice, Long> {

    @Query("""
            SELECT new com.kannan.project.DeskHub.dto.SpacePriceDto(i.space, AVG(i.price))
            FROM SpaceMinPrice i
            WHERE i.space.city = :city
                AND i.date BETWEEN :startDate AND :endDate
                AND i.space.active = true
           GROUP BY i.space
           """)
    Page<SpacePriceDto> findSpacesWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("desksCount") Integer desksCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );

    Optional<SpaceMinPrice> findBySpaceAndDate(Space space, LocalDate date);
}
