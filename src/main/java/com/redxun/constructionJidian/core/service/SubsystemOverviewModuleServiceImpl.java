package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SubsystemOverviewModule;
import com.redxun.constructionJidian.core.mapper.SubsystemOverviewModuleMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [子系统概览组件配置]业务服务类
 */
@Service
public class SubsystemOverviewModuleServiceImpl extends SuperServiceImpl<SubsystemOverviewModuleMapper, SubsystemOverviewModule> implements BaseService<SubsystemOverviewModule> {

    @Resource
    private SubsystemOverviewModuleMapper subsystemOverviewModuleMapper;

    @Override
    public BaseDao<SubsystemOverviewModule> getRepository() {
        return subsystemOverviewModuleMapper;
    }

}
