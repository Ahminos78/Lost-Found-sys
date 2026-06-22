package com.whut.lostfoundsys.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物品分类实体
 * 对应数据库表 goods_category
 */
@Data
public class GoodsCategory {
    private Long id;
    private String categoryName;
    private String description;
    private Integer sortValue;
    private LocalDateTime createTime;
}
