package com.firstclub.membership.dto;

import lombok.Data;
import lombok.experimental.Accessors;
import java.util.List;

@Accessors(chain = true)
@Data
public class PlanDetailDTO {

    private String planId;
    private String description;
    private String name;
    private Integer duration;
    private String tierName;
    private List<BenefitDTO> benefits;

    private double price;
}
