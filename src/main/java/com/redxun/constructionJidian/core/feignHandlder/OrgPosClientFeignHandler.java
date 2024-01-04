package com.redxun.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.OrgPosClient;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.QueryData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class OrgPosClientFeignHandler {

    @Resource
    private OrgPosClient orgPosClient;

    public JsonPageResult getUserPageByJd(QueryData queryData) {
        log.info("调用中台接口:{},参数:{}", "orgPosClient.getUserPageByJd", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = orgPosClient.getUserPageByJd(queryData);
        return jsonPageResult;
    }
}
