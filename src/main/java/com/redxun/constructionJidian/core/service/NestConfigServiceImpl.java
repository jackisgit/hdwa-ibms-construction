package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.NestConfig;
import com.redxun.constructionJidian.core.mapper.NestConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [嵌套页面管理]业务服务类
 */
@Service
public class NestConfigServiceImpl extends SuperServiceImpl<NestConfigMapper, NestConfig> implements BaseService<NestConfig> {

    @Resource
    private NestConfigMapper nestConfigMapper;

    @Override
    public BaseDao<NestConfig> getRepository() {
        return nestConfigMapper;
    }

}
