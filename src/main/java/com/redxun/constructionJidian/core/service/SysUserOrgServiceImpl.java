package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ContextUtil;
import com.redxun.constructionJidian.Exception.CustomException;
import com.redxun.constructionJidian.core.dto.UserOrgAddDto;
import com.redxun.constructionJidian.core.dto.UserOrgDelDto;
import com.redxun.constructionJidian.core.entity.SysUserOrg;
import com.redxun.constructionJidian.core.feignHandlder.DwdOrgClientFeignHandler;
import com.redxun.constructionJidian.core.feignHandlder.JpaasUserClientFeignHandler;
import com.redxun.constructionJidian.core.feignHandlder.OrgManageClientFeignHandler;
import com.redxun.constructionJidian.core.mapper.sysUserOrgMapper;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
@Slf4j
public class SysUserOrgServiceImpl extends SuperServiceImpl<sysUserOrgMapper, SysUserOrg> implements BaseService<SysUserOrg> {

    @Resource
    private DwdOrgClientFeignHandler dwdOrgClientFeignHandler;
    @Resource
    private sysUserOrgMapper sysUserOrgMapper;
    @Resource
    private JpaasUserClientFeignHandler jpaasUserClientFeignHandler;
    @Resource
    private OrgManageClientFeignHandler orgManageClientFeignHandler;
    @Resource
    private SysUserOrgServiceImpl sysUserOrgService;

    @Override
    public BaseDao<SysUserOrg> getRepository() {
        return sysUserOrgMapper;
    }

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     */
    public JsonPageResult query(QueryData queryData) {
        String currentUserId = ContextUtil.getCurrentUserId();
        List<SysUserOrg> sysUserOrgs = this.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, currentUserId)
                .select(SysUserOrg::getOrgId));
        if (CollectionUtils.isEmpty(sysUserOrgs)) {
            return JsonPageResult.getFail("当前登陆人无已绑定组织");
        }
        String tenantId = ContextUtil.getCurrentTenantId();
        queryData.getParams().put("tenantId", tenantId);
        String orgIdStrings = sysUserOrgs.stream().map(SysUserOrg::getOrgId).collect(Collectors.joining(","));
        String orgId = queryData.getParams().get("orgId");
        if (StringUtils.isNotBlank(orgId)) {
            orgId = orgIdStrings + "," + orgId;
        } else {
            orgId = orgIdStrings;
        }
        queryData.getParams().put("orgIds", orgId);
        JsonPageResult jsonPageResult = jpaasUserClientFeignHandler.queryByOrgAndRolePage(queryData);
        if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
            return jsonPageResult;
        }
        List<Map<String, Object>> userList = (List<Map<String, Object>>) jsonPageResult.getResult().getData();
        List<String> orgIdList = new ArrayList<>();
        for (Map<String, Object> map : userList) {
            List<SysUserOrg> userOrgs = this.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, map.get("userId")));
            if (CollectionUtils.isEmpty(userOrgs)) {
                continue;
            }
            List<String> orgIds = userOrgs.stream().map(userOrg -> userOrg.getOrgId()).collect(Collectors.toList());
            orgIdList.addAll(orgIds);
            map.put("jdOrgId", userOrgs.get(0).getOrgId());
            map.put("jdUserOrgId", userOrgs.get(0).getId());
            map.put("path", userOrgs.get(0).getPath());
        }
        List<Map<String, Object>> dataList;
        try {
            dataList = dwdOrgClientFeignHandler.getByIdList(orgIdList);
        } catch (CustomException e) {
            return jsonPageResult;
        }
        for (Map<String, Object> map : userList) {
            for (Map<String, Object> data : dataList) {
                if (ObjectUtils.isEmpty(map.get("jdOrgId")) || ObjectUtils.isEmpty(data.get("orgId"))) {
                    continue;
                }
                if (map.get("jdOrgId").equals(data.get("orgId"))) {
                    map.put("jdOrgName", data.get("name"));
                    continue;
                }
            }
        }
        return jsonPageResult;
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult saveAll(UserOrgAddDto userOrgAddDto) {
        String[] userIds = userOrgAddDto.getUserIds().split(",");
        for (String userId : userIds) {
            judgeRelation(userId);
            SysUserOrg sysUserOrg = new SysUserOrg();
            sysUserOrg.setOrgId(userOrgAddDto.getOrgId());
            sysUserOrg.setUserId(userId);
            sysUserOrg.setPath(userOrgAddDto.getPath());
            this.save(sysUserOrg);
        }
        Map<String, String> param = new HashMap<>();
        param.put("userIds", userOrgAddDto.getUserIds());
        param.put("roleIds", userOrgAddDto.getRoleIds());
        param.put("tenantId", ContextUtil.getCurrentTenantId());
        JsonResult jsonResult = jpaasUserClientFeignHandler.updateUserRoleJd(param);
        if (!jsonResult.getSuccess()) {
            throw new CustomException(jsonResult.getMessage());
        }
        return jsonResult;
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult updateAll(List<SysUserOrg> sysUserOrgs, String roleIds) {
        String userIds = sysUserOrgs.stream().map(SysUserOrg::getUserId).collect(Collectors.joining(","));
        this.updateBatchById(sysUserOrgs);
        Map<String, String> param = new HashMap<>();
        param.put("userIds", userIds);
        if (StringUtils.isNotBlank(roleIds)) {
            param.put("roleIds", roleIds);
            param.put("tenantId", ContextUtil.getCurrentTenantId());
            JsonResult jsonResult = jpaasUserClientFeignHandler.updateUserRoleJd(param);
            if (!jsonResult.getSuccess()) {
                throw new CustomException(jsonResult.getMessage());
            }
            return jsonResult;
        } else {
            return JsonResult.Success("修改成功");
        }
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult delAll(UserOrgDelDto userOrgDelDto) {
        this.removeByIds(Arrays.asList(userOrgDelDto.getJdUserOrgIds().split(",")));
        Map<String, String> param = new HashMap<>();
        param.put("userIds", userOrgDelDto.getUserIds());
        param.put("tenantId", ContextUtil.getCurrentTenantId());
        JsonResult jsonResult = jpaasUserClientFeignHandler.updateUserRoleJd(param);
        if (!jsonResult.getSuccess()) {
            throw new CustomException(jsonResult.getMessage());
        }
        return jsonResult;
    }

    public List<Map<String, Object>> getCurrentUserOrg() {
        String currentUserId = ContextUtil.getCurrentUserId();
        List<SysUserOrg> sysUserOrgs = list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, currentUserId));
        if (CollectionUtils.isEmpty(sysUserOrgs)) {
            throw new CustomException("当前登陆人无已绑定组织");
        }
        List<String> orgIds = sysUserOrgs.stream().map(userOrg -> userOrg.getOrgId()).collect(Collectors.toList());
        List<Map<String, Object>> dataList = dwdOrgClientFeignHandler.getByIdList(orgIds);
        return dataList;
    }

    /**
     * 比对组织
     *
     * @param userId
     */
    private void judgeRelation(String userId) {
        String currentUserId = ContextUtil.getCurrentUserId();
        List<SysUserOrg> sysUserOrgs = sysUserOrgService.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, currentUserId));
        if (CollectionUtils.isEmpty(sysUserOrgs)) {
            throw new CustomException("当前登陆人未绑定组织");
        }
        String orgId1 = sysUserOrgs.get(0).getOrgId();
        List<String> userIdList = new ArrayList<>();
        userIdList.add(userId);
        userIdList.add(currentUserId);
        List<Map<String, String>> mapList = orgManageClientFeignHandler.getOrgManageByUser(userIdList);
        String orgId2 = null;
        for (Map<String, String> map : mapList) {
            if (userId.equals(map.get("user"))) {
                orgId2 = map.get("org");
            }
        }
        Boolean b = dwdOrgClientFeignHandler.judgeRelation(orgId1, orgId2);
        if (!b) {
            throw new CustomException("组织比对异常");
        }
    }
}
