package com.kannan.project.DeskHub.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(
        uniqueConstraints = @UniqueConstraint(
                name = "unique_space_desktype_date",
                columnNames = {"space_id", "desk_type_id", "date"}
        ))
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeskInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "space_id", nullable = false)
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "desk_type_id", nullable = false)
    private DeskType deskType;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, columnDefinition = "INTEGER DEFAULT 0")
    private Integer bookedCount;

    @Column(nullable = false, columnDefinition = "INTEGER DEFAULT 0")
    private Integer reservedCount;

    @Column(nullable = false)
    private Integer totalCount;

    /**
     * Surge multiplier set by space operator (e.g. 1.5 for a busy conference day).
     */
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal surgeFactor;

    /**
     * Computed dynamic price for this desk type on this date.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private String city;

    /**
     * Operator can close a desk type on a specific date (e.g. maintenance, holiday).
     */
    @Column(nullable = false)
    private Boolean closed;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
