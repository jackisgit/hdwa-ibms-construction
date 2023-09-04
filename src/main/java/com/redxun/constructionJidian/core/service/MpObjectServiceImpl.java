package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.*;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import com.redxun.constructionJidian.core.vo.ObjectInfopointListVo;
import com.redxun.constructionJidian.core.vo.ObjectInfopointVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [中台对象实例表]业务服务类
 */
@Slf4j
@Service
public class MpObjectServiceImpl {

    /**
     * 项目
     */
    private final String PROJECT = "project";
    /**
     * 建筑
     */
    private final String BUILDING = "building";
    /**
     * 楼层
     */
    private final String FLOOR = "floor";
    /**
     * 楼层
     */
    private final String EQUIPMENT = "equipment";
    /**
     * 楼层
     */
    private final String SPACE = "snap,guard";
    @Autowired
    private ConstructionMappingServiceImpl constructionMappingService;
    @Autowired
    private SpaceClient spaceClient;
    @Autowired
    private SystemEquipmentTypeServiceImpl systemEquipmentTypeService;
    @Autowired
    private BasicObjectParamServiceImpl basicObjectParamService;
    @Autowired
    private BasicSystemServiceImpl basicSystemService;
    @Autowired
    private InfopointServiceImpl infopointService;

    /**
     * 根据项目id获取对象数组
     *
     * @param projectId 项目id
     * @return
     */
    public JsonResult listObjectByProjectId(String projectId) {
        JsonResult jsonResult = JsonResult.Success("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            List<Map<String, Object>> list = new ArrayList<>();
            //查询项目
            getSpaceList(list, projectId, PROJECT);
            //查询楼座（建筑）
            getSpaceList(list, projectId, BUILDING);
            //查询楼层
            getSpaceList(list, projectId, FLOOR);
            //查询设备
            getSpaceList(list, projectId, EQUIPMENT);
            //查询空间
            getSpaceList(list, projectId, SPACE);
            //查询系统
            buildSystem(list, projectId);
            jsonResult.setData(list);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
        return jsonResult;
    }

    /**
     * 查询中台数据
     *
     * @param list
     * @param projectId
     * @param objType
     */
    public void getSpaceList(List<Map<String, Object>> list, String projectId, String objType) {
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", "1");
        params.put("objType", objType);
        final JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
        log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用接口失败");
            return;
        }
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonPageResult.getData();
        if (CollectionUtils.isEmpty(dataList)) {
            log.error("接口返回列表为空");
            return;
        }
        buildInfos(dataList, list);
        return;
    }

    /**
     * 解析中台infos
     *
     * @param dataList
     * @param list
     */
    private void buildInfos(List<Map<String, Object>> dataList, List<Map<String, Object>> list) {
        for (Map<String, Object> data : dataList) {
            final Map<String, Object> infos = (Map<String, Object>) data.get("infos");
            final Object objType = data.get("objType");
            String objectType = null;
            if (ObjectUtils.isNotEmpty(objType)) {
                objectType = SPACE.contains(objType.toString()) ? "space" : objType.toString();
            }
            if (CollectionUtils.isEmpty(infos)) {
                final Map<String, Object> map = buildBasicObject(
                        data.get("id"), data.get("jdProjectId"), data.get("classCode"),
                        objectType, 0, data.get("localId"), data.get("localName"));
                list.add(map);
                continue;
            }
            for (Map.Entry<String, Object> entry : infos.entrySet()) {
                final Map<String, Object> map = buildBasicObject(
                        data.get("id"), data.get("jdProjectId"), data.get("classCode"),
                        objectType, 0, data.get("localId"), data.get("localName"));
                map.put(entry.getKey(), entry.getValue());
                list.add(map);
            }

            final List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(
                    new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, data.get("id")));
            if (CollectionUtils.isEmpty(basicObjectParams)) {
                continue;
            }
            for (BasicObjectParam basicObjectParam : basicObjectParams) {
                final Infopoint infopoint = infopointService.getById(basicObjectParam.getInfopointId());
                final Map<String, Object> map = buildBasicObject(
                        data.get("id"), data.get("jdProjectId"), data.get("classCode"),
                        objectType, 0, data.get("localId"), data.get("localName"));
                if (infopoint.getType() == 1) {
                    map.put(infopoint.getCode(), basicObjectParam.getOutParamId());
                } else {
                    map.put(infopoint.getCode(), data.get("id") + "-" + infopoint.getGnh());
                }
                list.add(map);
            }
        }
    }

    /**
     * 构建系统对象
     *
     * @param list
     * @param projectId
     */
    private void buildSystem(List<Map<String, Object>> list, String projectId) {
        final List<BasicSystem> basicSystems = basicSystemService.list(new LambdaQueryWrapper<BasicSystem>()
                .eq(BasicSystem::getProjectId, projectId).eq(BasicSystem::getStatus, 0)
        );
        for (BasicSystem basicSystem : basicSystems) {
            final List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(
                    new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, basicSystem.getId()));
            if (CollectionUtils.isEmpty(basicObjectParams)) {
                final Map<String, Object> map = buildBasicObject(
                        basicSystem.getId(), basicSystem.getProjectId(), basicSystem.getClassCode(), "system", basicSystem.getStatus(),
                        basicSystem.getLocalId(), basicSystem.getLocalName());
                list.add(map);
                continue;
            }
            for (BasicObjectParam basicObjectParam : basicObjectParams) {
                final Infopoint infopoint = infopointService.getById(basicObjectParam.getInfopointId());
                final Map<String, Object> map = buildBasicObject(
                        basicSystem.getId(), basicSystem.getProjectId(), basicSystem.getClassCode(), "system", basicSystem.getStatus(),
                        basicSystem.getLocalId(), basicSystem.getLocalName());
                if (infopoint.getType() == 1) {
                    map.put(infopoint.getCode(), basicObjectParam.getOutParamId());
                } else {
                    map.put(infopoint.getCode(), basicSystem.getId() + "-" + infopoint.getGnh());
                }
                list.add(map);
            }
        }
    }

    /**
     * 构建对象基础信息
     *
     * @param id         主键id
     * @param projectId  项目id
     * @param classCode  类型编码
     * @param objectType 属性类型
     * @param valid      是否删除 0正常1删除
     * @param localId    对象编码
     * @param localName  对象名称
     * @return
     */
    private Map<String, Object> buildBasicObject(
            Object id, Object projectId, Object classCode, Object objectType, Object valid, Object localId, Object localName) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("projectId", projectId);
        map.put("classCode", classCode);
        map.put("objType", objectType);
        map.put("valid", valid);
        map.put("localId", localId);
        map.put("localName", localName);
        return map;
    }

    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult list(QueryData queryData) {
        JsonPageResult jsonPageResult = spaceClient.getSpacePage(queryData);
        log.info("调用中台列表接口参数：{}，返回：{}", JSONObject.toJSONString(queryData), JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用接口失败");
            return jsonPageResult;
        }
        List data = jsonPageResult.getResult().getData();
        if (CollectionUtils.isEmpty(data)) {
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
    public JsonPageResult listSwitchViews(QueryData queryData, String collectorCode, String infopointCode, String infopointName) {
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
        if (CollectionUtils.isEmpty(data)) {
            log.error("接口返回列表为空");
            return jsonPageResult;
        }
        List<ObjectInfopointVo> list = new ArrayList<>();
        for (Object obj : data) {
            JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
            final String objectId = jsonObject.getString("id");
            final String projectId = jsonObject.getString("jdProjectId");
            final String localId = jsonObject.getString("localId");
            final String localName = jsonObject.getString("localName");
            String classCode = jsonObject.getString("classCode");
            //主对象的从对象infos
            JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
            //对象基础信息开始
            final String buildingName = infos.getString("buildingName");
            final String floorName = infos.getString("floorName");
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
            String className = null;
            if (CollectionUtils.isEmpty(constructionMappingList)) {
                List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                        .eq(SystemEquipmentType::getClassCode, classCode));
                if (!CollectionUtils.isEmpty(systemEquipmentTypes)) {
                    className = systemEquipmentTypes.get(0).getName();
                }
            } else {
                classCode = constructionMappingList.get(0).getClassCode();
                className = constructionMappingList.get(0).getName();
            }
            Infopoint infopointEntity = new Infopoint();
            infopointEntity.setClassCode(classCode);
            infopointEntity.setProjectId(projectId);
            infopointEntity.setCode(infopointCode);
            infopointEntity.setName(infopointName);
            infopointEntity.setContructionShow(1);
            final List<BasicObjectParamVo> basicObjectParamVoList = basicObjectParamService.buildBasicObjectParamVo(
                    infopointEntity, objectId, localName, collectorCode);
            if (CollectionUtils.isEmpty(basicObjectParamVoList)) {
                continue;
            }
            for (BasicObjectParamVo infopoint : basicObjectParamVoList) {
                ObjectInfopointVo objectInfopointVo = new ObjectInfopointVo();
                objectInfopointVo.setBuildingName(buildingName);
                objectInfopointVo.setId(objectId);
                objectInfopointVo.setLocalId(localId);
                objectInfopointVo.setFloorName(floorName);
                objectInfopointVo.setLocalName(localName);
                objectInfopointVo.setProjectId(projectId);
                objectInfopointVo.setInfopoint(infopoint);
                objectInfopointVo.setClassCode(classCode);
                objectInfopointVo.setClassName(className);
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
        if (CollectionUtils.isEmpty(data)) {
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
        objectInfopointListVo.setInfopoint(basicObjectParamService.buildParamOrInfoPoint(projectId, objectInfopointListVo.getId(), objectInfopointListVo.getLocalName(), objectInfopointListVo.getClassCode()));
        return objectInfopointListVo;
    }

}
