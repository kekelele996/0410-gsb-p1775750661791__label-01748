package com.warehouse.controller;

import com.warehouse.annotation.Log;
import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.dto.UserDTO;
import com.warehouse.entity.SysUser;
import com.warehouse.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        return Result.success(PageResult.of(userService.list(page, size, keyword)));
    }

    @PostMapping
    @Log(module = "用户管理", action = "新增")
    public Result<Void> add(@Valid @RequestBody UserDTO dto) {
        userService.add(dto);
        return Result.success();
    }

    @PutMapping
    @Log(module = "用户管理", action = "更新")
    public Result<Void> update(@Valid @RequestBody UserDTO dto) {
        userService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Log(module = "用户管理", action = "删除")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }
}
