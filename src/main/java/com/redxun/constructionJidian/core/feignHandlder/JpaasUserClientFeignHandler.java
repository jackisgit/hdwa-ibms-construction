package com.redxun.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.JpaasUserClient;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

@Service
@Slf4j
public class JpaasUserClientFeignHandler {

    @Resource
    private JpaasUserClient jpaasUserClient;

    public JsonResult updateUserRoleJd(Map<String, String> param) {
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(param));
        JsonResult jsonResult = jpaasUserClient.updateUserRoleJd(param);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.updateUserRoleJd", JSONObject.toJSONString(jsonResult));
        return jsonResult;
    }

    public JsonPageResult queryByOrgAndRolePage(QueryData queryData) {
        log.info("调用中台接口:{},参数:{}", "jpaasUserClient.queryByOrgAndRolePage", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = jpaasUserClient.queryByOrgAndRolePage(queryData);
        log.info("调用中台接口:{},返回:{}", "jpaasUserClient.queryByOrgAndRolePage", JSONObject.toJSONString(jsonPageResult));
        ResultHandler.jsonPageResult(jsonPageResult);
        return jsonPageResult;
    }

}
