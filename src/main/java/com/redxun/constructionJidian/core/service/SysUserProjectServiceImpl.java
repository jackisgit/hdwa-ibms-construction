package com.redxun.constructionJidian.core.service;

import com.redxun.api.feign.JpaasUserClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.tool.StringUtils;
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

    @Override
    public BaseDao<SysUserProject> getRepository() {
        return sysUserProjectMapper;
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult save(String userId, String roleIds, String projectId, String orgId) {
        if (!StringUtils.isEmpty(projectId)) {
            SysUserProject sysUserProject = new SysUserProject();
            sysUserProject.setProjectId(projectId);
            sysUserProject.setId(IdGenerator.getIdStr());
            sysUserProject.setUserId(userId);
            this.save(sysUserProject);
        }
        if (!StringUtils.isEmpty(orgId)) {
            SysUserOrg sysUserOrg = new SysUserOrg();
            sysUserOrg.setUserId(userId);
            sysUserOrg.setId(IdGenerator.getIdStr());
            sysUserOrg.setOrgId(orgId);
            sysUserOrgService.save(sysUserOrg);
        }
        Map<String, String> param = new HashMap<>();
        param.put("userId", userId);
        param.put("roleIds", roleIds);
        JsonResult jsonResult = jpaasUserClient.updateUserRoleJd(param);
        if (!jsonResult.getSuccess()) {
            throw new RuntimeException(jsonResult.getMessage());
        }
        return jsonResult;
    }
}
