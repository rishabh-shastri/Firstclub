package com.firstclub.membership.repository;

import com.firstclub.membership.entity.Tier;
import com.firstclub.membership.entity.TierBenefit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TierBenefitRepository extends JpaRepository<TierBenefit, String> {



    List<TierBenefit> findAlLByTier(Tier tier);
}
