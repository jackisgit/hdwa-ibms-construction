package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.dto.ExpressionDto;
import com.redxun.constructionJidian.core.entity.Expression;
import com.redxun.constructionJidian.core.service.ExpressionServiceImpl;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;

/**
 * @author abao
 * @since 2024/1/4
 * 表达式控制器
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/expression")
@Api(tags = "计算表达式管理")
@ClassDefine(title = "计算表达式管理", alias = "ExpressionController", path = "/constructionJidian/core/expression", packages = "core", packageName = "项目构建-机电")
public class ExpressionController {

    @Resource
    private ExpressionServiceImpl expressionService;

    /**
     * 查询表达式列表
     *
     * @param expressionDto
     * @return
     */
    @PostMapping("/listPage")
    public JsonPageResult listExpression(@Validated @RequestBody ExpressionDto expressionDto) {
        JsonPageResult jsonPageResult = new JsonPageResult();
        jsonPageResult.setPageData(expressionService.listPage(expressionDto));
        return jsonPageResult;
    }

    /**
     * 查询信息
     *
     * @param id
     * @return
     */
    @GetMapping("/getInfo")
    public JsonResult<Expression> getInfo(@RequestParam @NotBlank(message = "id不能为空") String id) {
        return new JsonResult<>(true, expressionService.getById(id), "");
    }


    /**
     * 删除
     *
     * @param id
     * @return
     */
    @GetMapping("/delete")
    public JsonResult<Boolean> delete(@RequestParam @NotBlank(message = "id不能为空") String id) {
        return expressionService.delete(id);
    }


    /**
     * 获取输出变量名
     *
     * @param expressionDto
     * @return
     */
    @PostMapping("/getOutputVariable")
    public JsonResult<String> getOutputVariable(@Validated @RequestBody ExpressionDto expressionDto) {
        String str = expressionService.getOutputVariable(expressionDto);
        return new JsonResult<>(true, str, "");
    }

    /**
     * 保存修改
     *
     * @param expressionDto
     * @return
     */
    @PostMapping("/saveAndUpdate")
    public JsonResult<Boolean> saveAndUpdate(@Validated @RequestBody ExpressionDto expressionDto) {
        return expressionService.saveAndUpdate(expressionDto);
    }


}
