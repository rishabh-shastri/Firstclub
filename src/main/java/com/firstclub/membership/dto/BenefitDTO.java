package com.firstclub.membership.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class BenefitDTO {

    private String id;

    private String name;

    private String description;

    private String code;
}
