package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.vo.ObjectVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * [中台对象实例表]业务服务类
 */
@Slf4j
@Service
public class MpObjectServiceImpl {

    @Autowired
    private ConstructionMappingServiceImpl constructionMappingService;

    @Autowired
    private SpaceClient spaceClient;

    @Autowired
    private SystemEquipmentTypeServiceImpl systemEquipmentTypeService;

    @Autowired
    private BasicObjectParamServiceImpl basicObjectParamService;


    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult listSpaceByParam(QueryData queryData) {
        Map<String, String> params = queryData.getParams();
        String classCode = params.get("classCode");
        if (!StringUtils.isEmpty(classCode)) {
            List<ConstructionMapping> spaceList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getClassCode, classCode));
            if (!CollectionUtils.isEmpty(spaceList)) {
                params.put("classCode", spaceList.get(0).getConstructionCode());
            }
            queryData.setParams(params);
        }
        JsonPageResult jsonPageResult = spaceClient.getSpacePage(queryData);
        log.info(JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用接口失败");
            return jsonPageResult;
        }
        List data = jsonPageResult.getResult().getData();
        if (data.size() == 0) {
            log.error("接口返回列表为空");
            return jsonPageResult;
        }
        List<ObjectVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectVo objectVo = buildObjectVo(obj);
            if (!ObjectUtils.isEmpty(objectVo)) {
                list.add(objectVo);
            }
        }
        jsonPageResult.getResult().setData(list);
        return jsonPageResult;
    }

    /**
     * 根据ids（逗号分隔）获取数据
     *
     * @param id
     * @return
     */
    public List<ObjectVo> getByIds(String id) {
        String idToUpperCase = id.toUpperCase();
        JsonResult jsonResult = null;
        //系统取自项目构建-机电，其他曲子项目构建
        if (idToUpperCase.contains("SP")) {
            jsonResult = spaceClient.getByIds(id);
        } else if (idToUpperCase.contains("EQ")) {
            //todo 调用中台设备接口
//            jsonResult = eqClient.getByIds(id);
        }
        log.info(JSONObject.toJSONString(jsonResult));
        if (ObjectUtils.isNotEmpty(jsonResult) && !jsonResult.getSuccess()) {
            log.error("调用接口失败");
            return null;
        }
        List data = (List) jsonResult.getData();
        if (data.size() == 0) {
            log.error("接口返回列表为空");
            return null;
        }
        List<ObjectVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectVo objectVo = buildObjectVo(obj);
            if (!ObjectUtils.isEmpty(objectVo)) {
                list.add(objectVo);
            }
        }
        return list;
    }

    /**
     * 组装对象视图实体
     *
     * @param obj
     * @return
     */
    private ObjectVo buildObjectVo(Object obj) {
        //主对象
        JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
        String projectId = jsonObject.getString("jdProjectId");
        //主对象的从对象infos
        JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
        //对象基础信息开始
        ObjectVo objectVo = new ObjectVo();
        objectVo.setBuildingName(infos.getString("buildingName"));
        objectVo.setId(jsonObject.getString("id"));
        objectVo.setLocalId(jsonObject.getString("localId"));
        objectVo.setFloorName(infos.getString("floorName"));
        objectVo.setLocalName(jsonObject.getString("localName"));
        String classCode = jsonObject.getString("classCode");
        objectVo.setClassCode(classCode);
        objectVo.setProjectId(projectId);
        if (!StringUtils.isEmpty(classCode)) {
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
            if (CollectionUtils.isEmpty(constructionMappingList)) {
                List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, classCode));
                if (!CollectionUtils.isEmpty(list)) {
                    objectVo.setClassName(list.get(0).getName());
                }
            } else {
                objectVo.setClassCode(constructionMappingList.get(0).getClassCode());
                objectVo.setClassName(constructionMappingList.get(0).getName());
            }
        }
        //对象动态态信息结束
        objectVo.setInfopoint(basicObjectParamService.buildParamOrInfoPoint(projectId, objectVo.getId(), objectVo.getClassCode()));
        return objectVo;
    }


}
