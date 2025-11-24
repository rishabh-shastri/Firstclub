package com.firstclub.tiering.dao;

import com.firstclub.membership.entity.Order;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.repository.OrderRepository;
import com.firstclub.membership.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static com.firstclub.membership.constants.Constants.ORDER_COUNT;
import static com.firstclub.membership.constants.Constants.TOTAL_VALUE;

@Component
@RequiredArgsConstructor
public class UserMetricDAO {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;


    public BigDecimal sumMetricValue(String userId, String criteriaType, Instant periodStart, Instant now) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            List<Order> orders = orderRepository.findByUserIdAndCreatedAtBetween(userId,periodStart,now);
            if (criteriaType.equals(ORDER_COUNT.name())) {
                return BigDecimal.valueOf(orders.size());
            } else if (criteriaType.equals(TOTAL_VALUE.name())) {
                return BigDecimal.valueOf(orders.stream().mapToDouble(Order::getAmount).sum());
            }
        } return BigDecimal.ZERO;
    }
}
