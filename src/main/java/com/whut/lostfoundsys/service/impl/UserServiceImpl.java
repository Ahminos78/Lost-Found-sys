package com.whut.lostfoundsys.service.impl;

import com.whut.lostfoundsys.common.exception.AppException;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.mapper.UserMapper;
import com.whut.lostfoundsys.model.dto.LoginForm;
import com.whut.lostfoundsys.model.dto.PasswordChangeDTO;
import com.whut.lostfoundsys.model.dto.RegisterForm;
import com.whut.lostfoundsys.model.entity.SysUser;
import com.whut.lostfoundsys.model.vo.LoginResult;
import com.whut.lostfoundsys.security.TokenManager;
import com.whut.lostfoundsys.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenManager tokenManager;

    public UserServiceImpl(UserMapper userMapper,
                           PasswordEncoder passwordEncoder,
                           TokenManager tokenManager) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenManager = tokenManager;
    }

    @Override
    public void register(RegisterForm form) {
        // 检查用户名是否已存在
        SysUser existing = userMapper.selectByUsername(form.getUsername());
        if (existing != null) {
            throw new AppException("用户名已被注册，请换一个试试");
        }

        SysUser user = new SysUser();
        user.setUsername(form.getUsername());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setNickname(form.getNickname() != null ? form.getNickname() : form.getUsername());
        user.setMobile(form.getMobile());
        user.setStudentNo(form.getStudentNo());
        user.setAcademy(form.getAcademy());
        user.setRoleType("USER");
        user.setIsActive(1);

        userMapper.insertUser(user);
        log.info("新用户注册成功: username={}", form.getUsername());
    }

    @Override
    public LoginResult login(LoginForm form) {
        // 查询用户
        SysUser user = userMapper.selectByUsername(form.getUsername());
        if (user == null) {
            throw new AppException("用户名或密码错误");
        }

        // 检查账号状态
        if (user.getIsActive() == 0) {
            throw new AppException("账号已被禁用，请联系管理员");
        }

        // 验证密码
        if (!passwordEncoder.matches(form.getPassword(), user.getPassword())) {
            throw new AppException("用户名或密码错误");
        }

        // 生成JWT令牌
        String token = tokenManager.createToken(user.getId(), user.getUsername(), user.getRoleType());
        log.info("用户登录成功: username={}", form.getUsername());

        return new LoginResult(
                token,
                user.getUsername(),
                user.getNickname(),
                user.getRoleType()
        );
    }

    @Override
    public SysUser getProfile(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new AppException("用户不存在");
        }
        // 不暴露密码
        user.setPassword(null);
        return user;
    }

    @Override
    public void updateProfile(Long userId, SysUser user) {
        user.setId(userId);
        userMapper.updateProfile(user);
        log.info("用户信息更新: userId={}", userId);
    }

    @Override
    public void changePassword(Long userId, PasswordChangeDTO dto) {
        SysUser user = userMapper.selectById(userId);
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new AppException("原密码错误");
        }
        String encoded = passwordEncoder.encode(dto.getNewPassword());
        userMapper.updatePassword(userId, encoded);
        log.info("密码修改成功: userId={}", userId);
    }

    @Override
    public PageView<SysUser> listUsers(String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<SysUser> users = userMapper.selectUserList(keyword, offset, size);
        long total = userMapper.countUserList(keyword);
        // 不暴露密码
        users.forEach(u -> u.setPassword(null));
        return PageView.of(users, total, page, size);
    }

    @Override
    public void toggleUserStatus(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new AppException("用户不存在");
        }
        if ("ADMIN".equals(user.getRoleType())) {
            throw new AppException("不能操作管理员账号");
        }
        int newStatus = (user.getIsActive() == 1) ? 0 : 1;
        userMapper.updateStatus(id, newStatus);
        log.info("用户状态切换: userId={}, newStatus={}", id, newStatus);
    }
}
