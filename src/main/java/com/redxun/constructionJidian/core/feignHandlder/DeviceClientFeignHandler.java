package com.redxun.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.DeviceClient;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class DeviceClientFeignHandler {

    @Resource
    private DeviceClient deviceClient;

    public String getOrgManageByUser(String projectId) {
        log.info("调用中台接口:{},参数:{}", "deviceClient.getDwsObject", projectId);
        JsonResult jsonResult = deviceClient.getDwsObject(projectId);
        log.info("调用中台接口:{},返回:{}", "deviceClient.getDwsObject", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        return JSONObject.toJSONString(jsonResult.getData());
    }
}
