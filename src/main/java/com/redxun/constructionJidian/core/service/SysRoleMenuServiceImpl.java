package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.SysMenuDTO;
import com.redxun.constructionJidian.core.entity.SysRoleMenu;
import com.redxun.constructionJidian.core.mapper.SysRoleMenuMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * [角色和菜单关系表]业务服务类
 */
@Service
public class SysRoleMenuServiceImpl extends SuperServiceImpl<SysRoleMenuMapper, SysRoleMenu> implements BaseService<SysRoleMenu> {

    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public BaseDao<SysRoleMenu> getRepository() {
        return sysRoleMenuMapper;
    }

    public List<SysMenuDTO> getMenuByRoleId(String projectId, String roleId) {
        return sysRoleMenuMapper.getMenuByRoleId(projectId, roleId);
    }
}
