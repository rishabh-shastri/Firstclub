package com.firstclub.tiering.service;

import com.firstclub.membership.dto.UpdateMembershipDTO;
import com.firstclub.membership.entity.Subscription;
import com.firstclub.membership.entity.Tier;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.repository.SubscriptionRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.tiering.criteria.TierProgressionCriteria;
import com.firstclub.tiering.entity.TierProgressionRule;
import com.firstclub.tiering.repository.TierProgressionRuleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.firstclub.membership.constants.Constants.ACTIVE_SUBSCRIPTION;

@Slf4j
@Service
public class TieringService {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TierProgressionRuleRepository ruleRepository;
    private final Map<String, TierProgressionCriteria> criteriaStrategies;
    private final SubscriptionService subscriptionService;

    public TieringService(UserRepository userRepository,
                          SubscriptionRepository subscriptionRepository,
                          TierProgressionRuleRepository ruleRepository,
                          List<TierProgressionCriteria> criteriaStrategies, SubscriptionService subscriptionService) {
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.ruleRepository = ruleRepository;

        // Populate the map for quick lookup (The heart of the Strategy Pattern injection)
        this.criteriaStrategies = criteriaStrategies.stream()
                .collect(Collectors.toMap(TierProgressionCriteria::getType, criteria -> criteria));
        this.subscriptionService = subscriptionService;
    }

    @Scheduled(cron = "0 0 * * * *") //running cron every hour to move users through tier based on order
    @Transactional // Ensures the whole batch runs in one transaction for concurrency
    public void evaluateTierProgression() {
        Instant now = Instant.now();
        // TODO : Use redis to get only those users who bought orders in last 1 hour
        // I know this is inefficient but it is 3AM and I am tired to write more code
        List<User> allUsers = userRepository.findAll();
        List<TierProgressionRule> allRules = ruleRepository.findAll();

        for (User user : allUsers) {
            try {
                evaluateUser(user, allRules, now);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
        }
    }

    private void evaluateUser(User user, List<TierProgressionRule> allRules, Instant now) throws Exception {
        Subscription subscription = subscriptionRepository.findByUserId(user.getId())
                .orElse(null);

        if (subscription == null || !subscription.getStatus().equals(ACTIVE_SUBSCRIPTION.name())) {
            return; // Skip inactive or non-existent subscriptions
        }

        // Filter rules relevant to the user's current tier (e.g., from Silver to Gold)
        List<TierProgressionRule> applicableRules = allRules.stream()
                .filter(rule -> rule.getSourceTier().equals(subscription.getPlan().getTier()))
                .toList();

        for (TierProgressionRule rule : applicableRules) {
            TierProgressionCriteria criteria = criteriaStrategies.get(rule.getCriteriaType());

            if (criteria == null) {
                // Log a warning: rule type not implemented!
                continue;
            }
            // Strategy Design Pattern
            // Execute the specific Strategy
            if (criteria.isCriteriaMet(user, rule, now)) {
                // If met, promote the user and stop evaluating lower priority rules
                promoteUserTier(subscription, rule.getTargetTier());
                return;
            }
        }

    }

    @Transactional
    protected void promoteUserTier(Subscription subscription, Tier newTier) throws Exception {

        UpdateMembershipDTO updateMembershipDTO = new UpdateMembershipDTO();
        updateMembershipDTO.setUserId(subscription.getUser().getId());
        updateMembershipDTO.setNewTierId(newTier.getId());
        subscriptionService.updateMembership(updateMembershipDTO);
    }
}
