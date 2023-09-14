package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.SysMenu;
import com.redxun.constructionJidian.core.service.SysMenuServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysMenu")
@Api(tags = "菜单模块表")
@ClassDefine(title = "菜单模块表", alias = "SysMenuController", path = "/constructionJidian/core/sysMenu", packages = "core", packageName = "子系统名称")
public class SysMenuController extends BaseController<SysMenu> {

    @Autowired
    SysMenuServiceImpl sysMenuService;


    @Override
    public BaseService getBaseService() {
        return sysMenuService;
    }

    @Override
    public String getComment() {
        return "菜单模块表";
    }

}

