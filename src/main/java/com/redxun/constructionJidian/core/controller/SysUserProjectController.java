package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.SysUserProject;
import com.redxun.constructionJidian.core.service.SysUserProjectServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.stream.Collectors;
@Validated
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/sysUserProject")
@Api(tags = "用户和角色关系表")
@ClassDefine(title = "用户和角色关系表", alias = "sysUserProjectController", path = "/constructionJidian/core/SysUserProject", packages = "core", packageName = "项目构建-机电")
public class SysUserProjectController extends BaseController<SysUserProject> {

    @Resource
    SysUserProjectServiceImpl sysUserProjectService;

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
        List<SysUserProject> list = sysUserProjectService.list(new LambdaQueryWrapper<SysUserProject>()
                .eq(SysUserProject::getUserId, userId).select(SysUserProject::getProjectId));
        List<String> projectIds = list.stream().distinct().map(SysUserProject::getProjectId).collect(Collectors.toList());
        log.info("调用中台接口参数:{}", projectIds);
        JsonResult jsonResult = spaceClient.getObjectByJdProjectIdList(projectIds);
        log.info("调用中台接口返回:{}", JSONObject.toJSONString(jsonResult));
        return jsonResult;
    }

    @RequestMapping("/save")
    public JsonResult save(@RequestParam @NotBlank(message = "userId 不能为空") String userId,
                           @RequestParam @NotBlank(message = "roleIds 不能为空") String roleIds,
                           @RequestParam @NotBlank(message = "projectId 不能为空") String projectId,
                           @RequestParam String orgId) {
        try {
            return sysUserProjectService.save(userId, roleIds, projectId, orgId);
        } catch (RuntimeException e) {
            return JsonResult.Fail(e.getMessage());
        }
    }

}

