package com.firstclub.membership.dto;

import lombok.Data;

@Data
public class UpdateMembershipDTO {
    private String userId;
    private String newTierId;
}
