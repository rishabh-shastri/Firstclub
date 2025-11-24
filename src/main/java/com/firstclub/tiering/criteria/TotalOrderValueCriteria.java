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

//Implementation of total order value criteria for tier progression
@Component
@RequiredArgsConstructor
public class TotalOrderValueCriteria implements TierProgressionCriteria {

    public static final String CRITERIA_TYPE = "ORDER_VALUE";
    private final UserMetricDAO userMetricDAO;


    @Override
    public boolean isCriteriaMet(User user, TierProgressionRule rule, Instant evaluationDate) {
        BigDecimal requiredCount = new BigDecimal(rule.getCriteriaValue());

        Instant periodStart = evaluationDate.minus(rule.getTimeFrameMonths(), ChronoUnit.MONTHS);

        BigDecimal actualCount = userMetricDAO.sumMetricValue(
                user.getId(), CRITERIA_TYPE, periodStart, evaluationDate);

        return Objects.requireNonNullElse(actualCount, BigDecimal.ZERO).compareTo(requiredCount) >= 0;
    }

    @Override
    public String getType() {
        return CRITERIA_TYPE;
    }
}
