package com.redxun.constructionJidian.core.service;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.entity.JsonPage;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.dto.*;
import com.redxun.constructionJidian.core.entity.*;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointListVo;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * [中台对象实例表]业务服务类
 */
@Slf4j
@Service
public class MpObjectServiceImpl {

    @Resource
    private ConstructionMappingServiceImpl constructionMappingService;
    @Resource
    private SpaceClient spaceClient;
    @Resource
    private SystemEquipmentTypeServiceImpl systemEquipmentTypeService;
    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;
    @Resource
    private BasicSystemServiceImpl basicSystemService;
    @Resource
    private InfoPointServiceImpl infoPointService;
    @Resource
    private BasicRelationServiceImpl basicRelationService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource(name = "xkzxdmpKafkaTemplate")
    private KafkaTemplate<String, String> xkzxdmpKafkaTemplate;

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
            //从中台查询项目、楼座（建筑）、楼层、空间
            getSpaceList(list, projectId);
            //从项目构建-机电查询系统
            buildSystem(list, projectId);
            jsonResult.setData(list);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("失败");
        }
        return jsonResult;
    }

    /**
     * 查询中台数据
     *
     * @param list
     * @param projectId
     */
    public void getSpaceList(List<Map<String, Object>> list, String projectId) {
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", "1");
        final JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口结果为空");
            return;
        }
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonPageResult.getData();
        if (CollectionUtils.isEmpty(dataList)) {
            log.error("调用中台接口结果为空");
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
        // todo 批量
        for (Map<String, Object> data : dataList) {
            final Map<String, Object> infos = (Map<String, Object>) data.get("infos");
            Object objType = data.get("objType");
            Object classCode = data.get("classCode");
            //如果classCode不为空，则根据对应关系表转换classCode
            if (ObjectUtils.isNotEmpty(classCode) && !"equipment".equals(objType)) {
                List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                        new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
                if (!CollectionUtils.isEmpty(constructionMappingList)) {
                    final ConstructionMapping constructionMapping = constructionMappingList.get(0);
                    objType = "space";
                    classCode = constructionMapping.getClassCode();
                }
            }
            Map<String, Object> map = new HashMap<>();
            if (!CollectionUtils.isEmpty(infos)) {
                for (Map.Entry<String, Object> entry : infos.entrySet()) {
                    map.put(entry.getKey(), entry.getValue());
                }
            }
            buildBasicObject(map, data.get("id"), data.get("jdProjectId"), classCode, objType, data.get("localId"), data.get("localName"));
            final List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(
                    new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, data.get("id")));
            if (!CollectionUtils.isEmpty(basicObjectParams)) {
                buildBasicObjectParam(basicObjectParams, map, String.valueOf(data.get("id")));
            }
            list.add(map);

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
        // todo 批量
        for (BasicSystem basicSystem : basicSystems) {
            Map<String, Object> map = new HashMap<>();
            buildBasicObject(map, basicSystem.getId(), basicSystem.getProjectId(), basicSystem.getClassCode(),
                    "system", basicSystem.getLocalId(), basicSystem.getLocalName());
            final List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(
                    new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, basicSystem.getId()));
            if (!CollectionUtils.isEmpty(basicObjectParams)) {
                buildBasicObjectParam(basicObjectParams, map, basicSystem.getId());
            }
            list.add(map);
        }
    }

    private void buildBasicObjectParam(List<BasicObjectParam> basicObjectParams, Map<String, Object> map, String objectId) {
        // todo 批量
        for (BasicObjectParam basicObjectParam : basicObjectParams) {
            final InfoPoint infoPoint = infoPointService.getById(basicObjectParam.getInfoPointId());
            if ("1".equals(infoPoint.getType())) {
                map.put(infoPoint.getCode(), basicObjectParam.getOutParamId());
            } else {
                map.put(infoPoint.getCode(), objectId + "-" + infoPoint.getGnh());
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
     * @param localId    对象编码
     * @param localName  对象名称
     * @return
     */
    private void buildBasicObject(Map<String, Object> map,
                                  Object id, Object projectId, Object classCode, Object objectType, Object localId, Object localName) {
        map.put("id", id);
        map.put("projectId", projectId);
        map.put("classCode", classCode);
        map.put("objType", objectType);
        map.put("localId", localId);
        map.put("localName", localName);
    }

    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult list(QueryData queryData) {
        JsonPageResult jsonPageResult = spaceClient.getSpacePage(queryData);
        if (!jsonPageResult.getSuccess()) {
            log.info("调用中台接口失败");
            return jsonPageResult;
        }
        if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
            log.error("调用中台接口结果为空");
            return jsonPageResult;
        }
        List data = jsonPageResult.getResult().getData();
        if (CollectionUtils.isEmpty(data)) {
            return jsonPageResult;
        }
        List<ObjectInfoPointListVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectInfoPointListVo objectInfoPointListVo = buildObjectListVo(obj);
            if (!ObjectUtils.isEmpty(objectInfoPointListVo)) {
                list.add(objectInfoPointListVo);
            }
        }
        jsonPageResult.getResult().setData(list);
        return jsonPageResult;
    }

//    /**
//     * 分页获取数据
//     *
//     * @return
//     */
//    public JsonPageResult listSwitchViews(QueryData queryData, String collectorCode, String infoPointCode, String infoPointName) {
//        final Map<String, String> queryDataParams = queryData.getParams();
//        String jdProjectId = queryDataParams.get("jdProjectId");
//        String objectType = queryDataParams.get("objType");
//        String classCode = queryDataParams.get("classCode");
//        String localId = queryDataParams.get("localId");
//        String localName = queryDataParams.get("localName");
//        Map<String, String> params = new HashMap<>();
//        params.put("jdProjectId", jdProjectId);
//        params.put("tenantId", "1");
//        params.put("objType", objectType);
//        params.put("classCode", classCode);
//        params.put("localId", localId);
//        params.put("localName", localName);
//        //模拟请求中台全部数据
//        JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
//        log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
//        if (!jsonPageResult.getSuccess()) {
//            log.error("调用接口失败");
//            return jsonPageResult;
//        }
//        List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonPageResult.getData();
//        if (CollectionUtils.isEmpty(dataList)) {
//            log.error("接口返回列表为空");
//            return jsonPageResult;
//        }
//        List<String> idList = new ArrayList<>();
//        for (Object obj : dataList) {
//            JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
//            idList.add(jsonObject.getString("id"));
//        }
//        final Integer pageNo = queryData.getPageNo();
//        final Integer pageSize = queryData.getPageSize();
//        InfoPointDto allInfoPointDto = new InfoPointDto();
//        allInfoPointDto.setPageNo((pageNo - 1) * pageSize);
//        allInfoPointDto.setPageSize(pageSize);
//        allInfoPointDto.setProjectId(jdProjectId);
//        allInfoPointDto.setCollectorCode(collectorCode);
//        allInfoPointDto.setClassCode(classCode);
//        allInfoPointDto.setIdList(idList);
//        allInfoPointDto.setInfoPointCode(infoPointCode);
//        allInfoPointDto.setInfoPointName(infoPointName);
//        final Integer countAllPoint = infoPointService.countAllPoint(allInfoPointDto);
//        JsonPageResult jsonPageResultReturn = JsonPageResult.getSuccess("成功");
//        if (countAllPoint == 0) {
//            return jsonPageResultReturn;
//        }
//        final List<BasicObjectParamDto> basicObjectParamVos = infoPointService.queryByInfoPointDto(allInfoPointDto);
//        List<ObjectInfoPointVo> list = new ArrayList<>();
//        for (BasicObjectParamDto infoPoint : basicObjectParamVos) {
//            ObjectInfoPointVo objectInfoPointVo = new ObjectInfoPointVo();
//            objectInfoPointVo.setBuildingName("buildingName");
//            objectInfoPointVo.setId("objectId");
//            objectInfoPointVo.setLocalId("localId");
//            objectInfoPointVo.setFloorName("floorName");
//            objectInfoPointVo.setLocalName("localName");
//            objectInfoPointVo.setProjectId("projectId");
//            objectInfoPointVo.setClassCode("classCode");
//            objectInfoPointVo.setClassName("className");
//            objectInfoPointVo.setInfoPoint(infoPoint);
//            list.add(objectInfoPointVo);
//        }
//        JsonPage jsonPage = new JsonPage(
//                Long.valueOf(pageSize), Long.valueOf(pageNo), Long.valueOf(countAllPoint), Long.valueOf(countAllPoint/pageSize), list);
//        jsonPageResultReturn.setResult(jsonPage);
//        return jsonPageResultReturn;

//        List<ObjectInfoPointVo> list = new ArrayList<>();
//        for (Object obj : dataList) {
//            JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
//            final String objectId = jsonObject.getString("id");
//            final String projectId = jsonObject.getString("jdProjectId");
//            final String localId = jsonObject.getString("localId");
//            final String localName = jsonObject.getString("localName");
//            String classCode = jsonObject.getString("classCode");
//            //主对象的从对象infos
//            JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
//            //对象基础信息开始
//            final String buildingName = infos.getString("buildingName");
//            final String floorName = infos.getString("floorName");
//            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
//                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
//            String className = null;
//            if (CollectionUtils.isEmpty(constructionMappingList)) {
//                List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
//                        .eq(SystemEquipmentType::getClassCode, classCode));
//                if (!CollectionUtils.isEmpty(systemEquipmentTypes)) {
//                    className = systemEquipmentTypes.get(0).getName();
//                }
//            } else {
//                classCode = constructionMappingList.get(0).getClassCode();
//                className = constructionMappingList.get(0).getName();
//            }
//            InfoPoint infoPointEntity = new InfoPoint();
//            infoPointEntity.setClassCode(classCode);
//            infoPointEntity.setProjectId(projectId);
//            infoPointEntity.setCode(infoPointCode);
//            infoPointEntity.setName(infoPointName);
//            infoPointEntity.setConstructionShow(1);
//            final List<BasicObjectParamDto> basicObjectParamVoList = basicObjectParamService.buildBasicObjectParamVo(
//                    infoPointEntity, objectId, localName, collectorCode);
//            if (CollectionUtils.isEmpty(basicObjectParamVoList)) {
//                continue;
//            }
//            for (BasicObjectParamDto infoPoint : basicObjectParamVoList) {
//                ObjectInfoPointVo objectInfoPointVo = new ObjectInfoPointVo();
//                objectInfoPointVo.setBuildingName(buildingName);
//                objectInfoPointVo.setId(objectId);
//                objectInfoPointVo.setLocalId(localId);
//                objectInfoPointVo.setFloorName(floorName);
//                objectInfoPointVo.setLocalName(localName);
//                objectInfoPointVo.setProjectId(projectId);
//                objectInfoPointVo.setInfoPoint(infoPoint);
//                objectInfoPointVo.setClassCode(classCode);
//                objectInfoPointVo.setClassName(className);
//                list.add(objectInfoPointVo);
//            }
//        }
//        final Integer pageNo = queryData.getPageNo();
//        final Integer pageSize = queryData.getPageSize();
//        // 记录总数
//        Integer count = list.size();
//        // 页数
//        Integer pageCount;
//        if (count % pageSize == 0) {
//            pageCount = count / pageSize;
//        } else {
//            pageCount = count / pageSize + 1;
//        }
//        int fromIndex; // 开始索引
//        int toIndex; // 结束索引
//        if (!pageCount.equals(pageNo + 1)) {
//            fromIndex = pageNo * pageSize;
//            toIndex = fromIndex + pageSize;
//            if (toIndex > count) {
//                fromIndex = (pageNo - 1) * pageSize;
//                toIndex = count;
//            }
//        } else {
//            fromIndex = pageNo * pageSize;
//            toIndex = count;
//        }
//        List<ObjectInfoPointVo> pageList = list.subList(fromIndex, toIndex);
//        JsonPageResult jsonPageResultReturn = JsonPageResult.getSuccess("成功");
//        JsonPage jsonPage = new JsonPage(
//                Long.valueOf(pageSize), Long.valueOf(pageNo), Long.valueOf(count), Long.valueOf(pageCount), pageList);
//        jsonPageResultReturn.setResult(jsonPage);
//        return jsonPageResultReturn;
//    }

    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult listSwitchViews(QueryData queryData, String collectorCode, String infoPointCode, String infoPointName) {
        JsonPageResult jsonPageResultReturn = JsonPageResult.getSuccess("成功");
        final Map<String, String> queryDataParams = queryData.getParams();
        String jdProjectIdParam = queryDataParams.get("jdProjectId");
        String objTypeParam = queryDataParams.get("objType");
        String classCodeParam = queryDataParams.get("classCode");
        String localIdParam = queryDataParams.get("localId");
        String localNameParam = queryDataParams.get("localName");
        final Integer pageNo = queryData.getPageNo();
        final Integer pageSize = queryData.getPageSize();
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", jdProjectIdParam);
        params.put("tenantId", "1");
        params.put("objType", objTypeParam);
        params.put("classCode", classCodeParam);
        params.put("localId", localIdParam);
        params.put("localName", localNameParam);
        //模拟请求中台全部数据
        JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口失败");
            return jsonPageResult;
        }
        List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonPageResult.getData();
        if (CollectionUtils.isEmpty(dataList)) {
            log.error("调用中台接口结果为空");
            return jsonPageResult;
        }
        List<ObjectInfoPointVo> list = new ArrayList<>();
        // todo 批量
        for (Object obj : dataList) {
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
            final String objType = infos.getString("objType");
            String className = null;
            if (!"equipment".equals(objType)) {
                List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                        new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
                if (!CollectionUtils.isEmpty(constructionMappingList)) {
                    classCode = constructionMappingList.get(0).getClassCode();
                    className = constructionMappingList.get(0).getName();
                }
            } else {
                List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                        .eq(SystemEquipmentType::getClassCode, classCode));
                if (!CollectionUtils.isEmpty(systemEquipmentTypes)) {
                    className = systemEquipmentTypes.get(0).getName();
                }
            }
            InfoPointObjectParamDto infoPointObjectParamDto = new InfoPointObjectParamDto();
            infoPointObjectParamDto.setClassCode(classCode);
            infoPointObjectParamDto.setProjectId(projectId);
            infoPointObjectParamDto.setCode(infoPointCode);
            infoPointObjectParamDto.setName(infoPointName);
            infoPointObjectParamDto.setConstructionShow("1");
            infoPointObjectParamDto.setObjectId(objectId);
            infoPointObjectParamDto.setLocalName(localName);
            infoPointObjectParamDto.setCollectorCode(collectorCode);
            final List<BasicObjectParamDto> basicObjectParamDtoList = infoPointService.getBasicObjectParamDto(infoPointObjectParamDto);
            if (CollectionUtils.isEmpty(basicObjectParamDtoList)) {
                continue;
            }
            for (BasicObjectParamDto basicObjectParamDto : basicObjectParamDtoList) {
                ObjectInfoPointVo objectInfoPointVo = new ObjectInfoPointVo();
                objectInfoPointVo.setBuildingName(buildingName);
                objectInfoPointVo.setId(objectId);
                objectInfoPointVo.setLocalId(localId);
                objectInfoPointVo.setFloorName(floorName);
                objectInfoPointVo.setLocalName(localName);
                objectInfoPointVo.setProjectId(projectId);
                objectInfoPointVo.setInfoPoint(basicObjectParamDto);
                objectInfoPointVo.setClassCode(classCode);
                objectInfoPointVo.setClassName(className);
                objectInfoPointVo.setReading(basicObjectParamDto.getReading());
                list.add(objectInfoPointVo);
            }
        }
        // 一共多少条记录
        int totalRecord = list.size();
        if (totalRecord == 0) {
            return jsonPageResultReturn;
        }
        // 一共多少页
        int totalPage = totalRecord % pageSize;
        if (totalPage > 0) {
            totalPage = totalRecord / pageSize + 1;
        } else {
            totalPage = totalRecord / pageSize;
        }
        // 当前第几页数据
        int currentPage = totalPage < pageNo ? totalPage : pageNo;
        // 起始索引
        int fromIndex = pageSize * (currentPage - 1);
        // 结束索引
        int toIndex = pageSize * currentPage > totalRecord ? totalRecord : pageSize * currentPage;
        List<ObjectInfoPointVo> pageList = list.subList(fromIndex, toIndex);
        JsonPage jsonPage = new JsonPage(
                Long.valueOf(pageSize), Long.valueOf(pageNo), Long.valueOf(totalRecord), Long.valueOf(totalPage), pageList);
        jsonPageResultReturn.setResult(jsonPage);
        return jsonPageResultReturn;
    }

    /**
     * 根据ids（逗号分隔）获取数据
     *
     * @param id
     * @return
     */
    public List<ObjectInfoPointListVo> getByIds(String id) {
        JsonResult jsonResult = spaceClient.getByIds(id);
        if (!jsonResult.getSuccess()) {
            log.error("调用中台接口失败");
            return null;
        }
        if (ObjectUtils.isEmpty(jsonResult.getData())) {
            log.error("调用中台接口结果为空");
            return null;
        }
        List data = (List) jsonResult.getData();
        List<ObjectInfoPointListVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectInfoPointListVo objectInfoPointListVo = buildObjectListVo(obj);
            if (!ObjectUtils.isEmpty(objectInfoPointListVo)) {
                list.add(objectInfoPointListVo);
            }
        }
        return list;
    }

    /**
     * 构建buildObjectDto
     * 如果对象的id是以Sy开头则查询项目构建-机电数据库，否则查询中台数据
     *
     * @param objectId 对象id
     * @param flag     是否构建完成参数
     * @return
     */
    public ObjectDto buildObjectDto(String objectId, boolean flag) {
        String objType = null;
        ObjectDto objectDto;
        if (objectId.contains("Sy")) {
            final BasicSystem basicSystem = basicSystemService.getById(objectId);
            if (ObjectUtils.isEmpty(basicSystem)) {
                return null;
            }
            objectDto = new ObjectDto();
            if (!flag) {
                return objectDto;
            }
            objectDto.setLocalName(basicSystem.getLocalName());
            String classCode = basicSystem.getClassCode();
            final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.getByClassCode(classCode);
            objType = CollectionUtils.isEmpty(systemEquipmentTypes) ? classCode : systemEquipmentTypes.get(0).getName();
        } else {
            final JsonResult jsonResult = spaceClient.getByIds(objectId);
            if (!jsonResult.getSuccess()) {
                log.error("调用中台接口失败");
                return null;
            }
            if (ObjectUtils.isEmpty(jsonResult.getData())) {
                log.error("调用中台接口结果为空");
                return null;
            }
            List<Map<String, String>> mapList = (List<Map<String, String>>) jsonResult.getData();
            objectDto = new ObjectDto();
            if (!flag) {
                return objectDto;
            }
            objectDto.setLocalName(mapList.get(0).get("localName"));
            if (objectId.contains("Eq")) {
                String classCode = mapList.get(0).get("classCode");
                final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.getByClassCode(classCode);
                objType = systemEquipmentTypes.size() > 0 ? systemEquipmentTypes.get(0).getName() : classCode;
            } else if (objectId.contains("Sp")) {
                String classCode = mapList.get(0).get("classCode");
                final List<ConstructionMapping> constructionMappings = constructionMappingService.list(
                        new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
                objType = CollectionUtils.isEmpty(constructionMappings) ? objType : constructionMappings.get(0).getName();
            } else if (objectId.contains("Fl")) {
                objType = "楼层";
            } else if (objectId.contains("Bd")) {
                objType = "建筑";
            } else if (objectId.contains("Pj")) {
                objType = "项目";
            }
        }
        objectDto.setObjType(objType);
        return objectDto;
    }

    /**
     * 组装对象视图实体
     *
     * @param obj
     * @return
     */
    private ObjectInfoPointListVo buildObjectListVo(Object obj) {
        //主对象
        JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
        String projectId = jsonObject.getString("jdProjectId");
        //主对象的从对象infos
        JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
        String id = jsonObject.getString("id");
        String localId = jsonObject.getString("localId");
        String classCode = jsonObject.getString("classCode");
        String objType = jsonObject.getString("objType");
        //对象基础信息开始
        ObjectInfoPointListVo objectInfoPointListVo = new ObjectInfoPointListVo();
        objectInfoPointListVo.setBuildingName(infos.getString("buildingName"));
        objectInfoPointListVo.setId(id);
        objectInfoPointListVo.setLocalId(localId);
        objectInfoPointListVo.setFloorName(infos.getString("floorName"));
        objectInfoPointListVo.setLocalName(jsonObject.getString("localName"));
        objectInfoPointListVo.setProjectId(projectId);
        objectInfoPointListVo.setClassCode(classCode);
        if (!StringUtils.isEmpty(classCode) && !"equipment".equals(objType)) {
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
            if (CollectionUtils.isEmpty(constructionMappingList)) {
                List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, classCode));
                if (!CollectionUtils.isEmpty(list)) {
                    objectInfoPointListVo.setClassName(list.get(0).getName());
                }
            } else {
                objectInfoPointListVo.setClassCode(constructionMappingList.get(0).getClassCode());
                objectInfoPointListVo.setClassName(constructionMappingList.get(0).getName());
            }
        }
        if ("equipment".equals(objType)) {
            SystemDto systemDto = basicRelationService.getSystemDtoByObjectId(id);
            if (ObjectUtils.isNotEmpty(systemDto)) {
                objectInfoPointListVo.setSystemName(systemDto.getLocalName());
            }
        }
        //对象基础信息结束
        objectInfoPointListVo.setInfoPoint(basicObjectParamService.buildParamOrInfoPoint(projectId,
                objectInfoPointListVo.getId(), objectInfoPointListVo.getLocalName(), objectInfoPointListVo.getClassCode(), true));
        return objectInfoPointListVo;
    }

    /**
     * 获取项目列表
     */
    public void syncEquipmentLedger() {
        final JsonResult jsonResult = spaceClient.getJdProjectList("JD");
        if (!jsonResult.getSuccess()) {
            log.error("调用中台接口失败");
        }
        List<Map<String, String>> dataList = (List<Map<String, String>>) jsonResult.getData();
        if (CollectionUtils.isEmpty(dataList)) {
            log.error("调用中台接口结果为空");
            return;
        }
        for (Map<String, String> obj : dataList) {
            syncEquipmentLedgerByProjectId(obj.get("jdProjectId"));
        }

    }

    /**
     * 根据广场id同步设备台账
     *
     * @param projectId
     */
    public void syncEquipmentLedgerByProjectId(String projectId) {
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", "1");
        params.put("objType", "equipment");
        //模拟请求中台全部数据
        JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口失败");
            return;
        }
        List<Map<String, String>> dataList = (List<Map<String, String>>) jsonPageResult.getData();
        if (CollectionUtils.isEmpty(dataList)) {
            log.error("调用中台接口结果为空");
            return;
        }
        for (Map<String, String> obj : dataList) {
            // todo 拼接参数
            final MessageModelDto messageModelDto = fromModel(obj.get("localName"), obj.get("jdProjectId"), obj.get("classCode"),
                    obj.get("classCode"), buildBatchNo(obj.get("jdProjectId")), obj.get("id"), obj.get("name"));
//            final String objectId = jsonObject.getString("id");
//            final String projectId = jsonObject.getString("jdProjectId");
//            final String localId = jsonObject.getString("localId");
//            final String localName = jsonObject.getString("localName");
//            String classCode = jsonObject.getString("classCode");
//            //主对象的从对象infos
//            JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
//            //对象基础信息开始
//            final String buildingName = infos.getString("buildingName");
//            final String floorName = infos.getString("floorName");
            xkzxdmpKafkaTemplate.send("huiyun3_anjian_Cdata", JSONObject.toJSONString(messageModelDto));
            break;
        }
    }

    /**
     * 转换推送大数据中心实体
     *
     * @param mountSite    设备名称 localName
     * @param projectCode  广场编码 jdProjectId转换
     * @param systemCode   子系统编码 classCode反向查找-映射
     * @param batchNo      批次号 生成
     * @param deviceType   设备类型编码 classCode映射
     * @param eqId         设备id id
     * @param deviceCnName 设备中文名称（带楼层） name
     * @return
     */
    private MessageModelDto fromModel(String mountSite, String projectCode, String systemCode,
                                      String deviceType, int batchNo, String eqId, String deviceCnName) {
        MessageModelDto entity = new MessageModelDto();
        entity.setMountSite(mountSite);
        entity.setBuildingCode(projectCode);
        entity.setSystemCode(systemCode);
        entity.setDeviceType(deviceType);
        entity.setBatchNo(batchNo);
        entity.setOperationTime(new Date());
        entity.setDeviceUID(eqId);
        entity.setDeviceCnName(deviceCnName);
        return entity;
    }

    /**
     * 生成批次号
     *
     * @param projectId 项目id
     * @return
     */
    private Integer buildBatchNo(String projectId) {
        projectId = "equipment_uniqueNo_".concat(projectId);
        Integer count = (Integer) redisTemplate.opsForValue().get(projectId);
        if (Objects.isNull(count)) {
            count = 1;
            redisTemplate.opsForValue().set(projectId, 1, 24, TimeUnit.HOURS);
        } else {
            Long increment = redisTemplate.opsForValue().increment(projectId, 1);
            count = Integer.valueOf(String.valueOf(increment));
            redisTemplate.opsForValue().set(projectId, increment);
        }
        Date nowTime = new Date();
        Integer day = 1;
        String result = (String) redisTemplate.opsForValue().get("equipment_uniqueNo_day1");
        if (StringUtils.isEmpty(result)) {
            redisTemplate.opsForValue().set("equipment_uniqueNo_day1", DateUtil.format(new Date(), "yyyy-MM-dd"));
        } else {
            long between = DateUtil.between(DateUtil.parse(result, "yyyy-MM-dd"), nowTime, DateUnit.DAY);
            if (between == 0) {
                day = 1;
            } else {
                day = Integer.valueOf(String.valueOf(between));
            }
        }
        Integer batchNo;
        switch (count) {
            case 1:
                batchNo = (day - 1) * 4;
                break;
            default:
                batchNo = (day - 1) * 4 + count - 1;
                break;
        }
        return batchNo;
    }
}
