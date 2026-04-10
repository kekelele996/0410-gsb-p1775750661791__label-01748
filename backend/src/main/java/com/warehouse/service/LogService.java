package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.OperationLog;
import com.warehouse.mapper.OperationLogMapper;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogService {

    private final OperationLogMapper logMapper;

    public IPage<OperationLog> list(Integer page, Integer size, String keyword) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(OperationLog::getModule, keyword)
                .or().like(OperationLog::getUsername, keyword);
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        return logMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
