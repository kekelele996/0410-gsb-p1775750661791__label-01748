package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.dto.UserDTO;
import com.warehouse.entity.SysUser;
import com.warehouse.mapper.SysUserMapper;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;

    public IPage<SysUser> list(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(SysUser::getUsername, keyword).or().like(SysUser::getRealName, keyword);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    public void add(UserDTO dto) {
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = BeanUtil.copyProperties(dto, SysUser.class);
        user.setPassword(BCrypt.hashpw(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
        log.info("新增用户: {}", user.getUsername());
    }

    public void update(UserDTO dto) {
        SysUser exist = userMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException("用户不存在");
        }
        if (!exist.getUsername().equals(dto.getUsername())) {
            if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername())) > 0) {
                throw new BusinessException("用户名已存在");
            }
        }
        SysUser user = BeanUtil.copyProperties(dto, SysUser.class);
        if (StrUtil.isNotBlank(dto.getPassword())) {
            user.setPassword(BCrypt.hashpw(dto.getPassword()));
        } else {
            user.setPassword(null);
        }
        userMapper.updateById(user);
        log.info("更新用户: {}", user.getUsername());
    }

    public void delete(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user != null && "admin".equals(user.getUsername())) {
            throw new BusinessException("不能删除管理员账号");
        }
        userMapper.deleteById(id);
        log.info("删除用户: {}", id);
    }
}
