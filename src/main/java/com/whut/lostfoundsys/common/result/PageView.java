package com.whut.lostfoundsys.common.result;

import lombok.Getter;

import java.util.List;

/**
 * 分页结果视图
 * 封装 MyBatis 分页查询返回的列表与总数信息
 */
@Getter
public class PageView<T> {

    /** 当前页数据列表 */
    private final List<T> records;

    /** 总记录数 */
    private final long total;

    /** 当前页码 */
    private final int page;

    /** 每页大小 */
    private final int size;

    /** 总页数 */
    private final int totalPages;

    private PageView(List<T> records, long total, int page, int size) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.size = size;
        this.totalPages = (size > 0) ? (int) Math.ceil((double) total / size) : 0;
    }

    /**
     * 静态工厂方法创建分页视图
     */
    public static <T> PageView<T> of(List<T> records, long total, int page, int size) {
        return new PageView<>(records, total, page, size);
    }

    public boolean isEmpty() {
        return records == null || records.isEmpty();
    }
}
