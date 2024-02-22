package com.hdwa.constructionJidian.core.service;

import com.hdwa.constructionJidian.core.entity.Collector;
import com.hdwa.constructionJidian.core.mapper.CollectorMapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [采集器管理]业务服务类
 */
@Service
public class CollectorServiceImpl extends SuperServiceImpl<CollectorMapper, Collector> implements BaseService<Collector> {

    @Resource
    private CollectorMapper collectorMapper;

    @Override
    public BaseDao<Collector> getRepository() {
        return collectorMapper;
    }

}
