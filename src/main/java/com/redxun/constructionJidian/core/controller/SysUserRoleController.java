package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.constructionJidian.core.entity.SysUserRole;
import com.redxun.constructionJidian.core.service.SysUserRoleServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysUserRole")
@Api(tags = "用户和角色关系表")
@ClassDefine(title = "用户和角色关系表", alias = "SysUserRoleController", path = "/constructionJidian/core/sysUserRole", packages = "core", packageName = "子系统名称")
public class SysUserRoleController extends BaseController<SysUserRole> {

    @Autowired
    SysUserRoleServiceImpl sysUserRoleService;


    @Override
    public BaseService getBaseService() {
        return sysUserRoleService;
    }

    @Override
    public String getComment() {
        return "用户和角色关系表";
    }

}

