package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.BasicObject;
import com.redxun.constructionJidian.core.mapper.BasicObjectMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [对象实例表]业务服务类
 */
@Service
public class BasicObjectServiceImpl extends SuperServiceImpl<BasicObjectMapper, BasicObject> implements BaseService<BasicObject> {

    @Resource
    private BasicObjectMapper basicObjectMapper;

    @Override
    public BaseDao<BasicObject> getRepository() {
        return basicObjectMapper;
    }

}
