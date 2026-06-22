package com.whut.lostfoundsys.model.dto;

import lombok.Data;

/**
 * 物品列表查询DTO
 */
@Data
public class ArticleQuery {

    private String type;
    private String status;
    private Long categoryId;
    private String keyword;
    private String location;
    private int page = 1;
    private int size = 12;

    public int getOffset() {
        return (page - 1) * size;
    }
}
