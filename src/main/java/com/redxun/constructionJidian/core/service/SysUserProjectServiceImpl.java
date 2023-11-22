package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.api.feign.JpaasUserClient;
import com.redxun.api.feign.OrgPosClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.tool.StringUtils;
import com.redxun.common.utils.ContextUtil;
import com.redxun.constructionJidian.core.dto.UserPermissionDto;
import com.redxun.constructionJidian.core.entity.SysUserOrg;
import com.redxun.constructionJidian.core.entity.SysUserProject;
import com.redxun.constructionJidian.core.mapper.sysUserProjectMapper;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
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
    private SysUserOrgServiceImpl sysUserOrgService;
    @Resource
    private JpaasUserClient jpaasUserClient;
    @Resource
    private OrgPosClient orgPosClient;

    @Override
    public BaseDao<SysUserProject> getRepository() {
        return sysUserProjectMapper;
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult save(UserPermissionDto userPermissionDto) {
        String[] userIds = userPermissionDto.getUserIds().split(",");
        for (String userId : userIds) {
            if (!StringUtils.isEmpty(userPermissionDto.getProjectId())) {
                SysUserProject sysUserProject = new SysUserProject();
                sysUserProject.setProjectId(userPermissionDto.getProjectId());
                sysUserProject.setId(IdGenerator.getIdStr());
                sysUserProject.setUserId(userId);
                this.save(sysUserProject);
            }
            if (!StringUtils.isEmpty(userPermissionDto.getOrgId())) {
                SysUserOrg sysUserOrg = new SysUserOrg();
                sysUserOrg.setUserId(userId);
                sysUserOrg.setId(IdGenerator.getIdStr());
                sysUserOrg.setOrgId(userPermissionDto.getOrgId());
                sysUserOrgService.save(sysUserOrg);
            }
        }
        Map<String, String> param = new HashMap<>();
        param.put("userIds", userPermissionDto.getUserIds());
        param.put("roleIds", userPermissionDto.getRoleId());
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(param));
        JsonResult jsonResult = jpaasUserClient.updateUserRoleJd(param);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            throw new RuntimeException(jsonResult.getMessage());
        }
        return jsonResult;
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult delAll(UserPermissionDto userPermissionDto) {
        String[] userIds = userPermissionDto.getUserIds().split(",");
        for (String userId : userIds) {
            if (!StringUtils.isEmpty(userPermissionDto.getProjectId())) {
                SysUserProject sysUserProject = new SysUserProject();
                sysUserProject.setProjectId(userPermissionDto.getProjectId());
                sysUserProject.setUserId(userId);
                this.remove(new LambdaQueryWrapper<SysUserProject>().setEntity(sysUserProject));
            }
            if (!StringUtils.isEmpty(userPermissionDto.getOrgId())) {
                SysUserOrg sysUserOrg = new SysUserOrg();
                sysUserOrg.setUserId(userId);
                sysUserOrg.setOrgId(userPermissionDto.getOrgId());
                sysUserOrgService.remove(new QueryWrapper<SysUserOrg>().setEntity(sysUserOrg));
            }
        }
        Map<String, String> param = new HashMap<>();
        param.put("userId", userPermissionDto.getUserIds());
        param.put("roleIds", userPermissionDto.getRoleId());
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(param));
        JsonResult jsonResult = jpaasUserClient.updateUserRoleJd(param);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            throw new RuntimeException(jsonResult.getMessage());
        }
        return jsonResult;
    }

    public JsonPageResult getUserPage(QueryData queryData) {
        String tenantId = ContextUtil.getCurrentTenantId();
        queryData.getParams().put("tenantId", tenantId);
        log.info("调用中台接口:{},参数:{}", "orgPosClient.getUserPageByJd", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = orgPosClient.getUserPageByJd(queryData);
        return jsonPageResult;
    }

}
