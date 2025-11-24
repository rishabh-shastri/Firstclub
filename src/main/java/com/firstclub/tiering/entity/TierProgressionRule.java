package com.firstclub.tiering.entity;

import com.firstclub.membership.entity.Tier;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class TierProgressionRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_tier_id", nullable = false)
    private Tier sourceTier; // e.g., Silver

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_tier_id", nullable = false)
    private Tier targetTier; // e.g., Gold

    @Column(name = "criteria_type", nullable = false)
    private String criteriaType; // e.g., "ORDER_COUNT", "TOTAL_VALUE" (Matches Strategy Type)

    @Column(name = "criteria_value", nullable = false)
    private String criteriaValue; // e.g., "10", "500.00"

    @Column(name = "time_frame_months", nullable = false)
    private Integer timeFrameMonths; // e.g., 3 (Check metrics over the last 3 months)

}
