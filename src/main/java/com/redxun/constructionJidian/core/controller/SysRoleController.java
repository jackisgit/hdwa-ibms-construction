package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.constructionJidian.core.entity.SysRole;
import com.redxun.constructionJidian.core.service.SysRoleServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysRole")
@Api(tags = "角色表")
@ClassDefine(title = "角色表", alias = "SysRoleController", path = "/constructionJidian/core/sysRole", packages = "core", packageName = "子系统名称")
public class SysRoleController extends BaseController<SysRole> {

    @Autowired
    SysRoleServiceImpl sysRoleService;


    @Override
    public BaseService getBaseService() {
        return sysRoleService;
    }

    @Override
    public String getComment() {
        return "角色表";
    }

    @RequestMapping({"/getAll"})
    public JsonPageResult getAll(@RequestParam String projectId) throws Exception {
        final JsonPageResult jsonPageResult = JsonPageResult.getSuccess("成功");
        jsonPageResult.setData(sysRoleService.list(new LambdaQueryWrapper<SysRole>().eq(SysRole::getProjectId, projectId)));
        jsonPageResult.setShow(false);
        return jsonPageResult;
    }
}

