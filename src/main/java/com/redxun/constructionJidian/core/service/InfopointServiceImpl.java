package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.mapper.InfopointMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [信息点定义表]业务服务类
 */
@Service
public class InfopointServiceImpl extends SuperServiceImpl<InfopointMapper, Infopoint> implements BaseService<Infopoint> {

    @Resource
    private InfopointMapper infopointMapper;

    @Override
    public BaseDao<Infopoint> getRepository() {
        return infopointMapper;
    }

}
