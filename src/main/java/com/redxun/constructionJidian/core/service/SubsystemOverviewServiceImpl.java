package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.tool.IdGenerator;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.entity.SubsystemOverview;
import com.redxun.constructionJidian.core.entity.SubsystemOverviewComponent;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.SubsystemOverviewMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * [子系统概览]业务服务类
 */
@Service
public class SubsystemOverviewServiceImpl extends SuperServiceImpl<SubsystemOverviewMapper, SubsystemOverview> implements BaseService<SubsystemOverview> {

    @Resource
    SubsystemOverviewComponentServiceImpl subsystemOverviewComponentService;
    @Resource
    SystemEquipmentTypeServiceImpl systemEquipmentTypeService;
    @Resource
    private SubsystemOverviewMapper subsystemOverviewMapper;
    @Resource
    private InfoPointServiceImpl infoPointService;

    @Override
    public BaseDao<SubsystemOverview> getRepository() {
        return subsystemOverviewMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public JsonResult init(String projectId) {
        //删除此项目id的记录
        delSoAndSoc(projectId);
        //保存此项目id的记录
        saveSoAndSoc(projectId);
        return JsonResult.Success("初始化成功");
    }

    /**
     * 删除系统概览和系统概览组件
     */
    @Transactional(rollbackFor = Exception.class)
    void delSoAndSoc(String projectId) {
        final List<SubsystemOverview> list = this.list(
                new LambdaQueryWrapper<SubsystemOverview>().eq(SubsystemOverview::getProjectId, projectId).select(SubsystemOverview::getId)
        );
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (SubsystemOverview subsystemOverview : list) {
            this.removeById(subsystemOverview.getId());
            subsystemOverviewComponentService.remove(
                    new LambdaQueryWrapper<SubsystemOverviewComponent>().eq(SubsystemOverviewComponent::getSubsystemOverviewId, subsystemOverview.getId()));
        }
    }

    /**
     * 保存系统概览和系统概览组件
     *
     * @param projectId
     */
    @Transactional(rollbackFor = Exception.class)
    void saveSoAndSoc(String projectId) {
        final List<SubsystemOverview> list = this.list(
                new LambdaQueryWrapper<SubsystemOverview>().eq(SubsystemOverview::getProjectId, "0")
        );
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<SubsystemOverviewComponent> subsystemOverviewComponents = new ArrayList<>();
        for (SubsystemOverview subsystemOverview : list) {
            subsystemOverview.setProjectId(projectId);
            subsystemOverview.setId(IdGenerator.getIdStr());
            if (subsystemOverview.getType() == 1) {
                final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(
                        new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getParentId, subsystemOverview.getClassCode())
                );
                if (CollectionUtils.isEmpty(systemEquipmentTypes)) {
                    continue;
                }
                for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {
                    SubsystemOverviewComponent subsystemOverviewComponent = new SubsystemOverviewComponent();
                    subsystemOverviewComponent.setId(IdGenerator.getIdStr());
                    subsystemOverviewComponent.setSubsystemOverviewId(subsystemOverview.getId());
                    subsystemOverviewComponent.setClassCode(systemEquipmentType.getClassCode());
                    subsystemOverviewComponent.setClassName(systemEquipmentType.getName());
                    subsystemOverviewComponents.add(subsystemOverviewComponent);
                }
            } else {
                InfoPointDto infoPointDto = new InfoPointDto();
                infoPointDto.setProjectId(projectId);
                infoPointDto.setHuiyunShow("1");
                infoPointDto.setClassCode(subsystemOverview.getClassCode());
                final List<InfoPoint> infoPoints = infoPointService.listByInfoPointDto(infoPointDto);
                if (CollectionUtils.isEmpty(infoPoints)) {
                    continue;
                }
                for (InfoPoint infoPoint : infoPoints) {
                    SubsystemOverviewComponent subsystemOverviewComponent = new SubsystemOverviewComponent();
                    subsystemOverviewComponent.setId(IdGenerator.getIdStr());
                    subsystemOverviewComponent.setSubsystemOverviewId(subsystemOverview.getId());
                    subsystemOverviewComponent.setClassCode(infoPoint.getClassCode());
                    subsystemOverviewComponent.setClassName(infoPoint.getName());
                    subsystemOverviewComponents.add(subsystemOverviewComponent);
                }
            }
        }
        this.saveBatch(list);
        subsystemOverviewComponentService.saveBatch(subsystemOverviewComponents);
    }
}
