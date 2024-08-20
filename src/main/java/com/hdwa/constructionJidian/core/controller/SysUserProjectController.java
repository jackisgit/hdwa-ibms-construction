package com.hdwa.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hdwa.constructionJidian.Exception.CustomException;
import com.hdwa.constructionJidian.constants.Constant;
import com.hdwa.constructionJidian.core.dto.UserProjectDelDto;
import com.hdwa.constructionJidian.core.dto.UserProjectSaveDto;
import com.hdwa.constructionJidian.core.entity.SysUserOrg;
import com.hdwa.constructionJidian.core.entity.SysUserProject;
import com.hdwa.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.hdwa.constructionJidian.core.service.SysUserOrgServiceImpl;
import com.hdwa.constructionJidian.core.service.SysUserProjectServiceImpl;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.utils.ContextUtil;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    SpaceClientFeignHandler spaceClientFeignHandlert;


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
    public JsonResult getProjectsByUserId(@RequestParam @NotBlank(message = "请选择用户") String userId, String tenantId) {
        List<Map<String, Object>> list = new ArrayList<>();
        List<SysUserProject> sysUserProjects = sysUserProjectService.list(new LambdaQueryWrapper<SysUserProject>()
                .eq(SysUserProject::getUserId, userId).select(SysUserProject::getProjectId));
        List<SysUserOrg> sysUserOrgs = sysUserOrgService.list(new LambdaQueryWrapper<SysUserOrg>()
                .eq(SysUserOrg::getUserId, userId).select(SysUserOrg::getOrgId));
        if (CollectionUtils.isEmpty(sysUserProjects) && CollectionUtils.isEmpty(sysUserOrgs)) {
            return JsonResult.Fail("请绑定用户权限");
        }
        if (!CollectionUtils.isEmpty(sysUserProjects)) {
            List<String> projectIds = sysUserProjects.stream().distinct().map(SysUserProject::getProjectId).collect(Collectors.toList());
            try {
                List<Map<String, Object>> data = spaceClientFeignHandlert.getObjectByJdProjectIdList(projectIds);
                list.addAll(data);
            } catch (CustomException e) {
                log.error("数据异常", e);
            }
        }
        if (!CollectionUtils.isEmpty(sysUserOrgs)) {
            Map<String, String> param = new HashMap<>(16);
            param.put(Constant.TENANT_ID, tenantId);
            param.put(Constant.ONLINE_SYSTEM_CODE, Constant.JD);
            sysUserOrgs.forEach(sysUserOrg -> {
                String orgId = sysUserOrg.getOrgId();
                try {
                    param.put(Constant.ORG_ID, orgId);
                    List<Map<String, Object>> data;
                    try {
                        data = spaceClientFeignHandlert.getProjectListByOrgRangeId(param);
                    } catch (Exception e) {
                        return;
                    }
                    list.addAll(data);
                } catch (CustomException e) {
                    log.error("数据异常", e);
                    return;
                }
            });
        }
        return JsonResult.Success("成功").setData(list);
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
    //@Override
    @PostMapping("/queryListNew")
    public JsonPageResult queryListNew(@RequestBody Map<String, Object> param) {
        QueryData queryData = new QueryData();
        BeanUtils.copyProperties(param, queryData);
        return sysUserProjectService.query(queryData,(String) param.get(Constant.TENANT_ID));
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

