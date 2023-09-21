package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.sysUserOrg;
import com.redxun.constructionJidian.core.entity.sysUserProject;
import com.redxun.constructionJidian.core.service.sysUserProjectServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysUserProject")
@Api(tags = "用户和角色关系表")
@ClassDefine(title = "用户和角色关系表", alias = "sysUserProjectController", path = "/constructionJidian/core/sysUserProject", packages = "core", packageName = "子系统名称")
public class sysUserProjectController extends BaseController<sysUserProject> {

    @Autowired
    sysUserProjectServiceImpl sysUserProjectService;


    @Override
    public BaseService getBaseService() {
        return sysUserProjectService;
    }

    @Override
    public String getComment() {
        return "用户和角色关系表";
    }

    @RequestMapping("/getProjectIdsByUserId")
    public JsonResult getProjectIdsByUserId(@RequestParam String userId) {
        List<sysUserProject> list = sysUserProjectService.list(new LambdaQueryWrapper<sysUserProject>()
                .eq(sysUserProject::getUserId, userId).select(sysUserProject::getProjectId));
        List<String> projectIds = list.stream().map(sysUserProject::getProjectId).collect(Collectors.toList());
        return JsonResult.Success("查询成功").setData(projectIds);
    }
}

