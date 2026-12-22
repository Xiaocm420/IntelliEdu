package com.intelliedu.service;

import com.intelliedu.common.BusinessException;
import com.intelliedu.common.LoginUser;
import com.intelliedu.common.PasswordUtil;
import com.intelliedu.entity.SysUser;
import com.intelliedu.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

/**
 * 登录业务：校验密码哈希并返回会话用户，不在响应中出现哈希与盐。
 */
@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;

    public AuthService(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    public LoginUser login(String username, String password) {
        String name = username == null ? "" : username.trim();
        String pwd = password == null ? "" : password;
        if (name.isEmpty() || pwd.isEmpty()) {
            throw new BusinessException("用户名和密码不能为空");
        }

        SysUser user = sysUserMapper.findByUsername(name);
        if (user == null || !PasswordUtil.matches(user.getSalt(), pwd, user.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }

        return new LoginUser(user.getId(), user.getUsername(), user.getRole(),
                user.getDisplayName(), user.getStudentId());
    }
}
