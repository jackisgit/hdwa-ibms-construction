package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SysRole;
import com.redxun.constructionJidian.core.mapper.SysRoleMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [角色表]业务服务类
 */
@Service
public class SysRoleServiceImpl extends SuperServiceImpl<SysRoleMapper, SysRole> implements BaseService<SysRole> {

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Override
    public BaseDao<SysRole> getRepository() {
        return sysRoleMapper;
    }

}
