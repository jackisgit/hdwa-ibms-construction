package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import com.redxun.constructionJidian.core.vo.ObjectInfopointListVo;
import com.redxun.constructionJidian.core.vo.ObjectInfopointVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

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
    public JsonPageResult list(QueryData queryData) {
        JsonPageResult jsonPageResult = spaceClient.getSpacePage(queryData);
        log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用接口失败");
            return jsonPageResult;
        }
        List data = jsonPageResult.getResult().getData();
        if (data.size() == 0) {
            log.error("接口返回列表为空");
            return jsonPageResult;
        }
        List<ObjectInfopointListVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectInfopointListVo objectInfopointListVo = buildObjectListVo(obj);
            if (!ObjectUtils.isEmpty(objectInfopointListVo)) {
                list.add(objectInfopointListVo);
            }
        }
        jsonPageResult.getResult().setData(list);
        return jsonPageResult;
    }

    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult listSwitchViews(QueryData queryData) {
        final Integer pageNo = queryData.getPageNo();
        final Integer pageSize = queryData.getPageSize();
        queryData.setPageNo(1);
        queryData.setPageSize(100000);
        //模拟请求中台全部数据
        JsonPageResult jsonPageResult = spaceClient.getSpacePage(queryData);
        log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用接口失败");
            return jsonPageResult;
        }
        List data = jsonPageResult.getResult().getData();
        if (data.size() == 0) {
            log.error("接口返回列表为空");
            return jsonPageResult;
        }
        List<ObjectInfopointVo> list = new ArrayList<>();
        for (Object obj : data) {
            JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
            String id = jsonObject.getString("id");
            final List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(
                    new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, id));
            if (basicObjectParams.isEmpty()) {
                continue;
            }
            for (BasicObjectParam basicObjectParam : basicObjectParams) {
                ObjectInfopointVo objectInfopointVo = new ObjectInfopointVo();
                BasicObjectParamVo infopoint = new BasicObjectParamVo();
                BeanUtils.copyProperties(basicObjectParam, infopoint);
                objectInfopointVo.setInfopoint(infopoint);
                String projectId = jsonObject.getString("jdProjectId");
                //主对象的从对象infos
                JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
                //对象基础信息开始
                objectInfopointVo.setBuildingName(infos.getString("buildingName"));
                objectInfopointVo.setId(jsonObject.getString("id"));
                objectInfopointVo.setLocalId(jsonObject.getString("localId"));
                objectInfopointVo.setFloorName(infos.getString("floorName"));
                objectInfopointVo.setLocalName(jsonObject.getString("localName"));
                String classCode = jsonObject.getString("classCode");
                objectInfopointVo.setProjectId(projectId);
                objectInfopointVo.setClassCode(classCode);
                if (!StringUtils.isEmpty(classCode)) {
                    List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                            new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
                    if (CollectionUtils.isEmpty(constructionMappingList)) {
                        List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, classCode));
                        if (!CollectionUtils.isEmpty(systemEquipmentTypes)) {
                            objectInfopointVo.setClassName(systemEquipmentTypes.get(0).getName());
                        }
                    } else {
                        objectInfopointVo.setClassCode(constructionMappingList.get(0).getClassCode());
                        objectInfopointVo.setClassName(constructionMappingList.get(0).getName());
                    }
                }
                list.add(objectInfopointVo);
            }
        }
        // 记录总数
        Integer count = list.size();
        // 页数
        Integer pageCount;
        if (count % pageSize == 0) {
            pageCount = count / pageSize;
        } else {
            pageCount = count / pageSize + 1;
        }
        int fromIndex; // 开始索引
        int toIndex; // 结束索引
        if (!pageCount.equals(pageNo + 1)) {
            fromIndex = pageNo * pageSize;
            toIndex = fromIndex + pageSize;
            if (toIndex > count) {
                fromIndex = (pageNo - 1) * pageSize;
                toIndex = count;
            }
        } else {
            fromIndex = pageNo * pageSize;
            toIndex = count;
        }
        List<ObjectInfopointVo> pageList = list.subList(fromIndex, toIndex);
        jsonPageResult.getResult().setPageNo(Long.valueOf(pageNo));
        jsonPageResult.getResult().setPageSize(Long.valueOf(pageSize));
        jsonPageResult.getResult().setTotalPage(Long.valueOf(pageCount));
        jsonPageResult.getResult().setTotalCount(Long.valueOf(count));
        jsonPageResult.getResult().setData(pageList);
        return jsonPageResult;
    }

    /**
     * 根据ids（逗号分隔）获取数据
     *
     * @param id
     * @return
     */
    public List<ObjectInfopointListVo> getByIds(String id) {
        JsonResult jsonResult = spaceClient.getByIds(id);

        log.info("调用中台详情接口返回：{}", JSONObject.toJSONString(jsonResult));
        if (ObjectUtils.isNotEmpty(jsonResult) && !jsonResult.getSuccess()) {
            log.error("调用接口失败");
            return null;
        }
        List data = (List) jsonResult.getData();
        if (data.size() == 0) {
            log.error("接口返回列表为空");
            return null;
        }
        List<ObjectInfopointListVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectInfopointListVo objectInfopointListVo = buildObjectListVo(obj);
            if (!ObjectUtils.isEmpty(objectInfopointListVo)) {
                list.add(objectInfopointListVo);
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
    private ObjectInfopointListVo buildObjectListVo(Object obj) {
        //主对象
        JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
        String projectId = jsonObject.getString("jdProjectId");
        //主对象的从对象infos
        JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
        //对象基础信息开始
        ObjectInfopointListVo objectInfopointListVo = new ObjectInfopointListVo();
        objectInfopointListVo.setBuildingName(infos.getString("buildingName"));
        objectInfopointListVo.setId(jsonObject.getString("id"));
        objectInfopointListVo.setLocalId(jsonObject.getString("localId"));
        objectInfopointListVo.setFloorName(infos.getString("floorName"));
        objectInfopointListVo.setLocalName(jsonObject.getString("localName"));
        String classCode = jsonObject.getString("classCode");
        objectInfopointListVo.setProjectId(projectId);
        objectInfopointListVo.setClassCode(classCode);
        if (!StringUtils.isEmpty(classCode)) {
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
            if (CollectionUtils.isEmpty(constructionMappingList)) {
                List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, classCode));
                if (!CollectionUtils.isEmpty(list)) {
                    objectInfopointListVo.setClassName(list.get(0).getName());
                }
            } else {
                objectInfopointListVo.setClassCode(constructionMappingList.get(0).getClassCode());
                objectInfopointListVo.setClassName(constructionMappingList.get(0).getName());
            }
        }
        //对象动态态信息结束
        objectInfopointListVo.setInfopoint(basicObjectParamService.buildParamOrInfoPoint(projectId, objectInfopointListVo.getId(), objectInfopointListVo.getClassCode()));
        return objectInfopointListVo;
    }

    /**
     * 组装对象视图实体
     *
     * @param obj
     * @return
     */
    private List<ObjectInfopointVo> buildObjectVo(Object obj) {
        List<ObjectInfopointVo> data = new ArrayList<>();
        //主对象
        JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
        String projectId = jsonObject.getString("jdProjectId");
        //主对象的从对象infos
        JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
        //对象基础信息开始
        ObjectInfopointVo objectInfopointVo = new ObjectInfopointVo();
        objectInfopointVo.setBuildingName(infos.getString("buildingName"));
        objectInfopointVo.setId(jsonObject.getString("id"));
        objectInfopointVo.setLocalId(jsonObject.getString("localId"));
        objectInfopointVo.setFloorName(infos.getString("floorName"));
        objectInfopointVo.setLocalName(jsonObject.getString("localName"));
        String classCode = jsonObject.getString("classCode");
        objectInfopointVo.setProjectId(projectId);
        objectInfopointVo.setClassCode(classCode);
        if (!StringUtils.isEmpty(classCode)) {
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
            if (CollectionUtils.isEmpty(constructionMappingList)) {
                List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, classCode));
                if (!CollectionUtils.isEmpty(list)) {
                    objectInfopointVo.setClassName(list.get(0).getName());
                }
            } else {
                objectInfopointVo.setClassCode(constructionMappingList.get(0).getClassCode());
                objectInfopointVo.setClassName(constructionMappingList.get(0).getName());
            }
        }
        final List<BasicObjectParamVo> list = basicObjectParamService.buildBasicObjectParamVo(projectId, objectInfopointVo.getId(), objectInfopointVo.getClassCode(), null);
        for (BasicObjectParamVo basicObjectParamVo : list) {
            //对象动态态信息结束
            objectInfopointVo.setInfopoint(basicObjectParamVo);
            data.add(objectInfopointVo);
        }
        return data;
    }

}
