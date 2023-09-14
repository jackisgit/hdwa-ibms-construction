package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SysMenu;
import com.redxun.constructionJidian.core.mapper.SysMenuMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [菜单模块表]业务服务类
 */
@Service
public class SysMenuServiceImpl extends SuperServiceImpl<SysMenuMapper, SysMenu> implements BaseService<SysMenu> {

    @Resource
    private SysMenuMapper sysMenuMapper;

    @Override
    public BaseDao<SysMenu> getRepository() {
        return sysMenuMapper;
    }

}
