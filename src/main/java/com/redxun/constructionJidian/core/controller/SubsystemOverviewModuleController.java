package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.constants.Constant;
import com.redxun.constructionJidian.core.dto.SomClassDto;
import com.redxun.constructionJidian.core.dto.SubsystemOverviewModuleDto;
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
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Validated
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

    /**
     * 根据主表id获取已绑定和待绑定的数据
     *
     * @param soId
     * @return
     */
    @GetMapping({"/listBySoId"})
    public JsonResult listBySoId(@RequestParam @NotBlank(message = "请选择子系统概览") String soId) {
        final SubsystemOverview subsystemOverview = subsystemOverviewService.getById(soId);
        if (ObjectUtils.isEmpty(subsystemOverview)) {
            return JsonResult.Fail("不存在此子系统概览");
        }
        final String classCode = subsystemOverview.getClassCode();
        final Integer type = subsystemOverview.getType();
        List<SubsystemOverviewModuleDto> subsystemOverviewModuleDtos = new ArrayList<>();
        if (type == 1) {
            final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getParentId, classCode).eq(SystemEquipmentType::getType, Constant.EQUIPMENT));
            if (!CollectionUtils.isEmpty(systemEquipmentTypes)) {
                for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {
                    buildSubsystemOverviewModuleDtos(soId, subsystemOverviewModuleDtos, systemEquipmentType.getId(),
                            systemEquipmentType.getClassCode(), systemEquipmentType.getName());
                }
            }
        } else {
            final List<InfoPoint> infoPoints = infoPointService.list(new LambdaQueryWrapper<InfoPoint>().eq(InfoPoint::getClassCode, classCode));
            if (!CollectionUtils.isEmpty(infoPoints)) {
                for (InfoPoint infoPoint : infoPoints) {
                    buildSubsystemOverviewModuleDtos(soId, subsystemOverviewModuleDtos, infoPoint.getId(), infoPoint.getCode(), infoPoint.getName());
                }
            }
        }
        return JsonResult.Success().setData(subsystemOverviewModuleDtos);
    }

    /**
     * 根据项目查询信息的编码和名称
     *
     * @param projectId
     * @return
     */
    @GetMapping({"/listByProjectId"})
    public JsonResult listByProjectId(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        List<SomClassDto> list = new ArrayList<>();
        systemEquipmentType(projectId, list);
        infoPoint(projectId, list);
        return JsonResult.Success().setData(list);
    }

    /**
     * 查询设备类型
     *
     * @param projectId
     * @param list
     */
    private void systemEquipmentType(String projectId, List<SomClassDto> list) {
        List<String> fkIds = getFkIds(projectId, true);
        if (CollectionUtils.isEmpty(fkIds)) {
            return;
        }
        final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                .in(SystemEquipmentType::getId, fkIds).eq(SystemEquipmentType::getType, Constant.EQUIPMENT));
        if (CollectionUtils.isEmpty(systemEquipmentTypes)) {
            return;
        }
        List<SomClassDto> somClassDtos = systemEquipmentTypes.stream().map(systemEquipmentType -> {
            SomClassDto somClassDto = new SomClassDto();
            somClassDto.setCode(systemEquipmentType.getClassCode());
            somClassDto.setName(systemEquipmentType.getName());
            return somClassDto;
        }).collect(Collectors.toList());
        list.addAll(somClassDtos);
    }

    /**
     * 查询点位
     *
     * @param projectId
     * @param list
     */
    private void infoPoint(String projectId, List<SomClassDto> list) {
        List<String> fkIds = getFkIds(projectId, false);
        if (CollectionUtils.isEmpty(fkIds)) {
            return;
        }
        final List<InfoPoint> infoPoints = infoPointService.list(new LambdaQueryWrapper<InfoPoint>().in(InfoPoint::getId, fkIds));
        if (CollectionUtils.isEmpty(infoPoints)) {
            return;
        }
        List<SomClassDto> somClassDtos = infoPoints.stream().map(infoPoint -> {
            SomClassDto somClassDto = new SomClassDto();
            somClassDto.setCode(infoPoint.getCode());
            somClassDto.setName(infoPoint.getName());
            return somClassDto;
        }).collect(Collectors.toList());
        list.addAll(somClassDtos);
    }


    /**
     * 获取fkIds
     *
     * @param projectId
     * @param flag
     * @return
     */
    private List<String> getFkIds(String projectId, boolean flag) {
        final List<SubsystemOverview> subsystemOverviews = subsystemOverviewService.list(new LambdaQueryWrapper<SubsystemOverview>()
                .eq(SubsystemOverview::getProjectId, projectId).ne(!flag, SubsystemOverview::getType, "1")
                .eq(flag, SubsystemOverview::getType, "1"));
        if (CollectionUtils.isEmpty(subsystemOverviews)) {
            return null;
        }
        List<String> soIds = subsystemOverviews.stream().map(SubsystemOverview::getId).collect(Collectors.toList());
        List<SubsystemOverviewModule> subsystemOverviewModules = subsystemOverviewModuleService.list(new LambdaQueryWrapper<SubsystemOverviewModule>()
                .in(SubsystemOverviewModule::getSubsystemOverviewId, soIds).select(SubsystemOverviewModule::getFkId));
        if (CollectionUtils.isEmpty(subsystemOverviews)) {
            return null;
        }
        List<String> fkIds = subsystemOverviewModules.stream().map(SubsystemOverviewModule::getFkId).collect(Collectors.toList());
        return fkIds;
    }

    /**
     * 组装subsystemOverviewModuleDtos
     *
     * @param soId
     * @param subsystemOverviewModuleDtos
     * @param id
     * @param classCode
     * @param name
     */
    private void buildSubsystemOverviewModuleDtos(String soId, List<SubsystemOverviewModuleDto> subsystemOverviewModuleDtos, String id, String classCode, String name) {
        SubsystemOverviewModuleDto subsystemOverviewModuleDto = new SubsystemOverviewModuleDto();
        subsystemOverviewModuleDto.setSubsystemOverviewId(soId);
        subsystemOverviewModuleDto.setFkId(id);
        subsystemOverviewModuleDto.setClassCode(classCode);
        subsystemOverviewModuleDto.setClassName(name);
        buildSubsystemOverviewModuleDto(soId, id, subsystemOverviewModuleDto);
        subsystemOverviewModuleDtos.add(subsystemOverviewModuleDto);
    }

    /**
     * 组装SubsystemOverviewModuleDto
     *
     * @param soId
     * @param fkId
     * @param subsystemOverviewModuleDto
     */
    private void buildSubsystemOverviewModuleDto(String soId, String fkId, SubsystemOverviewModuleDto subsystemOverviewModuleDto) {
        final List<SubsystemOverviewModule> subsystemOverviewModules = subsystemOverviewModuleService.list(new LambdaQueryWrapper<SubsystemOverviewModule>()
                .eq(SubsystemOverviewModule::getSubsystemOverviewId, soId).eq(SubsystemOverviewModule::getFkId, fkId));
        if (!CollectionUtils.isEmpty(subsystemOverviewModules)) {
            final SubsystemOverviewModule subsystemOverviewModule = subsystemOverviewModules.get(0);
            subsystemOverviewModuleDto.setId(subsystemOverviewModule.getId());
            subsystemOverviewModuleDto.setName(subsystemOverviewModule.getName());
            subsystemOverviewModuleDto.setShow(subsystemOverviewModule.getShow());
        }
    }
}

