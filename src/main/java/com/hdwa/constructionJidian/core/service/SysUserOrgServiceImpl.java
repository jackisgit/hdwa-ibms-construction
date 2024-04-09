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

    public static void main(String[] args) {
        //String str = "{\"code\":200,\"data\":[{\"updateTime\":\"2023-11-22 01:40:57\",\"createDepId\":\"\",\"tenantId\":\"1580760662337761282\",\"companyId\":\"0\",\"userId\":\"853470128\",\"fullName\":\"吴甲岳\",\"userNo\":\"wujiayue5\",\"pwd\":\"$2a$10$6PI.v709ssK3piKvwtMJV.Z8KWbDi/NhuUYZIUy3Ahm/1bk.xq2Y6\",\"entryTime\":\"2020-04-01 00:00:00\",\"quitTime\":\"2020-04-01 00:00:00\",\"userType\":\"\",\"from\":\"\",\"birthday\":\"1991-10-03 00:00:00\",\"sex\":\"male\",\"mobile\":\"****\",\"email\":\"****\",\"address\":\"\",\"urgent\":\"\",\"urgentMobile\":\"\",\"qq\":\"\",\"photo\":\"\",\"status\":\"1\",\"isUpdated\":\"NO\",\"admin\":0,\"sn\":0,\"unitId\":\"1905704116\",\"unitName\":\"珠海万达商业管理集团股份有限公司-南区公司-南宁城市公司-南宁万达茂-工程部\",\"canRoleId\":\"1717730419298758657\",\"canRoleName\":\"技术用户\",\"positionName\":\"慧云助理工程师\",\"orgName\":\"珠海万达商业管理集团股份有限公司-南区公司-南宁城市公司-南宁万达茂\",\"pkId\":\"853470128\"},{\"updateTime\":\"2023-11-22 01:40:57\",\"createDepId\":\"\",\"tenantId\":\"1580760662337761282\",\"companyId\":\"0\",\"userId\":\"412679806\",\"fullName\":\"韦建树\",\"userNo\":\"weijianshu\",\"pwd\":\"$2a$10$6PI.v709ssK3piKvwtMJV.Z8KWbDi/NhuUYZIUy3Ahm/1bk.xq2Y6\",\"entryTime\":\"2020-09-28 00:00:00\",\"quitTime\":\"2020-09-28 00:00:00\",\"userType\":\"\",\"from\":\"\",\"birthday\":\"1995-05-28 00:00:00\",\"sex\":\"male\",\"mobile\":\"****\",\"email\":\"****\",\"address\":\"\",\"urgent\":\"\",\"urgentMobile\":\"\",\"qq\":\"\",\"photo\":\"\",\"status\":\"1\",\"isUpdated\":\"NO\",\"admin\":0,\"sn\":0,\"unitId\":\"1905704116\",\"unitName\":\"珠海万达商业管理集团股份有限公司-南区公司-南宁城市公司-南宁万达茂-工程部\",\"canRoleId\":\"1717730419298758657\",\"canRoleName\":\"技术用户\",\"positionName\":\"慧云助理工程师\",\"orgName\":\"珠海万达商业管理集团股份有限公司-南区公司-南宁城市公司-南宁万达茂\",\"pkId\":\"412679806\"},{\"updateTime\":\"2023-11-22 01:40:57\",\"createDepId\":\"\",\"tenantId\":\"1580760662337761282\",\"companyId\":\"0\",\"userId\":\"362193158\",\"fullName\":\"卢成龙\",\"userNo\":\"luchenglong6\",\"pwd\":\"$2a$10$6PI.v709ssK3piKvwtMJV.Z8KWbDi/NhuUYZIUy3Ahm/1bk.xq2Y6\",\"entryTime\":\"2021-06-22 00:00:00\",\"quitTime\":\"2021-06-22 00:00:00\",\"userType\":\"\",\"from\":\"\",\"birthday\":\"1998-01-08 00:00:00\",\"sex\":\"male\",\"mobile\":\"****\",\"email\":\"****\",\"address\":\"\",\"urgent\":\"\",\"urgentMobile\":\"\",\"qq\":\"\",\"photo\":\"\",\"status\":\"1\",\"isUpdated\":\"NO\",\"admin\":0,\"sn\":0,\"unitId\":\"1905704116\",\"unitName\":\"珠海万达商业管理集团股份有限公司-南区公司-南宁城市公司-南宁万达茂-工程部\",\"canRoleId\":\"1717730419298758657\",\"canRoleName\":\"技术用户\",\"positionName\":\"慧云助理工程师\",\"orgName\":\"珠海万达商业管理集团股份有限公司-南区公司-南宁城市公司-南宁万达茂\",\"pkId\":\"362193158\"}],\"detailMsg\":\"\",\"message\":\"返回数据成功!\",\"show\":true,\"success\":true}";
        //JsonPageResult jsonPageResult = JSONObject.parseObject(str, JsonPageResult.class);
        //ResultHandler.jsonResult(jsonPageResult);
        //List<Map<String, Object>> userList = (List<Map<String, Object>>) jsonPageResult.getData();
        //Iterator<Map<String, Object>> it = userList.iterator();
        //while (it.hasNext()) {
        //    it.remove();
        //    continue;
        //}
        List<Map<String, Object>> userList = new ArrayList<>();
        //Map<String, Object> map = new HashMap<>();
        //map.put("123", "aaaa");
        //userList.add(map);
        JsonPage jsonPage = CommonUtil.page(userList, 1, 10);
        if (ObjectUtils.isNotEmpty(jsonPage) && !CollectionUtils.isEmpty(jsonPage.getData())) {
            log.info("不为空");
        } else {
            log.info("为空");
        }
    }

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
