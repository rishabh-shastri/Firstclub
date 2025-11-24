package com.firstclub.membership.dto;

import com.firstclub.membership.entity.Plan;
import com.firstclub.membership.entity.Subscription;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Accessors(chain = true)
@Data
@NoArgsConstructor
public class SubscriptionDTO {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(length = 36)
    private String id;

    private String userId;

    private Plan plan;

    private Instant validFrom;

    private Instant validTill;

    private String status;

    private Instant cancellationDate;


    public SubscriptionDTO(Subscription subscription) {
        this.setId(subscription.getId());
        this.setUserId(subscription.getUser().getId());
        this.setPlan(subscription.getPlan());
        this.setValidFrom(subscription.getValidFrom());
        this.setValidTill(subscription.getValidTill());
        this.setStatus(subscription.getStatus());
        this.setCancellationDate(subscription.getCancellationDate());

    }
}
