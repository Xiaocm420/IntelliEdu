package com.intelliedu.mapper;

import com.intelliedu.entity.SysUser;
import org.apache.ibatis.annotations.Param;

/**
 * 系统用户访问接口，SQL 见 resources/mapper/SysUserMapper.xml。
 */
public interface SysUserMapper {

    SysUser findByUsername(@Param("username") String username);

    SysUser findById(@Param("id") Long id);
}
