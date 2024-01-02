package com.redxun.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.feign.IbmsMonitorFeignClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

@Service
public class IbmsMonitorFeignHandler {

    @Resource
    private IbmsMonitorFeignClient ibmsMonitorFeignClient;

    public Map<String, Integer> queryDmpData(String projectId) {
        final JsonResult jsonResult = ibmsMonitorFeignClient.queryDmpData(projectId);
        ResultHandler.jsonResult(jsonResult);
        Map<String, Integer> map = (Map<String, Integer>) jsonResult.getData();
        return map;
    }
}
