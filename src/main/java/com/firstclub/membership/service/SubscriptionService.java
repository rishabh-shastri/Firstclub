package com.firstclub.membership.service;

import com.firstclub.membership.dto.*;
import com.firstclub.membership.entity.*;
import com.firstclub.membership.repository.PlanRepository;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.TierBenefitRepository;
import com.firstclub.membership.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.firstclub.membership.constants.Constants.*;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TierBenefitRepository tierBenefitRepository;
    private final UserRepository userRepository;


    public List<PlanDetailDTO> getAllPlans() {
        List<Plan> plans = planRepository.findAll();

        // Fetch all tier benefits in one query
        Set<Tier> tiers = plans.stream()
                .map(Plan::getTier)
                .collect(Collectors.toSet());

        // creating map for tier and with their respective benefits

        Map<Tier, List<Benefit>> tierBenefitsMap = tiers.stream()
                .collect(Collectors.toMap(
                        tier -> tier,
                        tier -> tierBenefitRepository.findAlLByTier(tier).stream()
                                .map(TierBenefit::getBenefit)
                                .toList()
                ));

        return plans.stream()
                .map(plan -> buildPlanDetailDTO(plan, tierBenefitsMap))
                .toList();
    }

    // constructing dto for showing plans to user
    private PlanDetailDTO buildPlanDetailDTO(Plan plan, Map<Tier, List<Benefit>> tierBenefitsMap) {
        Tier tier = plan.getTier();
        List<BenefitDTO> benefitDTOs = tierBenefitsMap.getOrDefault(tier, Collections.emptyList())
                .stream()
                .map(this::mapToBenefitDTO)
                .toList();

        return new PlanDetailDTO()
                .setPlanId(plan.getId())
                .setName(plan.getName())
                .setDescription(plan.getDescription())
                .setPrice(plan.getPrice())
                .setTierName(tier.getName())
                .setDuration(plan.getDuration())
                .setBenefits(benefitDTOs);
    }

    private BenefitDTO mapToBenefitDTO(Benefit benefit) {
        return new BenefitDTO()
                .setName(benefit.getName())
                .setCode(benefit.getCode())
                .setId(benefit.getId())
                .setDescription(benefit.getDescription());
    }

    public SubscriptionDTO buyPlan(BuyPlanDTO buyPlanDTO) {
        Optional<Plan> plan = planRepository.findById(buyPlanDTO.getPlanId());
        Optional<User> user = userRepository.findById(buyPlanDTO.getUserId());
        if (plan.isPresent() && user.isPresent()) {
            Integer duration = plan.get().getDuration();
            Subscription subscription = Subscription.builder().plan(plan.get())
                    .user(user.get()).status(ACTIVE_SUBSCRIPTION.name())
                    .validFrom(Instant.now())
                    .validTill(Instant.now().plusSeconds(duration*86400)).build();
        //TODO : Optional can mark previous subscription inactive
            return new SubscriptionDTO(subscriptionRepository.save(subscription));
        } else if (user.isPresent()) {
            throw new IllegalArgumentException("Plan not found");
        } else {
            throw new IllegalArgumentException("User not found");
        }
    }

    public SubscriptionDTO getCurrentMembership(String userId) {
        Optional<Subscription> subscription = subscriptionRepository.findByUserIdAndStatus(userId, ACTIVE_SUBSCRIPTION.name());
        return subscription.map(SubscriptionDTO::new).orElse(null);
    }

    public SubscriptionDTO updateMembership(UpdateMembershipDTO updateMembershipDTO) throws Exception {
        Optional<Subscription> subscription = subscriptionRepository.findByUserIdAndStatus(updateMembershipDTO.getUserId(), ACTIVE_SUBSCRIPTION.name());
        if (subscription.isPresent()) {
            Subscription subscriptionToUpdate = subscription.get();
            String durationCode = subscriptionToUpdate.getPlan().getDurationCode();
            Optional<Plan> plan = planRepository.findByDurationCodeAndTierId(durationCode, updateMembershipDTO.getNewTierId());
            Optional<User> user = userRepository.findById(updateMembershipDTO.getUserId());
            if (plan.isPresent()) {
                Plan planToUpdate = plan.get();
                // marking old subscription as inactive
                subscriptionToUpdate.setStatus(INACTIVE_SUBSCRIPTION.name());
                // creating new subscription but keeping expiry date as previous one
                Subscription newSubscription = Subscription.builder().plan(planToUpdate)
                        .user(user.get()).status(ACTIVE_SUBSCRIPTION.name())
                        .validFrom(Instant.now())
                        .validTill(subscriptionToUpdate.getValidTill()).build();

                return new SubscriptionDTO(subscriptionRepository.save(newSubscription));
            } else {
                throw new Exception("New Plan not found");
            }
        } else {
            throw new IllegalArgumentException("Current Subscription not found");
        }
    }

    public SubscriptionDTO cancelSubscription(String userId) {
        Optional<Subscription> subscription = subscriptionRepository.findByUserIdAndStatus(userId, ACTIVE_SUBSCRIPTION.name());
        if (subscription.isPresent()) {
            Subscription subscriptionToUpdate = subscription.get();
            // updating status and cancellation date
            subscriptionToUpdate.setStatus(CANCELLED_SUBSCRIPTION.name());
            subscriptionToUpdate.setCancellationDate(Instant.now());
            subscriptionRepository.save(subscriptionToUpdate);
            return new SubscriptionDTO(subscriptionRepository.save(subscriptionToUpdate));
        } else {
            throw new IllegalArgumentException("Subscription not found");
        }
    }
}
