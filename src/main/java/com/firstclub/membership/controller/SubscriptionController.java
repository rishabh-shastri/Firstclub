package com.firstclub.membership.controller;

import com.firstclub.membership.dto.BuyPlanDTO;
import com.firstclub.membership.dto.PlanDetailDTO;
import com.firstclub.membership.dto.UpdateMembershipDTO;
import com.firstclub.membership.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    //get all plans with their benefits to show to user
    @GetMapping("/getAllPlans")
    public ResponseEntity<?> getAllPlans() {
        try {
            List<PlanDetailDTO> plans = subscriptionService.getAllPlans();

            if (plans.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(plans);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // to buy plan
    @PostMapping("/buyPlan")
    public ResponseEntity<?> buyPlan(@RequestBody BuyPlanDTO buyPlanDTO) {
        try {
            return ResponseEntity.ok(subscriptionService.buyPlan(buyPlanDTO));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // get details of current active membership
    @GetMapping("/getCurrentMembership")
    public ResponseEntity<?> getCurrentMembership(@RequestParam String userId) {
        try {
            return ResponseEntity.ok(subscriptionService.getCurrentMembership(userId));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // update member (upgrade or downgrade to different tier)
    @PostMapping("/updateMembership")
    public ResponseEntity<?> updateMembership(@RequestBody UpdateMembershipDTO updateMembershipDTO) {
        try {
            return ResponseEntity.ok(subscriptionService.updateMembership(updateMembershipDTO));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // to cancel an active subscription
    @PostMapping("/cancelSubscription")
    public ResponseEntity<?> cancelSubscription(@RequestParam String userId) {
        try {
            return ResponseEntity.ok(subscriptionService.cancelSubscription(userId));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

}
