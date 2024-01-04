package com.redxun.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.OrgManageClient;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OrgManageClientFeignHandler {

    @Resource
    private OrgManageClient orgManageClient;

    public List<Map<String, String>> getOrgManageByUser(List<String> userIdList) {
        log.info("调用中台接口:{},参数:{}", "orgManageClient.getOrgManageByUser", JSONObject.toJSONString(userIdList));
        JsonResult jsonResult = orgManageClient.getOrgManageByUser(userIdList);
        log.info("调用中台接口:{},返回:{}", "orgManageClient.getOrgManageByUser", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        List<Map<String, String>> mapList = (List<Map<String, String>>) jsonResult.getData();
        return mapList;
    }
}
