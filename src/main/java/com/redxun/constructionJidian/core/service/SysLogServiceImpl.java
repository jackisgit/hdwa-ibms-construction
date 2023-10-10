package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SysLog;
import com.redxun.constructionJidian.core.mapper.SysLogMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [系统日志]业务服务类
 */
@Service
public class SysLogServiceImpl extends SuperServiceImpl<SysLogMapper, SysLog> implements BaseService<SysLog> {

    @Resource
    private SysLogMapper sysLogMapper;

    @Override
    public BaseDao<SysLog> getRepository() {
        return sysLogMapper;
    }

}
