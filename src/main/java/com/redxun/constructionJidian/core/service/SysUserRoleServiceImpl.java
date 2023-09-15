package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.SysMenuDTO;
import com.redxun.constructionJidian.core.entity.SysUserRole;
import com.redxun.constructionJidian.core.mapper.SysUserRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
public class SysUserRoleServiceImpl extends SuperServiceImpl<SysUserRoleMapper, SysUserRole> implements BaseService<SysUserRole> {

    @Resource
    private SysUserRoleMapper sysUserRoleMapper;
    @Autowired
    private SysUserRoleServiceImpl sysUserRoleService;
    @Autowired
    private SysRoleMenuServiceImpl sysRoleMenuService;

    @Override
    public BaseDao<SysUserRole> getRepository() {
        return sysUserRoleMapper;
    }

    public IPage<SysUserRole> getAllIbmsUser(IPage<?> page, String projectId) {
        return sysUserRoleMapper.getAllIbmsUser(page, projectId);
    }

    public List<SysMenuDTO> queryUserMenu(String projectId, String userId) {
        SysUserRole sysUserRole = new SysUserRole();
        sysUserRole.setUserId(userId);
        sysUserRole.setProjectId(projectId);
        List<SysUserRole> sysUserRoles = sysUserRoleService.list(new LambdaQueryWrapper<SysUserRole>().setEntity(sysUserRole).select(SysUserRole::getRoleId));
        List<SysMenuDTO> sysMenus = sysRoleMenuService.getMenuByRoleId(projectId, sysUserRoles.get(0).getRoleId());
        return sysMenus;
    }

}
