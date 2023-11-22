package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.Season;
import com.redxun.constructionJidian.core.service.SeasonServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/season")
@Api(tags = "季节设定")
@ClassDefine(title = "季节设定", alias = "SeasonController", path = "/constructionJidian/core/season", packages = "core", packageName = "项目构建-机电")
public class SeasonController extends BaseController<Season> {

    @Resource
    SeasonServiceImpl seasonService;

    @Override
    public BaseService getBaseService() {
        return seasonService;
    }

    @Override
    public String getComment() {
        return "季节设定";
    }

    @RequestMapping({"/getByProjectId"})
    public JsonResult getByProjectId(@RequestParam @NotBlank(message = "请选择项目") String projectId) throws Exception {
        final List<Season> seasons = seasonService.getByProjectId(projectId);
        return JsonResult.Success("成功").setData(seasons);
    }
}

