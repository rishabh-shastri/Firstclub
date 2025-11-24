package com.firstclub.membership.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;

@Entity
@Data
@Table(name="plans")
public class Plan {

    @Id
    private String id;

    private String name;

    private String description;

    private Integer duration;

    private String durationCode;

    @ManyToOne
    @JoinColumn(name = "tier_id")
    private Tier tier;

    private double price;

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

}
