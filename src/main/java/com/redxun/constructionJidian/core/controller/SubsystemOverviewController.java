package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.SubsystemOverview;
import com.redxun.constructionJidian.core.service.SubsystemOverviewServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;

/**
 * @author 孙率众
 */
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/subsystemOverview")
@Api(tags = "子系统概览")
@ClassDefine(title = "子系统概览", alias = "SubsystemOverviewController", path = "/constructionJidian/core/subsystemOverview", packages = "core", packageName = "项目构建-机电")
public class SubsystemOverviewController extends BaseController<SubsystemOverview> {

    @Resource
    SubsystemOverviewServiceImpl subsystemOverviewService;


    @Override
    public BaseService getBaseService() {
        return subsystemOverviewService;
    }

    @Override
    public String getComment() {
        return "子系统概览";
    }

    /**
     * 初始化
     *
     * @param projectId
     * @return
     * @throws Exception
     * @desctiption 根据数据库中projectId为0的数据列表初始化含有真正projectId的数据
     */
    @GetMapping({"/init"})
    public JsonResult init(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        return subsystemOverviewService.init(projectId);
    }

}

