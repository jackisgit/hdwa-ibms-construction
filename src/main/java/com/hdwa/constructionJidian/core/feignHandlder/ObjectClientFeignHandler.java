package com.hdwa.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.hdwa.constructionJidian.constants.Constant;
import com.redxun.api.feign.ObjectClient;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class ObjectClientFeignHandler {

    @Resource
    private ObjectClient objectClient;

    /**
     * 调用中台获取对象数量
     *
     * @param projectId
     * @param objectType
     * @param classCode
     * @param tracingPointStatus
     * @return
     */
    public Integer countObject(String projectId, String objectType, String classCode, String tracingPointStatus) {
        Map<String, String> param = new HashMap<>();
        param.put(Constant.JD_PROJECT_ID, projectId);
        param.put(Constant.OBJ_TYPE, objectType);
        param.put(Constant.CLASS_CODE, classCode);
        param.put(Constant.TRACING_POINT_STATUS, tracingPointStatus);
        param.put(Constant.BELONG_SYSTEM, Constant.JIDIAN);
        log.info("调用中台接口:{},参数:{}", "objectClient.queryObjectNum", JSONObject.toJSONString(param));
        final JsonResult jsonResult = objectClient.queryObjectNum(param);
        log.info("调用中台接口:{},返回:{}", "objectClient.queryObjectNum", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        return (Integer) jsonResult.getData();
    }


}
