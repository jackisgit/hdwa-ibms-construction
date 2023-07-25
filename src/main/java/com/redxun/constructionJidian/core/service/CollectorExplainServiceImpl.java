package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.CollectorExplain;
import com.redxun.constructionJidian.core.mapper.CollectorExplainMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [采集器说明]业务服务类
 */
@Service
public class CollectorExplainServiceImpl extends SuperServiceImpl<CollectorExplainMapper, CollectorExplain> implements BaseService<CollectorExplain> {

    @Resource
    private CollectorExplainMapper collectorExplainMapper;

    @Override
    public BaseDao<CollectorExplain> getRepository() {
        return collectorExplainMapper;
    }

}
