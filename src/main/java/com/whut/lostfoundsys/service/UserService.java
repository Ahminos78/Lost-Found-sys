package com.whut.lostfoundsys.service;

import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.dto.LoginForm;
import com.whut.lostfoundsys.model.dto.PasswordChangeDTO;
import com.whut.lostfoundsys.model.dto.RegisterForm;
import com.whut.lostfoundsys.model.entity.SysUser;
import com.whut.lostfoundsys.model.vo.LoginResult;

/**
 * 用户业务接口
 */
public interface UserService {

    /** 用户注册 */
    void register(RegisterForm form);

    /** 用户登录，返回JWT令牌和基本信息 */
    LoginResult login(LoginForm form);

    /** 获取当前登录用户信息 */
    SysUser getProfile(Long userId);

    /** 更新个人信息 */
    void updateProfile(Long userId, SysUser user);

    /** 修改密码 */
    void changePassword(Long userId, PasswordChangeDTO dto);

    /** 管理员：分页查询用户列表 */
    PageView<SysUser> listUsers(String keyword, int page, int size);

    /** 管理员：切换用户启用/禁用状态 */
    void toggleUserStatus(Long id);
}
