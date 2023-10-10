package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.entity.SubsystemOverview;
import com.redxun.constructionJidian.core.entity.SubsystemOverviewModule;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.service.InfoPointServiceImpl;
import com.redxun.constructionJidian.core.service.SubsystemOverviewModuleServiceImpl;
import com.redxun.constructionJidian.core.service.SubsystemOverviewServiceImpl;
import com.redxun.constructionJidian.core.service.SystemEquipmentTypeServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/subsystemOverviewModule")
@Api(tags = "子系统概览组件配置")
@ClassDefine(title = "子系统概览组件配置", alias = "SubsystemOverviewModuleController", path = "/constructionJidian/core/subsystemOverviewModule", packages = "core", packageName = "子系统名称")
public class SubsystemOverviewModuleController extends BaseController<SubsystemOverviewModule> {

    @Resource
    SubsystemOverviewModuleServiceImpl subsystemOverviewModuleService;
    @Resource
    SubsystemOverviewServiceImpl subsystemOverviewService;
    @Resource
    SystemEquipmentTypeServiceImpl systemEquipmentTypeService;
    @Resource
    InfoPointServiceImpl infoPointService;


    @Override
    public BaseService getBaseService() {
        return subsystemOverviewModuleService;
    }

    @Override
    public String getComment() {
        return "子系统概览组件配置";
    }

    @GetMapping({"/listBySoId"})
    public JsonResult listBySoId(@RequestParam String soId) {
        final SubsystemOverview subsystemOverview = subsystemOverviewService.getById(soId);
        if (ObjectUtils.isEmpty(subsystemOverview)) {
            return JsonResult.Fail("不存在此子系统概览");
        }
        final String classCode = subsystemOverview.getClassCode();
        final Integer type = subsystemOverview.getType();

        if (type == 1) {
            final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getParentId, classCode).eq(SystemEquipmentType::getType, "equipment"));
            for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {

            }
        } else {
            final List<InfoPoint> list1 = infoPointService.list(new LambdaQueryWrapper<InfoPoint>().eq(InfoPoint::getClassCode, classCode));

        }


        final List<SubsystemOverviewModule> list = subsystemOverviewModuleService.list(
                new LambdaQueryWrapper<SubsystemOverviewModule>().eq(SubsystemOverviewModule::getSubsystemOverviewId, soId)
        );
        return JsonResult.Success().setData(list);
    }

}

