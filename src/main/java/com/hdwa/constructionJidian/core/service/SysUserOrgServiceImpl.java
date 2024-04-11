package com.hdwa.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hdwa.constructionJidian.Exception.CustomException;
import com.hdwa.constructionJidian.constants.Constant;
import com.hdwa.constructionJidian.core.dto.UserOrgAddDto;
import com.hdwa.constructionJidian.core.dto.UserOrgDelDto;
import com.hdwa.constructionJidian.core.entity.SysUserOrg;
import com.hdwa.constructionJidian.core.feignHandlder.DwdOrgClientFeignHandler;
import com.hdwa.constructionJidian.core.feignHandlder.JpaasUserClientFeignHandler;
import com.hdwa.constructionJidian.core.feignHandlder.OrgManageClientFeignHandler;
import com.hdwa.constructionJidian.core.mapper.sysUserOrgMapper;
import com.hdwa.constructionJidian.core.util.CommonUtil;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPage;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ContextUtil;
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
public class SysUserOrgServiceImpl extends SuperServiceImpl<com.hdwa.constructionJidian.core.mapper.sysUserOrgMapper, SysUserOrg> implements BaseService<SysUserOrg> {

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
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("成功");
        List<SysUserOrg> sysUserOrgs = this.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, ContextUtil.getCurrentUserId())
                .select(SysUserOrg::getOrgId));
        if (CollectionUtils.isEmpty(sysUserOrgs)) {
            return JsonPageResult.getFail("当前登陆人无已绑定组织");
        }
        queryData.getParams().put(Constant.TENANT_ID, ContextUtil.getCurrentTenantId());
        String orgIdStrings = sysUserOrgs.stream().map(SysUserOrg::getOrgId).collect(Collectors.joining(","));
        String orgId = queryData.getParams().get(Constant.ORG_ID);
        if (StringUtils.isNotBlank(orgId)) {
            orgId = orgIdStrings + "," + orgId;
        } else {
            orgId = orgIdStrings;
        }
        queryData.getParams().put(Constant.ORG_IDS, orgId);
        List<Map<String, Object>> userList;
        try {
            userList = jpaasUserClientFeignHandler.queryByOrgAndRoleList(queryData.getParams());
        } catch (CustomException e) {
            log.error("数据异常", e);
            return jsonPageResult;
        }
        List<String> orgIdList = new ArrayList<>();
        Iterator<Map<String, Object>> it = userList.iterator();
        while (it.hasNext()) {
            Map<String, Object> user = it.next();
            List<SysUserOrg> userOrgs = this.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, user.get("userId")));
            if (CollectionUtils.isEmpty(userOrgs)) {
                it.remove();
                continue;
            }
            List<String> orgIds = userOrgs.stream().map(userOrg -> userOrg.getOrgId()).collect(Collectors.toList());
            orgIdList.addAll(orgIds);
            user.put(Constant.JD_ORG_ID, userOrgs.get(0).getOrgId());
            user.put(Constant.JD_USER_ORG_ID, userOrgs.get(0).getId());
            user.put(Constant.PATH, userOrgs.get(0).getPath());
        }
        JsonPage jsonPage = CommonUtil.page(userList, queryData.getPageNo(), queryData.getPageSize());
        if (ObjectUtils.isNotEmpty(jsonPage) && !CollectionUtils.isEmpty(jsonPage.getData())) {
            addJdOrgName(orgIdList, jsonPage.getData());
        }
        jsonPageResult.setResult(jsonPage);
        return jsonPageResult;
    }

    /**
     * 添加机电组织名称
     *
     * @param orgIdList
     * @param userList
     */
    private void addJdOrgName(List<String> orgIdList, List userList) {
        List<Map<String, Object>> dataList;
        try {
            dataList = dwdOrgClientFeignHandler.getByIdList(orgIdList);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return;
        }
        for (Object user : userList) {
            Map<String, Object> map = (Map<String, Object>) user;
            for (Map<String, Object> data : dataList) {
                if (ObjectUtils.isEmpty(map.get(Constant.JD_ORG_ID)) || ObjectUtils.isEmpty(data.get(Constant.ORG_ID))) {
                    continue;
                }
                if (map.get(Constant.JD_ORG_ID).equals(data.get(Constant.ORG_ID))) {
                    map.put(Constant.JD_ORG_NAME, data.get(Constant.NAME));
                    continue;
                }
            }
        }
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
        param.put(Constant.USER_IDS, userOrgAddDto.getUserIds());
        param.put(Constant.ROLE_IDS, userOrgAddDto.getRoleIds());
        param.put(Constant.TENANT_ID, ContextUtil.getCurrentTenantId());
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
        param.put(Constant.USER_IDS, userIds);
        if (StringUtils.isNotBlank(roleIds)) {
            param.put(Constant.ROLE_IDS, roleIds);
            param.put(Constant.TENANT_ID, ContextUtil.getCurrentTenantId());
            JsonResult jsonResult = jpaasUserClientFeignHandler.updateUserRoleJd(param);
            if (!jsonResult.getSuccess()) {
                throw new CustomException(jsonResult.getMessage());
            }
            return jsonResult;
        } else {
            return JsonResult.Success("成功");
        }
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult delAll(UserOrgDelDto userOrgDelDto) {
        this.removeByIds(Arrays.asList(userOrgDelDto.getJdUserOrgIds().split(",")));
        Map<String, String> param = new HashMap<>();
        param.put(Constant.USER_IDS, userOrgDelDto.getUserIds());
        param.put(Constant.TENANT_ID, ContextUtil.getCurrentTenantId());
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
        List<String> userIdList = Arrays.asList(userId);
        List<Map<String, String>> mapList = orgManageClientFeignHandler.getOrgManageByUser(userIdList);
        String orgId1 = null;
        for (Map<String, String> map : mapList) {
            if (userId.equals(map.get(Constant.USER))) {
                orgId1 = map.get(Constant.ORG);
            }
        }
        String currentUserId = ContextUtil.getCurrentUserId();
        List<SysUserOrg> sysUserOrgs = sysUserOrgService.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, currentUserId));
        if (CollectionUtils.isEmpty(sysUserOrgs)) {
            throw new CustomException("当前登陆人未绑定组织:" + currentUserId);
        }
        String orgId2 = sysUserOrgs.get(0).getOrgId();
        Boolean b = dwdOrgClientFeignHandler.judgeRelation(orgId1, orgId2);
        if (!b) {
            throw new CustomException("无此人员添加权限，请联系上级管理人员添加。");
        }
    }
}
