package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.SysUserRole;
import com.redxun.constructionJidian.core.service.SysUserRoleServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @RequestMapping({"/query"})
    public JsonPageResult query(String projectId, Integer pageNo, Integer pageSize) throws Exception {
        Page<SysUserRole> page = new Page(pageNo, pageSize);
        final JsonPageResult jsonPageResult = JsonPageResult.getSuccess("成功");
        jsonPageResult.setPageData(sysUserRoleService.getAllIbmsUser(page, projectId));
        Page<SysUserRole> page1 = new Page(pageNo, pageSize);
        page1 = sysUserRoleService.page(page, new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getProjectId, projectId));
        return jsonPageResult;
    }

    @RequestMapping({"/queryUserMenu"})
    public JsonResult queryUserMenu(@RequestParam String projectId, @RequestParam String userId) throws Exception {
        return JsonResult.Success().setShow(false).setData(sysUserRoleService.queryUserMenu(projectId, userId));
    }

}

