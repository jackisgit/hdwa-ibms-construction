package com.hdwa.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hdwa.constructionJidian.Exception.CustomException;
import com.hdwa.constructionJidian.constants.Constant;
import com.hdwa.constructionJidian.core.dto.UserProjectDelDto;
import com.hdwa.constructionJidian.core.dto.UserProjectSaveDto;
import com.hdwa.constructionJidian.core.entity.SysUserOrg;
import com.hdwa.constructionJidian.core.entity.SysUserProject;
import com.hdwa.constructionJidian.core.feignHandlder.*;
import com.hdwa.constructionJidian.core.mapper.sysUserProjectMapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ContextUtil;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
@Slf4j
public class SysUserProjectServiceImpl extends SuperServiceImpl<com.hdwa.constructionJidian.core.mapper.sysUserProjectMapper, SysUserProject> implements BaseService<SysUserProject> {

    @Resource
    private sysUserProjectMapper sysUserProjectMapper;
    @Resource
    private JpaasUserClientFeignHandler jpaasUserClientFeignHandler;
    @Resource
    private OrgPosClientFeignHandler orgPosClientFeignHandler;
    @Resource
    private DeviceClientFeignHandler deviceClientFeignHandler;
    @Resource
    private OrgManageClientFeignHandler orgManageClientFeignHandler;
    @Resource
    private DwdOrgClientFeignHandler dwdOrgClientFeignHandler;
    @Resource
    private SysUserOrgServiceImpl sysUserOrgService;

    @Override
    public BaseDao<SysUserProject> getRepository() {
        return sysUserProjectMapper;
    }

    /**
     * 保存
     *
     * @param userProjectSaveDto
     * @return
     * @throws IOException
     */
    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult saveAll(UserProjectSaveDto userProjectSaveDto) throws IOException {
        String[] userIds = userProjectSaveDto.getUserIds().split(",");
        //1.根据userId查询w_system_user_org，如果存在则报错"已绑定组织"；
        int i = sysUserOrgService.count(new LambdaQueryWrapper<SysUserOrg>().in(SysUserOrg::getUserId, userIds)
                .select(SysUserOrg::getOrgId));
        if (i > 0) {
            throw new CustomException("该用户已绑定组织");
        }
        for (String userId : userIds) {
            judgeRelation(userId, userProjectSaveDto.getProjectId());
            SysUserProject sysUserProject = new SysUserProject();
            sysUserProject.setProjectId(userProjectSaveDto.getProjectId());
            sysUserProject.setUserId(userId);
            this.save(sysUserProject);
        }
        Map<String, String> param = new HashMap<>();
        param.put(Constant.USER_IDS, userProjectSaveDto.getUserIds());
        param.put(Constant.ROLE_IDS, userProjectSaveDto.getRoleIds());
        param.put(Constant.TENANT_ID, ContextUtil.getCurrentTenantId());
        JsonResult jsonResult = jpaasUserClientFeignHandler.updateUserRoleJd(param);
        if (!jsonResult.getSuccess()) {
            throw new CustomException(jsonResult.getMessage());
        }
        return jsonResult;
    }

    /**
     * 删除
     *
     * @param userProjectDelDto
     * @return
     */
    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult delAll(UserProjectDelDto userProjectDelDto) {
        for (String userId : userProjectDelDto.getUserIds().split(",")) {
            SysUserProject sysUserProject = new SysUserProject();
            sysUserProject.setProjectId(userProjectDelDto.getProjectId());
            sysUserProject.setUserId(userId);
            this.remove(new LambdaQueryWrapper<SysUserProject>().setEntity(sysUserProject));
        }
        Map<String, String> param = new HashMap<>();
        param.put(Constant.USER_IDS, userProjectDelDto.getUserIds());
        param.put(Constant.TENANT_ID, ContextUtil.getCurrentTenantId());
        JsonResult jsonResult = jpaasUserClientFeignHandler.updateUserRoleJd(param);
        if (!jsonResult.getSuccess()) {
            throw new CustomException(jsonResult.getMessage());
        }
        return jsonResult;
    }

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     */
    public JsonPageResult query(QueryData queryData) {
        String projectId = queryData.getParams().get(Constant.PROJECT_ID);
        String jsonResult = deviceClientFeignHandler.getOrgManageByUser(projectId);
        String jsonResultString = JSONObject.toJSONString(jsonResult);
        Object orgId = JSONPath.read(jsonResultString, "$.infos.group.value");
        String tenantId = ContextUtil.getCurrentTenantId();
        queryData.getParams().put(Constant.TENANT_ID, tenantId);
        queryData.getParams().put(Constant.ORG_ID, String.valueOf(orgId));
        JsonPageResult jsonPageResult = orgPosClientFeignHandler.getUserPageByJd(queryData);
        return jsonPageResult;
    }

    /**
     * 比对组织
     *
     * @param userId
     */
    private void judgeRelation(String userId, String projectId) {
        List<String> userIdList = Arrays.asList(userId);
        List<Map<String, String>> mapList = orgManageClientFeignHandler.getOrgManageByUser(userIdList);
        String orgId1 = null;
        for (Map<String, String> map : mapList) {
            if (userId.equals(map.get(Constant.USER))) {
                orgId1 = map.get(Constant.ORG);
            }
        }
        String jsonResult = deviceClientFeignHandler.getOrgManageByUser(projectId);
        String jsonResultString = JSONObject.toJSONString(jsonResult);
        Object orgId2 = JSONPath.read(jsonResultString, "$.infos.group.value");
        Boolean b = dwdOrgClientFeignHandler.judgeRelation(orgId1, String.valueOf(orgId2));
        if (!b) {
            throw new CustomException("无此人员添加权限，请联系上级管理人员添加。");
        }
    }

}
