package com.whut.lostfoundsys.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 认领申请提交DTO
 */
@Data
public class ClaimSubmitDTO {

    private Long articleId;

    @NotBlank(message = "认领说明不能为空")
    @Size(min = 10, max = 500, message = "认领说明长度10-500字符")
    private String claimReason;

    private String proofMaterial;
}
