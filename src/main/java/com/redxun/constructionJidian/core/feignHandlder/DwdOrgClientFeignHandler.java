package com.redxun.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.DwdOrgClient;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class DwdOrgClientFeignHandler {

    @Resource
    private DwdOrgClient dwdOrgClient;

    public Boolean judgeRelation(String orgId1, String orgId2) {
        log.info("调用中台接口:{},参数:{},{}", "dwdOrgClient.judgeRelation", orgId1, orgId2);
        JsonResult jsonResult = dwdOrgClient.judgeRelation(orgId1, orgId2);
        log.info("调用中台接口:{},返回:{}", "dwdOrgClient.judgeRelation", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        return Boolean.valueOf(jsonResult.getData().toString());
    }

    public List<Map<String, Object>> getByIdList(List<String> orgIdList) {
        log.info("调用中台接口:{},参数:{}", "dwdOrgClient.getByIdList", JSONObject.toJSONString(orgIdList));
        JsonResult jsonResult = dwdOrgClient.getByIdList(orgIdList);
        log.info("调用中台接口:{},返回:{}", "dwdOrgClient.getByIdList", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonResult.getData();
        return dataList;
    }
}
