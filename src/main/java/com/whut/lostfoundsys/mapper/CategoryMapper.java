package com.whut.lostfoundsys.mapper;

import com.whut.lostfoundsys.model.entity.GoodsCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分类Mapper
 */
@Mapper
public interface CategoryMapper {

    /** 查询全部分类（按排序值升序） */
    List<GoodsCategory> selectAll();

    /** 根据ID查询 */
    GoodsCategory selectById(@Param("id") Long id);

    /** 插入分类 */
    int insert(GoodsCategory category);

    /** 更新分类 */
    int update(GoodsCategory category);

    /** 删除分类 */
    int deleteById(@Param("id") Long id);

    /** 统计分类下的物品数量（用于删除前检查） */
    int countArticlesByCategory(@Param("categoryId") Long categoryId);
}
