package com.firstclub.tiering.criteria;

import com.firstclub.membership.entity.User;
import com.firstclub.tiering.entity.TierProgressionRule;

import java.time.Instant;

public interface TierProgressionCriteria {

    boolean isCriteriaMet(User user, TierProgressionRule rule, Instant evaluationDate);

    String getType();
}
