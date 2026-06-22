package com.whut.lostfoundsys.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 认领审核DTO
 */
@Data
public class ReviewDecision {

    private Long claimId;

    @NotBlank(message = "审核决定不能为空")
    private String decision;  // APPROVED 或 REJECTED

    @Size(max = 500, message = "审核备注最长500字符")
    private String comment;
}
