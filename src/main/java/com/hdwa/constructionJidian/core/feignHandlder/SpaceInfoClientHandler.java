package com.hdwa.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.SpaceInfoClient;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class SpaceInfoClientHandler {

    @Resource
    SpaceInfoClient spaceInfoClient;

    public void addSpaceBelongSystem(JSONObject jsonObject) {
        log.info("调用中台接口:{},参数:{}", "spaceInfoClient.addSpaceBelongSystem", JSONObject.toJSONString(jsonObject));
        JsonResult<?> jsonResult = spaceInfoClient.addSpaceBelongSystem(jsonObject);
        ResultHandler.jsonResult(jsonResult);
        log.info("调用中台接口:{},返回:{}", "spaceInfoClient.addSpaceBelongSystem", JSONObject.toJSONString(jsonResult));
    }
}
