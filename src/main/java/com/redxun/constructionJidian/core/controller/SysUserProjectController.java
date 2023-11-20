package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.dto.UserPermissionDto;
import com.redxun.constructionJidian.core.entity.SysUserOrg;
import com.redxun.constructionJidian.core.entity.SysUserProject;
import com.redxun.constructionJidian.core.service.SysUserOrgServiceImpl;
import com.redxun.constructionJidian.core.service.SysUserProjectServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysUserProject")
@Api(tags = "用户和角色关系表")
@ClassDefine(title = "用户和角色关系表", alias = "sysUserProjectController", path = "/constructionJidian/core/SysUserProject", packages = "core", packageName = "项目构建-机电")
public class SysUserProjectController extends BaseController<SysUserProject> {

    @Resource
    SysUserProjectServiceImpl sysUserProjectService;

    @Resource
    SysUserOrgServiceImpl sysUserOrgService;

    @Resource
    SpaceClient spaceClient;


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
        List<SysUserProject> list = sysUserProjectService.list(new LambdaQueryWrapper<SysUserProject>()
                .eq(SysUserProject::getUserId, userId).select(SysUserProject::getProjectId));
        List<String> projectIds = list.stream().map(SysUserProject::getProjectId).collect(Collectors.toList());
        return JsonResult.Success("成功").setData(projectIds);
    }

    @RequestMapping("/getProjectsByUserId")
    public JsonResult getProjectsByUserId(@RequestParam String userId) {
        List<String> projectIds = new ArrayList<>();
        List<SysUserProject> sysUserProjects = sysUserProjectService.list(new LambdaQueryWrapper<SysUserProject>()
                .eq(SysUserProject::getUserId, userId).select(SysUserProject::getProjectId));
        projectIds.addAll(sysUserProjects.stream().distinct().map(SysUserProject::getProjectId).collect(Collectors.toList()));
        List<SysUserOrg> sysUserOrgs = sysUserOrgService.list(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getUserId, userId).select(SysUserOrg::getOrgId));
        //todo 根据orgId获取获取中台项目列表
        log.info("调用中台接口参数:{}", projectIds);
        JsonResult jsonResult = spaceClient.getObjectByJdProjectIdList(projectIds);
        log.info("调用中台接口返回:{}", JSONObject.toJSONString(jsonResult));
        return jsonResult;
    }

    @PostMapping("/saveAll")
    public JsonResult saveAll(@RequestBody @Validated UserPermissionDto userPermissionDto) {
        try {
            return sysUserProjectService.save(userPermissionDto);
        } catch (RuntimeException e) {
            return JsonResult.Fail(e.getMessage());
        }
    }

    @PostMapping("/delAll")
    public JsonResult delAll(@RequestBody @Validated UserPermissionDto userPermissionDto) {
        try {
            return sysUserProjectService.delAll(userPermissionDto);
        } catch (RuntimeException e) {
            return JsonResult.Fail(e.getMessage());
        }
    }

}

