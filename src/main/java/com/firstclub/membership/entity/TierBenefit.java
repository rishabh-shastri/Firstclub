package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;

@Entity
@Data
@Table(name="tierbenefits")
public class TierBenefit {

    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "tier_id")
    private Tier tier;

    @ManyToOne
    @JoinColumn(name = "benefit_id")
    private Benefit benefit;

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

}
