package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.mapper.ConstructionMappingMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [项目构建-机电——项目构建字典映射]业务服务类
 */
@Service
public class ConstructionMappingServiceImpl extends SuperServiceImpl<ConstructionMappingMapper, ConstructionMapping> implements BaseService<ConstructionMapping> {

    @Resource
    private ConstructionMappingMapper constructionMappingMapper;

    @Override
    public BaseDao<ConstructionMapping> getRepository() {
        return constructionMappingMapper;
    }

}
