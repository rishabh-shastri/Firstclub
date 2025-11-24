package com.firstclub.tiering.criteria;

import com.firstclub.membership.entity.User;
import com.firstclub.tiering.dao.UserMetricDAO;
import com.firstclub.tiering.entity.TierProgressionRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

//Implementation of order count criteria for tier progression
@Component
@RequiredArgsConstructor
public class OrderCountCriteria implements TierProgressionCriteria {

    public static final String CRITERIA_TYPE = "ORDER_COUNT";
    private final UserMetricDAO userMetricDAO;


    @Override
    public boolean isCriteriaMet(User user, TierProgressionRule rule, Instant evaluationDate) {
        BigDecimal requiredValue = new BigDecimal(rule.getCriteriaValue());

        //Determine the time window
        Instant periodStart = evaluationDate.minus(rule.getTimeFrameMonths(), ChronoUnit.MONTHS);

        // Query the userMetricDAO
        BigDecimal actualValue = userMetricDAO.sumMetricValue(
                user.getId(), CRITERIA_TYPE, periodStart, evaluationDate);

        return Objects.requireNonNullElse(actualValue, BigDecimal.ZERO).compareTo(requiredValue) >= 0;
    }

    @Override
    public String getType() {
        return CRITERIA_TYPE;
    }
}
