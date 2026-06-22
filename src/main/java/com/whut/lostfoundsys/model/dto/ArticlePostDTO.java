package com.whut.lostfoundsys.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发布物品请求DTO
 */
@Data
public class ArticlePostDTO {

    @NotBlank(message = "物品类型不能为空")
    private String articleType;

    @NotBlank(message = "物品标题不能为空")
    @Size(max = 200, message = "标题最长200字符")
    private String title;

    @Size(max = 1000, message = "描述最长1000字符")
    private String description;

    private Long categoryId;

    private String pictureUrls;

    @NotBlank(message = "地点不能为空")
    @Size(max = 255, message = "地点最长255字符")
    private String locationInfo;

    private String happenedAt;

    @Size(max = 50, message = "联系人最长50字符")
    private String contactPerson;

    @Size(max = 20, message = "电话最长20字符")
    private String contactTel;

    @Size(max = 20, message = "QQ最长20字符")
    private String contactQq;

    @Size(max = 50, message = "微信最长50字符")
    private String contactWx;
}
