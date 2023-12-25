package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.*;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ContextUtil;
import com.redxun.constructionJidian.Exception.CustomException;
import com.redxun.constructionJidian.core.dto.UserProjectDelDto;
import com.redxun.constructionJidian.core.dto.UserProjectSaveDto;
import com.redxun.constructionJidian.core.entity.SysUserOrg;
import com.redxun.constructionJidian.core.entity.SysUserProject;
import com.redxun.constructionJidian.core.mapper.sysUserProjectMapper;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
@Slf4j
public class SysUserProjectServiceImpl extends SuperServiceImpl<sysUserProjectMapper, SysUserProject> implements BaseService<SysUserProject> {

    @Resource
    private sysUserProjectMapper sysUserProjectMapper;
    @Resource
    private JpaasUserClient jpaasUserClient;
    @Resource
    private OrgPosClient orgPosClient;
    @Resource
    private DeviceClient deviceClient;
    @Resource
    private OrgManageClient orgManageClient;
    @Resource
    private DwdOrgClient dwdOrgClient;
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
            judgeRelation(userId);
            SysUserProject sysUserProject = new SysUserProject();
            sysUserProject.setProjectId(userProjectSaveDto.getProjectId());
            sysUserProject.setUserId(userId);
            this.save(sysUserProject);
        }
        Map<String, String> param = new HashMap<>();
        param.put("userIds", userProjectSaveDto.getUserIds());
        param.put("roleIds", userProjectSaveDto.getRoleIds());
        param.put("tenantId", ContextUtil.getCurrentTenantId());
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(param));
        JsonResult jsonResult = jpaasUserClient.updateUserRoleJd(param);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(jsonResult));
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
        param.put("userIds", userProjectDelDto.getUserIds());
        param.put("tenantId", ContextUtil.getCurrentTenantId());
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(param));
        JsonResult jsonResult = jpaasUserClient.updateUserRoleJd(param);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(jsonResult));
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
        String projectId = queryData.getParams().get("projectId");
        log.info("调用中台接口:{},参数:{}", "deviceClient.getDwsObject", projectId);
        JsonResult jsonResult = deviceClient.getDwsObject(projectId);
        log.info("调用中台接口:{},返回:{}", "deviceClient.getDwsObject", JSONObject.toJSONString(jsonResult));
        String jsonResultString = JSONObject.toJSONString(jsonResult);
        Object orgId = JSONPath.read(jsonResultString, "$.data.infos.group.value");
        String tenantId = ContextUtil.getCurrentTenantId();
        queryData.getParams().put("tenantId", tenantId);
        queryData.getParams().put("orgId", String.valueOf(orgId));
        log.info("调用中台接口:{},参数:{}", "orgPosClient.getUserPageByJd", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = orgPosClient.getUserPageByJd(queryData);
        return jsonPageResult;
    }

    /**
     * 比对组织
     *
     * @param userId
     */
    public void judgeRelation(String userId) {
        String currentUserId = ContextUtil.getCurrentUserId();
        List<String> userIdList = new ArrayList<>();
        userIdList.add(userId);
        userIdList.add(currentUserId);
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.getOrgManageByUser", JSONObject.toJSONString(userIdList));
        JsonResult jsonResult = orgManageClient.getOrgManageByUser(userIdList);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.getOrgManageByUser", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess() || ObjectUtils.isEmpty(jsonResult.getData())) {
            throw new CustomException("系统异常");
        }
        String orgId1 = null;
        String orgId2 = null;
        List<Map<String, String>> mapList = (List<Map<String, String>>) jsonResult.getData();
        for (Map<String, String> map : mapList) {
            if (userId.equals(map.get("user"))) {
                orgId2 = map.get("org");
            }
        }
        List<SysUserOrg> sysUserOrgs = sysUserOrgService.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, currentUserId));
        if (!CollectionUtils.isEmpty(sysUserOrgs)) {
            orgId1 = sysUserOrgs.get(0).getOrgId();
        }
        log.info("调用中台接口:{},参数:{},{}", "jpaasUserClient.judgeRelation", orgId1, orgId2);
        jsonResult = dwdOrgClient.judgeRelation(orgId1, orgId2);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.judgeRelation", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess() || ObjectUtils.isEmpty(jsonResult.getData()) || !Boolean.valueOf(jsonResult.getData().toString())) {
            throw new CustomException("组织比对异常");
        }
    }
}
