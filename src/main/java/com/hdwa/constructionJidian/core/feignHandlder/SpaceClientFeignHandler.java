package com.hdwa.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class SpaceClientFeignHandler {

    @Resource
    private SpaceClient spaceClient;

    public List<Map<String, Object>> getByIds(String ids) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getByIds", ids);
        final JsonResult jsonResult = spaceClient.getByIds(ids);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getByIds", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonResult.getData();
        return data;
    }

    public JsonPageResult getSpacePage(QueryData queryData) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpacePage", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = spaceClient.getSpacePage(queryData);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getSpacePage", JSONObject.toJSONString(jsonPageResult));
        ResultHandler.jsonPageResult(jsonPageResult);
        return jsonPageResult;
    }

    public List<Map<String, Object>> getJdProjectList() {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getJdProjectList", "JD");
        final JsonResult jsonResult = spaceClient.getJdProjectList("JD");
        log.info("调用中台接口:{},返回:{}", "spaceClient.getJdProjectList", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonResult.getData();
        return data;
    }

    public List<Map<String, Object>> getSpaceList(Map<String, String> params) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceList", JSONObject.toJSONString(params));
        final JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
        ResultHandler.jsonResult(jsonPageResult);
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonPageResult.getData();
        log.info("调用中台接口:{},返回数量:{}", "spaceClient.getSpaceList", data.size());
        return data;
    }

    public Map<String, Object> getSpaceByJdId(Map<String, String> params) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceByJdId", JSONObject.toJSONString(params));
        final JsonResult jsonResult = spaceClient.getSpaceByJdId(params);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getSpaceByJdId", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        Map<String, Object> data = (Map<String, Object>) jsonResult.getData();
        return data;
    }

    public JsonPageResult getSpaceRelationListByJdIdPage(QueryData queryData) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceRelationListByJdIdPage", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = spaceClient.getSpaceRelationListByJdIdPage(queryData);
        log.info("调用中台接口:{}返回:{}", "spaceClient.getSpaceRelationListByJdIdPage", JSONObject.toJSONString(jsonPageResult));
        ResultHandler.jsonPageResult(jsonPageResult);
        return jsonPageResult;
    }

    public JsonPageResult getSpaceRelationListByJdIdPageNoCount(QueryData queryData) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceRelationListByJdIdPageNoCount", JSONObject.toJSONString(queryData));
        JsonPageResult jsonPageResult = spaceClient.getSpaceRelationListByJdIdPageNoCount(queryData);
        log.info("调用中台接口:{}返回:{}", "spaceClient.getSpaceRelationListByJdIdPageNoCount", JSONObject.toJSONString(jsonPageResult));
        ResultHandler.jsonPageResult(jsonPageResult);
        return jsonPageResult;
    }

    public List<Map<String, Object>> getSpacerRelationListByJdId(Map<String, String> map) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpacerRelationListByJdId", JSONObject.toJSONString(map));
        final JsonPageResult jsonPageResult = spaceClient.getSpacerRelationListByJdId(map);
        ResultHandler.jsonResult(jsonPageResult);
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonPageResult.getData();
        log.info("调用中台接口:{},返回数量:{}", "spaceClient.getSpacerRelationListByJdId", dataList.size());
        return dataList;
    }

    public List<Map<String, Object>> getRelationNum(String projectId) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getRelationNum", projectId);
        JsonResult jsonResult = spaceClient.getRelationNum(projectId);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getRelationNum", JSONObject.toJSONString(jsonResult));
        ResultHandler.jsonResult(jsonResult);
        List<Map<String, Object>> list = (List<Map<String, Object>>) jsonResult.getData();
        return list;
    }

    public List<Map<String, Object>> getProjectListByOrgRangeId(Map<String, String> map) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getProjectListByOrgRangeId", JSONObject.toJSONString(map));
        JsonResult jsonResult = spaceClient.getProjectListByOrgRangeId(map);
        ResultHandler.jsonResult(jsonResult);
        List<Map<String, Object>> list = (List<Map<String, Object>>) jsonResult.getData();
        log.info("调用中台接口:{},返回数量:{}", "spaceClient.getProjectListByOrgRangeId", list.size());
        return list;
    }

    public List<Map<String, Object>> getObjectByJdProjectIdList(List<String> projectIds) {
        log.info("调用中台接口:{},参数:{}", "spaceClient.getObjectByJdProjectIdList", projectIds);
        JsonResult jsonResult = spaceClient.getObjectByJdProjectIdList(projectIds);
        ResultHandler.jsonResult(jsonResult);
        List<Map<String, Object>> list = (List<Map<String, Object>>) jsonResult.getData();
        return list;
    }
}
