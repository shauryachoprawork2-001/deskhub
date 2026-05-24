package com.kannan.project.DeskHub.repository;

import com.kannan.project.DeskHub.Entity.Reservation;
import com.kannan.project.DeskHub.Entity.Space;
import com.kannan.project.DeskHub.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findBySpace(Space space);
    List<Reservation> findByUser(User user);
    Optional<Reservation> findByPaymentSessionId(String paymentSessionId);
    List<Reservation> findBySpaceAndCreatedAtBetween(Space space, LocalDateTime start, LocalDateTime end);
}
