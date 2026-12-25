package com.example.secondhand.controller;

import com.example.secondhand.common.Result;
import com.example.secondhand.dto.response.TypeResponse;
import com.example.secondhand.service.TypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 普通用户商品分类接口
 */
@RestController
@RequestMapping("/type")
public class TypeController {

    @Autowired
    private TypeService typeService;

    /**
     * 查询前台可以显示的商品分类
     *
     * @return 商品分类列表
     */
    @GetMapping("/list")
    public Result<List<TypeResponse>> list() {
        return Result.success(typeService.listForUser());
    }
}
