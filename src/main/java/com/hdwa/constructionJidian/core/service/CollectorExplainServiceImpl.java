package com.hdwa.constructionJidian.core.service;

import com.hdwa.constructionJidian.core.entity.CollectorExplain;
import com.hdwa.constructionJidian.core.mapper.CollectorExplainMapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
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
