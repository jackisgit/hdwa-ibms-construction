package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SysUserRole;
import com.redxun.constructionJidian.core.mapper.SysUserRoleMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
public class SysUserRoleServiceImpl extends SuperServiceImpl<SysUserRoleMapper, SysUserRole> implements BaseService<SysUserRole> {

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;

    @Override
    public BaseDao<SysUserRole> getRepository() {
        return sysUserRoleMapper;
    }

}
