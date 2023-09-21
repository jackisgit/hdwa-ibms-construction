package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.sysUserProject;
import com.redxun.constructionJidian.core.mapper.sysUserProjectMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
public class sysUserProjectServiceImpl extends SuperServiceImpl<sysUserProjectMapper, sysUserProject> implements BaseService<sysUserProject> {

    @Resource
    private sysUserProjectMapper sysUserProjectMapper;

    @Override
    public BaseDao<sysUserProject> getRepository() {
        return sysUserProjectMapper;
    }

}
