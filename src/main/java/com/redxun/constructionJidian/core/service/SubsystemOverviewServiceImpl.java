package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.tool.IdGenerator;
import com.redxun.constructionJidian.core.entity.SubsystemOverview;
import com.redxun.constructionJidian.core.entity.SubsystemOverviewModule;
import com.redxun.constructionJidian.core.mapper.SubsystemOverviewMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * [子系统概览]业务服务类
 */
@Service
public class SubsystemOverviewServiceImpl extends SuperServiceImpl<SubsystemOverviewMapper, SubsystemOverview> implements BaseService<SubsystemOverview> {

    @Resource
    SubsystemOverviewModuleServiceImpl subsystemOverviewModuleService;
    @Resource
    private SubsystemOverviewMapper subsystemOverviewMapper;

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
    private void delSoAndSoc(String projectId) {
        final List<SubsystemOverview> list = this.list(
                new LambdaQueryWrapper<SubsystemOverview>().eq(SubsystemOverview::getProjectId, projectId).select(SubsystemOverview::getId)
        );
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<String> subsystemOverviewIds = list.stream().map(SubsystemOverview::getId).collect(Collectors.toList());
        this.removeByIds(subsystemOverviewIds);
        subsystemOverviewModuleService.remove(new LambdaQueryWrapper<SubsystemOverviewModule>().in(SubsystemOverviewModule::getSubsystemOverviewId, subsystemOverviewIds));
    }

    /**
     * 保存系统概览和系统概览组件
     *
     * @param projectId
     */
    private void saveSoAndSoc(String projectId) {
        final List<SubsystemOverview> list = this.list(
                new LambdaQueryWrapper<SubsystemOverview>().eq(SubsystemOverview::getProjectId, "0")
        );
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        for (SubsystemOverview subsystemOverview : list) {
            subsystemOverview.setProjectId(projectId);
            subsystemOverview.setId(IdGenerator.getIdStr());
        }
        this.saveBatch(list);
    }
}
