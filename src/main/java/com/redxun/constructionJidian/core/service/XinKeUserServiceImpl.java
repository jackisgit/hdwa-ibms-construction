package com.redxun.constructionJidian.core.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.config.annotation.NacosValue;
import com.redxun.api.feign.JpaasUserClient;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.dto.xinke.UserSendMessage;
import com.redxun.constructionJidian.core.mapper.sysUserProjectMapper;
import com.redxun.constructionJidian.core.util.UserInfoUtil;
import com.redxun.core.feign.ConfigFeignClient;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author szj
 * @createTime 2023/12/13
 * @description
 */
@Slf4j
@Service
public class XinKeUserServiceImpl {

    @Autowired
    sysUserProjectMapper sysUserProjectMapper;
    @Autowired
    RedisTemplate redisTemplate;
    @Autowired
    UserInfoUtil userInfoUtil;
    @Autowired
    JpaasUserClient userClient;
    @Autowired
    private ConfigFeignClient configFeignClient;
    @NacosValue(value = "${wzt.huiyun.appId}", autoRefreshed = true)
    private String wztHuiyunAppId;

    @NacosValue(value = "${wzt.tenantId}", autoRefreshed = true)
    private String wztTenantId;

    /**
     * 查询用户信息
     *
     * @return
     */
    public List<UserSendMessage> queryUserLogList() {
        List<UserSendMessage> res = new ArrayList<>();
        // 获取项目id
        Map<String, String> projectMap = configFeignClient.getProjectRelationMap();
        if (CollectionUtil.isNotEmpty(projectMap)) {
            for (Map.Entry<String, String> entry : projectMap.entrySet()) {
                String projectId = entry.getKey();
                String wdProjectId = entry.getValue();
                Integer batchNo = getBatchNo(projectId);
                log.info("开始查询项目ID为：{}用户数据", projectId);
                List<String> userIdList = sysUserProjectMapper.queryUserIdByProjectId(projectId);
                if (CollectionUtil.isNotEmpty(userIdList)) {
                    for (String userId : userIdList) {
                        //查询用户id和角色信息
                        final val userInfo = userInfoUtil.getUserInfoByUserId(userId);
                        if (ObjectUtils.isNotEmpty(userInfo)) {
                            UserSendMessage userSendMessage = UserSendMessage.builder().CTX(userInfo.getUserNo()).msgID(UUID.randomUUID().toString().replace("-", "")).sendTime(new Date()).buildingCode(wdProjectId)
                                    .Version("v2.0").batchNo(batchNo).msgType("USER").operationTime(userInfo.getUpdateTime()).CnName(userInfo.getFullName()).operationType("I").build();
                            JSONObject param = new JSONObject();
                            param.put("appId", wztHuiyunAppId);
                            param.put("userNo", userInfo.getUserNo());
                            param.put("tenantId", wztTenantId);
                            JsonResult roleByAppIdAndUserNo = userClient.getRoleByAppIdAndUserNo(param);
                            if (ObjectUtils.isNotEmpty(roleByAppIdAndUserNo)) {
                                List<Object> result = (List) roleByAppIdAndUserNo.getData();
                                if (!CollectionUtils.isEmpty(result)) {
                                    JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(result.get(0)));
                                    userSendMessage.setRoleCnName(jsonObject.getString("name"));
                                }
                            }
                            res.add(userSendMessage);
                        }
                    }
                }
            }
        }
        return res;
    }

    /**
     * @description 操作批次号
     */
    private Integer getBatchNo(String projectId) {
        projectId = "DMP:USER:user_uniqueNo_".concat(projectId);
        Integer count = (Integer) redisTemplate.opsForValue().get(projectId);
        if (Objects.isNull(count)) {
            count = 1;
            redisTemplate.opsForValue().set(projectId, 1, 24, TimeUnit.HOURS);
        } else {
            synchronized (projectId) {
                count = (Integer) redisTemplate.opsForValue().get(projectId);
                count++;
                redisTemplate.opsForValue().set(projectId, count);
            }
        }
        Date nowTime = new Date();
        Integer day = 1;
        String result = (String) redisTemplate.opsForValue().get("DMP:USER:user_uniqueNo_day1");
        if (StringUtils.isEmpty(result)) {
            redisTemplate.opsForValue().set("DMP:USER:user_uniqueNo_day1", DateUtil.format(nowTime, "yyyy-MM-dd"));
        } else {
            DateTime dateTime = DateUtil.parse(DateUtil.format(nowTime, "yyyy-MM-dd"), "yyyy-MM-dd");
            long between = DateUtil.between(DateUtil.parse(result, "yyyy-MM-dd"), dateTime, DateUnit.DAY);
            day = Integer.valueOf(String.valueOf(between)) + 1;
        }
        Integer batchNo = 0;
        switch (count) {
            case 1:
                batchNo = (day - 1) * 4;
                break;
            default:
                batchNo = (day - 1) * 4 + count - 1;
                break;
        }
        return batchNo;
    }
}
