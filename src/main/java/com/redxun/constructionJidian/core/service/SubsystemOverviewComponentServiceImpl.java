package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SubsystemOverviewComponent;
import com.redxun.constructionJidian.core.mapper.SubsystemOverviewComponentMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [子系统概览组件配置]业务服务类
 */
@Service
public class SubsystemOverviewComponentServiceImpl extends SuperServiceImpl<SubsystemOverviewComponentMapper, SubsystemOverviewComponent> implements BaseService<SubsystemOverviewComponent> {

    @Resource
    private SubsystemOverviewComponentMapper subsystemOverviewComponentMapper;

    @Override
    public BaseDao<SubsystemOverviewComponent> getRepository() {
        return subsystemOverviewComponentMapper;
    }

}
