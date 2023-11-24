package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.JpaasUserClient;
import com.redxun.api.feign.OrgPosClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ContextUtil;
import com.redxun.constructionJidian.Exception.CustomException;
import com.redxun.constructionJidian.core.dto.UserOrgDto;
import com.redxun.constructionJidian.core.entity.SysUserOrg;
import com.redxun.constructionJidian.core.mapper.sysUserOrgMapper;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [用户和角色关系表]业务服务类
 */
@Service
@Slf4j
public class SysUserOrgServiceImpl extends SuperServiceImpl<sysUserOrgMapper, SysUserOrg> implements BaseService<SysUserOrg> {

    @Resource
    private sysUserOrgMapper sysUserOrgMapper;
    @Resource
    private OrgPosClient orgPosClient;
    @Resource
    private JpaasUserClient jpaasUserClient;
    @Resource
    private SysUserProjectServiceImpl userProjectService;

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
        queryData.getParams().put("orgId", sysUserOrgs.get(0).getOrgId());
        log.info("调用中台接口:{},参数:{}", "orgPosClient.getUserPageByJd", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = orgPosClient.getUserPageByJd(queryData);
        if (!jsonPageResult.getSuccess()) {
            log.info("调用中台接口失败");
            return jsonPageResult;
        }
        if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
            log.error("调用中台接口结果为空");
            return jsonPageResult;
        }
        List<Map<String, Object>> list = (List<Map<String, Object>>) jsonPageResult.getResult().getData();
        if (CollectionUtils.isEmpty(list)) {
            return jsonPageResult;
        }
        for (Map<String, Object> map : list) {
            List<SysUserOrg> userOrgs = this.list(new LambdaQueryWrapper<SysUserOrg>().eq(SysUserOrg::getUserId, map.get("userId")));
            if(CollectionUtils.isEmpty(userOrgs)){
                continue;
            }
            map.put("jdOrgId", userOrgs.get(0).getOrgId());
            map.put("jdId", userOrgs.get(0).getId());
            //todo 调用中台获取组织名称
            map.put("jdOrgName", "jdOrgName");
        }
        return jsonPageResult;
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult saveAll(UserOrgDto userOrgDto) {
        String[] userIds = userOrgDto.getUserIds().split(",");
        for (String userId : userIds) {
            userProjectService.judgeRelation(userId);
            SysUserOrg sysUserOrg = new SysUserOrg();
            sysUserOrg.setOrgId(userOrgDto.getOrgId());
            sysUserOrg.setUserId(userId);
            this.save(sysUserOrg);
        }
        Map<String, String> param = new HashMap<>();
        param.put("userIds", userOrgDto.getUserIds());
        param.put("roleIds", userOrgDto.getRoleIds());
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(param));
        JsonResult jsonResult = jpaasUserClient.updateUserRoleJd(param);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            throw new CustomException(jsonResult.getMessage());
        }
        return jsonResult;
    }

    @GlobalTransactional(rollbackFor = Exception.class)
    public JsonResult delAll(UserOrgDto userOrgDto) {
        String[] userIds = userOrgDto.getUserIds().split(",");
        for (String userId : userIds) {
            SysUserOrg sysUserOrg = new SysUserOrg();
            sysUserOrg.setOrgId(userOrgDto.getOrgId());
            sysUserOrg.setUserId(userId);
            this.remove(new LambdaQueryWrapper<SysUserOrg>().setEntity(sysUserOrg));
        }
        Map<String, String> param = new HashMap<>();
        param.put("userIds", userOrgDto.getUserIds());
        param.put("roleIds", userOrgDto.getRoleIds());
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.unUserRole", JSONObject.toJSONString(param));
        JsonResult jsonResult = jpaasUserClient.unUserRole(param);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.unUserRole", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            throw new CustomException(jsonResult.getMessage());
        }
        return jsonResult;
    }

}
