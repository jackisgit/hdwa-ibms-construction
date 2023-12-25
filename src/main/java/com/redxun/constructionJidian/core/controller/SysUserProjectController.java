package com.redxun.constructionJidian.core.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.constructionJidian.core.dto.UserProjectDelDto;
import com.redxun.constructionJidian.core.dto.UserProjectSaveDto;
import com.redxun.constructionJidian.core.entity.SysUserOrg;
import com.redxun.constructionJidian.core.entity.SysUserProject;
import com.redxun.constructionJidian.core.service.SysUserOrgServiceImpl;
import com.redxun.constructionJidian.core.service.SysUserProjectServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.util.ArrayList;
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

    /**
     * 根据用户id查询项目ids
     *
     * @param userId
     * @return
     */
    @RequestMapping("/getProjectIdsByUserId")
    public JsonResult getProjectIdsByUserId(@RequestParam @NotBlank(message = "请选择用户") String userId) {
        List<SysUserProject> list = sysUserProjectService.list(new LambdaQueryWrapper<SysUserProject>()
                .eq(SysUserProject::getUserId, userId).select(SysUserProject::getProjectId));
        List<String> projectIds = list.stream().map(SysUserProject::getProjectId).collect(Collectors.toList());
        return JsonResult.Success("成功").setData(projectIds);
    }

    /**
     * 根据用户id查询项目数组
     *
     * @param userId
     * @return
     */
    @RequestMapping("/getProjectsByUserId")
    public JsonResult getProjectsByUserId(@RequestParam @NotBlank(message = "请选择用户") String userId) {
        List<String> projectIds = new ArrayList<>();
        List<SysUserProject> sysUserProjects = sysUserProjectService.list(new LambdaQueryWrapper<SysUserProject>()
                .eq(SysUserProject::getUserId, userId).select(SysUserProject::getProjectId));
        if (CollectionUtils.isEmpty(sysUserProjects)) {
            return JsonResult.Fail("请绑定所属项目");
        }
        projectIds.addAll(sysUserProjects.stream().distinct().map(SysUserProject::getProjectId).collect(Collectors.toList()));
        List<SysUserOrg> sysUserOrgs = sysUserOrgService.list(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getUserId, userId).select(SysUserOrg::getOrgId));
        if (!CollectionUtils.isEmpty(sysUserOrgs)) {
            List<String> orgIds = sysUserOrgs.stream().map(SysUserOrg::getOrgId).collect(Collectors.toList());
            //todo 根据orgId获取获取中台项目列表,然后把项目id传给下面接口
            log.info("调用中台接口:{},参数:{}", "spaceClient.getProjectIdByOrgIdList", JSONObject.toJSONString(orgIds));
            JsonResult getProjectIdByOrgIdJsonResult = spaceClient.getProjectIdByOrgIdList(sysUserOrgs.get(0).getOrgId());
            log.info("调用中台接口:{},返回:{}", "spaceClient.getProjectIdByOrgIdList", JSONObject.toJSONString(getProjectIdByOrgIdJsonResult));
            if (!getProjectIdByOrgIdJsonResult.getSuccess()) {
                log.error("调用中台接口失败");
                return getProjectIdByOrgIdJsonResult;
            }
            if (ObjectUtils.isEmpty(getProjectIdByOrgIdJsonResult.getData())) {
                log.error("调用中台接口结果为空");
                return getProjectIdByOrgIdJsonResult;
            }
//        List<Map<String, Object>> dataList = (List<Map<String, Object>>) getProjectIdByOrgIdJsonResult.getData();
//        for (Map<String, Object> data : dataList) {
//            projectIds.add();
//        }
        }
        log.info("调用中台接口:{},参数:{}", "spaceClient.getObjectByJdProjectIdList", projectIds);
        JsonResult jsonResult = spaceClient.getObjectByJdProjectIdList(projectIds);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getObjectByJdProjectIdList", JSONObject.toJSONString(jsonResult));
        return jsonResult;
    }

    /**
     * 保存用户项目关系和用户角色关系
     *
     * @param userProjectSaveDto
     * @return
     */
    @PostMapping("/saveAll")
    public JsonResult saveAll(@RequestBody @Validated UserProjectSaveDto userProjectSaveDto) throws IOException {
        return sysUserProjectService.saveAll(userProjectSaveDto);
    }

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     */
    @Override
    @PostMapping("/query")
    public JsonPageResult query(@RequestBody QueryData queryData) {
        return sysUserProjectService.query(queryData);
    }

    /**
     * 删除
     *
     * @param userProjectDelDto
     * @return
     */
    @PostMapping("/delAll")
    public JsonResult delAll(@RequestBody @Validated UserProjectDelDto userProjectDelDto) {
        return sysUserProjectService.delAll(userProjectDelDto);
    }
}

