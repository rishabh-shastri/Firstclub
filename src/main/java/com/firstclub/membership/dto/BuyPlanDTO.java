package com.firstclub.membership.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
public class BuyPlanDTO {

    private String planId;

    private String userId;
}
