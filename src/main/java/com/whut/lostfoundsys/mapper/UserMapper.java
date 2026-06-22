package com.whut.lostfoundsys.mapper;

import com.whut.lostfoundsys.model.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper —— 全部手写XML实现
 */
@Mapper
public interface UserMapper {

    /** 插入新用户，主键回填 */
    int insertUser(SysUser user);

    /** 根据用户名查询 */
    SysUser selectByUsername(@Param("username") String username);

    /** 根据ID查询 */
    SysUser selectById(@Param("id") Long id);

    /** 更新个人信息 */
    int updateProfile(SysUser user);

    /** 更新密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /** 管理员: 分页查询用户列表 */
    List<SysUser> selectUserList(@Param("keyword") String keyword,
                                  @Param("offset") int offset,
                                  @Param("size") int size);

    /** 管理员: 统计用户数量 */
    long countUserList(@Param("keyword") String keyword);

    /** 管理员: 切换用户启用/禁用状态 */
    int updateStatus(@Param("id") Long id, @Param("isActive") Integer isActive);

    /** 统计物品总数 */
    long countArticles();

    /** 统计待审核认领数 */
    long countPendingClaims();

    /** 信誉分增减 */
    int addReputation(@Param("userId") Long userId, @Param("delta") int delta);
}
