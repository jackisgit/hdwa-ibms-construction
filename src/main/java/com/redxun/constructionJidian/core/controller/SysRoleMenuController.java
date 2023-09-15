package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.dto.SysMenuDTO;
import com.redxun.constructionJidian.core.entity.SysRoleMenu;
import com.redxun.constructionJidian.core.service.SysRoleMenuServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysRoleMenu")
@Api(tags = "角色和菜单关系表")
@ClassDefine(title = "角色和菜单关系表", alias = "SysRoleMenuController", path = "/constructionJidian/core/sysRoleMenu", packages = "core", packageName = "子系统名称")
public class SysRoleMenuController extends BaseController<SysRoleMenu> {

    @Autowired
    SysRoleMenuServiceImpl sysRoleMenuService;


    @Override
    public BaseService getBaseService() {
        return sysRoleMenuService;
    }

    @Override
    public String getComment() {
        return "角色和菜单关系表";
    }

    @RequestMapping("/query")
    public JsonResult query(String projectId, String roleId) {
        final List<SysMenuDTO> sysRoleMenus = sysRoleMenuService.getMenuByRoleId(projectId, roleId);
        return JsonResult.Success("成功").setShow(false).setData(sysRoleMenus);
    }

}

