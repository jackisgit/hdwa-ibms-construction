package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.SubsystemOverviewComponent;
import com.redxun.constructionJidian.core.service.SubsystemOverviewComponentServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/subsystemOverviewComponent")
@Api(tags = "子系统概览组件配置")
@ClassDefine(title = "子系统概览组件配置", alias = "SubsystemOverviewComponentController", path = "/constructionJidian/core/subsystemOverviewComponent", packages = "core", packageName = "项目构建-机电")
public class SubsystemOverviewComponentController extends BaseController<SubsystemOverviewComponent> {

    @Resource
    SubsystemOverviewComponentServiceImpl subsystemOverviewComponentService;


    @Override
    public BaseService getBaseService() {
        return subsystemOverviewComponentService;
    }

    @Override
    public String getComment() {
        return "子系统概览组件配置";
    }

    /**
     * 通过子系统概览id查询子系统概览组件配置
     *
     * @param soId
     * @return
     * @throws Exception
     */
    @GetMapping({"/listBySoId"})
    public JsonResult listBySoId(@RequestParam String soId) {
        final List<SubsystemOverviewComponent> list = subsystemOverviewComponentService.list(
                new LambdaQueryWrapper<SubsystemOverviewComponent>().eq(SubsystemOverviewComponent::getSubsystemOverviewId, soId)
        );
        return JsonResult.Success().setData(list);
    }

}

