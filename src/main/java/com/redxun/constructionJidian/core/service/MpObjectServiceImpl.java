package com.redxun.constructionJidian.core.service;

import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.util.TypeUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.redxun.common.base.entity.JsonPage;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.Exception.CustomException;
import com.redxun.constructionJidian.constants.RelationModelEnum;
import com.redxun.constructionJidian.core.dto.*;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.redxun.constructionJidian.core.ledger.*;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointListVo;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * [中台对象实例表]业务服务类
 */
@Slf4j
@Service
public class MpObjectServiceImpl {

    @Value("${tenant-id}")
    String tenantId;
    @Value("${spring.kafka.xkzxdmp.topics}")
    String topic;
    @Resource
    private ConstructionMappingServiceImpl constructionMappingService;
    @Resource
    private SpaceClientFeignHandler spaceClientFeignHandler;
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
    @Resource(name = "redisTemplate2")
    private RedisTemplate redisTemplate;
    @Resource(name = "xkzxdmpKafkaTemplate")
    private KafkaTemplate<String, String> xkzxdmpKafkaTemplate;

    private String convertToDateTimeString(long timestamp) {
        // 创建一个Date对象，将时间戳作为参数传递给构造函数
        Date date = new Date(timestamp);
        // 创建SimpleDateFormat对象，定义日期时间的格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 使用SimpleDateFormat对象的format()方法将Date对象格式化为字符串
        String dateTimeString = sdf.format(date);
        return dateTimeString;
    }

    //表格分为项目、建筑、楼层、空间、系统、设备六个sheet页。
    //项目页字段包括：序号、项目名称、项目编码、项目ID（机电ID）、省市区、建筑层数、气候带、经度、纬度、开业时间。
    //建筑页字段包括：序号、建筑名称、建筑编码（按建筑编码排序）
    //楼层页字段包括：序号、楼层名称、楼层编码（按楼层顺序号排序）
    //空间页字段包括：序号、空间类型、空间名称、空间编码（同类型归集，按空间编码排序）
    //系统页字段包括：序号、系统类型、系统名称、系统编码（同类型归集，按系统编码排序）
    //设备页字段包括：序号、设备类型、设备名称、设备编码、所属系统（所属系统的名称）（同类型归集，按设备编码排））
    public void exportExcel(String projectId, HttpServletResponse response) {
        final List<Map<String, Object>> sheetsList = Lists.newArrayList();
        // 加入多sheet配置列表
        long l1 = System.currentTimeMillis();
        Map<String, Object> exportProjectDTO = exportProjectDTO(projectId);
        if (!ObjectUtils.isEmpty(exportProjectDTO)) {
            sheetsList.add(exportProjectDTO);
        }
        long l2 = System.currentTimeMillis();
        log.info("处理项目耗时:{}", l2 - l1);
        Map<String, Object> exportBuildingDTO = exportBuildingDTO(projectId);
        if (!ObjectUtils.isEmpty(exportBuildingDTO)) {
            sheetsList.add(exportBuildingDTO);
        }
        long l3 = System.currentTimeMillis();
        log.info("处理建筑耗时:{}", l3 - l2);
        Map<String, Object> exportFloorDTO = exportFloorDTO(projectId);
        if (!ObjectUtils.isEmpty(exportFloorDTO)) {
            sheetsList.add(exportFloorDTO);
        }
        long l4 = System.currentTimeMillis();
        log.info("处理楼层耗时:{}", l4 - l3);
        Map<String, Object> exportSpaceDTO = exportSpaceDTO(projectId);
        if (!ObjectUtils.isEmpty(exportSpaceDTO)) {
            sheetsList.add(exportSpaceDTO);
        }
        long l5 = System.currentTimeMillis();
        log.info("处理空间耗时:{}", l5 - l4);
        Map<String, Object> exportSystemDTO = exportSystemDTO(projectId);
        if (!ObjectUtils.isEmpty(exportSystemDTO)) {
            sheetsList.add(exportSystemDTO);
        }
        long l6 = System.currentTimeMillis();
        log.info("处理系统耗时:{}", l6 - l5);
        Map<String, Object> exportEquipmentDTO = exportEquipmentDTO(projectId);
        if (!ObjectUtils.isEmpty(exportEquipmentDTO)) {
            sheetsList.add(exportEquipmentDTO);
        }
        long l7 = System.currentTimeMillis();
        log.info("处理设备耗时:{}", l7 - l6);
        //导出操作
        FileUtil.exportExcel(sheetsList, "台账数据--" + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + ".xlsx", response);
        long l8 = System.currentTimeMillis();
        log.info("导出数据总耗时:{}，导出耗时{}", l8 - l1, l8 - l7);
    }

    /**
     * 导出项目
     *
     * @param projectId
     * @return
     */
    private Map<String, Object> exportProjectDTO(String projectId) {
        List<String> projectIds = new ArrayList<>();
        projectIds.add(projectId);
        JsonResult jsonResult = null;
        try {
            jsonResult = spaceClientFeignHandler.getObjectByJdProjectIdList(projectIds);
        } catch (CustomException e) {
            return null;
        }
        int size = ((Collection) jsonResult.getData()).size();
        String jsonString = JSONObject.toJSONString(jsonResult.getData());
        List<ProjectDTO> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            ProjectDTO projectDTO = new ProjectDTO();
            //序号
            int index = i + 1;
            projectDTO.setIndex(index);
            //项目名称
            Object projectName = JSONPath.read(jsonString, "$[" + i + "].localName");
            projectDTO.setProjectName(projectName);
            //项目ID
            Object jdProjectId = JSONPath.read(jsonString, "$[" + i + "].jdProjectId");
            projectDTO.setJdProjectId(jdProjectId);
            //开业时间
            Object businessOpeningTime = JSONPath.read(jsonString, "$[" + i + "].businessOpeningTime");
            projectDTO.setBusinessOpeningTime(businessOpeningTime);
            //省市区
            String addrProvince = String.valueOf(JSONPath.read(jsonString, "$[" + i + "].infos.addrProvince"));
            String addrCity = String.valueOf(JSONPath.read(jsonString, "$[" + i + "].infos.addrCity"));
            String addrCounty = String.valueOf(JSONPath.read(jsonString, "$[" + i + "].infos.addrCounty"));
            String shengshiqu = addrProvince + addrCity + addrCounty;
            projectDTO.setShengshiqu(shengshiqu);
            //建筑层数
            Object maxFloor = JSONPath.read(jsonString, "$[" + i + "].infos.maxFloor");
            projectDTO.setMaxFloor(maxFloor);
            //气候带
            Object climateZone = JSONPath.read(jsonString, "$[" + i + "].infos.climateZone");
            projectDTO.setClimateZone(climateZone);
            //经度
            Object longitude = JSONPath.read(jsonString, "$[" + i + "].infos.longitude");
            projectDTO.setLongitude(longitude);
            //纬度
            Object latitude = JSONPath.read(jsonString, "$[" + i + "].infos.latitude");
            projectDTO.setLatitude(latitude);
            list.add(projectDTO);
        }

        final String sheetNameOne = "项目";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put("title", exportParams);
        map.put("entity", ProjectDTO.class);
        map.put("data", list);
        return map;
    }

    /**
     * 导出建筑
     *
     * @param projectId
     * @return
     */
    private Map<String, Object> exportBuildingDTO(String projectId) {
        List<Map<String, Object>> buildings = null;
        try {
            buildings = getJsonPageResult(projectId, "building", null);
        } catch (CustomException e) {
            return null;
        }
        List<BuildingDTO> list = new ArrayList<>();
        for (int i = 0; i < buildings.size(); i++) {
            BuildingDTO buildingDTO = new BuildingDTO();
            int index = i + 1;
            buildingDTO.setIndex(index);
            Object localId = buildings.get(i).get("localId");
            buildingDTO.setLocalId(localId);
            Object localName = buildings.get(i).get("localName");
            buildingDTO.setLocalName(localName);
            list.add(buildingDTO);
        }
        final String sheetNameOne = "建筑";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put("title", exportParams);
        map.put("entity", BuildingDTO.class);
        map.put("data", list);
        return map;
    }

    /**
     * 导出楼层
     *
     * @param projectId
     * @return
     */
    private Map<String, Object> exportFloorDTO(String projectId) {
        List<Map<String, Object>> floors = null;
        try {
            floors = getJsonPageResult(projectId, "floor", null);
        } catch (CustomException e) {
            return null;
        }
        List<FloorDTO> list = new ArrayList<>();
        for (int i = 0; i < floors.size(); i++) {
            FloorDTO floorDTO = new FloorDTO();
            int index = i + 1;
            floorDTO.setIndex(index);
            Object localId = floors.get(i).get("localId");
            floorDTO.setLocalId(localId);
            Object localName = floors.get(i).get("localName");
            floorDTO.setLocalName(localName);
            list.add(floorDTO);
        }
        final String sheetNameOne = "楼层";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put("title", exportParams);
        map.put("entity", FloorDTO.class);
        map.put("data", list);
        return map;
    }

    /**
     * 导出空间
     *
     * @param projectId
     * @return
     */
    private Map<String, Object> exportSpaceDTO(String projectId) {
        List<ConstructionMapping> constructionMappings = constructionMappingService.list();
        if (CollectionUtils.isEmpty(constructionMappings)) {
            return null;
        }
        List<SpaceDTO> list = new ArrayList<>();
        for (ConstructionMapping constructionMapping : constructionMappings) {
            List<Map<String, Object>> spaces;
            try {
                spaces = getJsonPageResult(projectId, constructionMapping.getConstructionType(),
                        constructionMapping.getConstructionClassCode());
            } catch (CustomException e) {
                continue;
            }
            for (int i = 0; i < spaces.size(); i++) {
                SpaceDTO spaceDTO = new SpaceDTO();
                int index = i + 1;
                spaceDTO.setIndex(index);
                Object localId = spaces.get(0).get("localId");
                spaceDTO.setLocalId(localId);
                Object localName = spaces.get(0).get("localName");
                spaceDTO.setLocalName(localName);
                spaceDTO.setType(constructionMapping.getName());
                list.add(spaceDTO);
            }
        }
        final String sheetNameOne = "空间";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put("title", exportParams);
        map.put("entity", SpaceDTO.class);
        map.put("data", list);
        return map;
    }

    /**
     * 导出设备
     *
     * @param projectId
     * @return
     */
    private Map<String, Object> exportEquipmentDTO(String projectId) {
        List<Map<String, Object>> equipments;
        try {
            equipments = getJsonPageResult(projectId, "equipment", null);
        } catch (CustomException e) {
            return null;
        }
        List<EquimentDTO> list = new ArrayList<>();
        for (int i = 0; i < equipments.size(); i++) {
            EquimentDTO equimentDTO = new EquimentDTO();
            int index = i + 1;
            equimentDTO.setIndex(index);
            Object classCode = equipments.get(0).get("classCode");
            List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getClassCode, classCode).eq(SystemEquipmentType::getIfTree, 1)
            );
            equimentDTO.setType(CollectionUtils.isEmpty(systemEquipmentTypes) ? null : systemEquipmentTypes.get(0).getName());
            Object localId = equipments.get(0).get("localId");
            equimentDTO.setLocalId(localId);
            Object localName = equipments.get(0).get("localName");
            equimentDTO.setLocalName(localName);
            Object id = equipments.get(0).get("id");
            List<BasicRelation> basicRelations = basicRelationService.list(new LambdaQueryWrapper<BasicRelation>()
                    .eq(BasicRelation::getProjectId, projectId).eq(BasicRelation::getRelCode, RelationModelEnum.SY2EQ)
                    .eq(BasicRelation::getObjTo, id).eq(BasicRelation::getStatus, 0).select(BasicRelation::getObjFrom)
            );
            if (!CollectionUtils.isEmpty(basicRelations)) {
                BasicSystem basicSystem = basicSystemService.getById(basicRelations.get(0).getObjFrom());
                equimentDTO.setSystem(basicSystem.getLocalName());
            }
            list.add(equimentDTO);
        }
        final String sheetNameOne = "设备";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put("title", exportParams);
        map.put("entity", EquimentDTO.class);
        map.put("data", list);
        return map;
    }

    private Map<String, Object> exportSystemDTO(String projectId) {
        List<BasicSystem> basicSystems = basicSystemService.list(new LambdaQueryWrapper<BasicSystem>()
                .eq(BasicSystem::getProjectId, projectId).eq(BasicSystem::getStatus, 0).orderByAsc(BasicSystem::getLocalId));
        if (CollectionUtils.isEmpty(basicSystems)) {
            return null;
        }
        List<SystemDTO> list = new ArrayList<>();
        for (int i = 0; i < basicSystems.size(); i++) {
            SystemDTO systemDTO = new SystemDTO();
            int index = i + 1;
            systemDTO.setIndex(index);
            Object localId = basicSystems.get(i).getLocalId();
            systemDTO.setLocalId(localId);
            Object localName = basicSystems.get(i).getLocalName();
            systemDTO.setLocalName(localName);
            list.add(systemDTO);
        }
        final String sheetNameOne = "系统";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put("title", exportParams);
        map.put("entity", SystemDTO.class);
        map.put("data", list);
        return map;
    }

    /**
     * 获取对象
     *
     * @param projectId
     * @return
     */
    private List<Map<String, Object>> getJsonPageResult(String projectId, String objType, String classCode) {
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", tenantId);
        params.put("objType", objType);
        params.put("classCode", classCode);
        List<Map<String, Object>> spaceList = spaceClientFeignHandler.getSpaceList(params);
        return spaceList;
    }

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
            List<Map<String, String>> list = new ArrayList<>();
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
    public void getSpaceList(List<Map<String, String>> list, String projectId) {
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", tenantId);
        List<Map<String, Object>> data;
        try {
            data = spaceClientFeignHandler.getSpaceList(params);
        } catch (CustomException e) {
            return;
        }
        buildInfos(data, list);
        return;
    }

    /**
     * 解析中台infos
     *
     * @param dataList
     * @param list
     */
    private void buildInfos(List<Map<String, Object>> dataList, List<Map<String, String>> list) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        for (Map<String, Object> data : dataList) {
            String objType = String.valueOf(data.get("objType"));
            String classCode = String.valueOf(data.get("classCode"));
            String maxFloor = String.valueOf(data.get("maxFloor"));
            //如果classCode不为空，则根据对应关系表转换classCode
            if (ObjectUtils.isNotEmpty(classCode) && !"equipment".equals(objType)) {
                List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                        new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionClassCode, classCode));
                if (!CollectionUtils.isEmpty(constructionMappingList)) {
                    final ConstructionMapping constructionMapping = constructionMappingList.get(0);
                    objType = "space";
                    classCode = constructionMapping.getClassCode();
                }
            }
            Map<String, String> map = new HashMap<>();
            final Map<String, String> infos = (Map<String, String>) data.get("infos");
            if (CollectionUtils.isEmpty(infos)) {
                continue;
            }
            for (Map.Entry<String, String> entry : infos.entrySet()) {
                map.put(entry.getKey(), entry.getValue());
            }
            if (ObjectUtils.isNotEmpty(data.get("maxFloor"))) {
                map.put("maxFloor", maxFloor);
            }
            buildBasicObject(map, String.valueOf(data.get("id")), String.valueOf(data.get("jdProjectId")), classCode,
                    objType, String.valueOf(data.get("localId")), String.valueOf(data.get("localName")));
            list.add(map);

        }
    }

    /**
     * 构建系统对象
     *
     * @param list
     * @param projectId
     */
    private void buildSystem(List<Map<String, String>> list, String projectId) {
        final List<BasicSystem> basicSystems = basicSystemService.list(new LambdaQueryWrapper<BasicSystem>()
                .eq(BasicSystem::getProjectId, projectId).eq(BasicSystem::getStatus, 0)
        );
        for (BasicSystem basicSystem : basicSystems) {
            Map<String, String> map = new HashMap<>();
            buildBasicObject(map, basicSystem.getId(), basicSystem.getProjectId(), basicSystem.getClassCode(),
                    "system", basicSystem.getLocalId(), basicSystem.getLocalName());
            list.add(map);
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
    private void buildBasicObject(Map<String, String> map, String id, String projectId, String classCode,
                                  String objectType, String localId, String localName) {
        map.put("id", id);
        map.put("projectId", projectId);
        map.put("classCode", classCode);
        map.put("objType", objectType);
        map.put("localId", localId);
        map.put("localName", localName);
        String objectId = String.valueOf(id);
        List<BasicObjectParamInfoPointDto> basicObjectParamInfoPointDtos =
                infoPointService.getBasicObjectParamInfoPointDto(String.valueOf(projectId), objectId, "");
        if (CollectionUtils.isEmpty(basicObjectParamInfoPointDtos)) {
            return;
        }
        for (BasicObjectParamInfoPointDto basicObjectParamInfoPointDto : basicObjectParamInfoPointDtos) {
            if ("1".equals(basicObjectParamInfoPointDto.getType())) {
                map.put(basicObjectParamInfoPointDto.getCode(), basicObjectParamInfoPointDto.getOutParamId());
            } else if ("2".equals(basicObjectParamInfoPointDto.getType())) {
                map.put(basicObjectParamInfoPointDto.getCode(), objectId + "-" + basicObjectParamInfoPointDto.getGnh());
            }
        }

    }

    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult list(QueryData queryData) {
        queryData.getParams().put("tenantId", tenantId);
        List<Map<String, Object>> data = spaceClientFeignHandler.getSpacePage(queryData);
        List<ObjectInfoPointListVo> list = new ArrayList<>();
        for (Map<String, Object> map : data) {
            ObjectInfoPointListVo objectInfoPointListVo = buildObjectListVo(map, true);
            if (!ObjectUtils.isEmpty(objectInfoPointListVo)) {
                list.add(objectInfoPointListVo);
            }
        }
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("成功");
        jsonPageResult.getResult().setData(list);
        return jsonPageResult;
    }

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
        params.put("tenantId", tenantId);
        params.put("objType", objTypeParam);
        params.put("classCode", classCodeParam);
        params.put("localId", localIdParam);
        params.put("localName", localNameParam);
        List<Map<String, Object>> data = spaceClientFeignHandler.getSpaceList(params);
        List<ObjectInfoPointVo> list = new ArrayList<>();
        for (Map<String, Object> map : data) {
            final String objectId = String.valueOf(map.get("id"));
            final String projectId = String.valueOf(map.get("jdProjectId"));
            final String localId = String.valueOf(map.get("localId"));
            final String localName = String.valueOf(map.get("localName"));
            String classCode = String.valueOf(map.get("classCode"));
            //主对象的从对象infos
            final Map<String, String> infos = (Map<String, String>) map.get("infos");
            //对象基础信息开始
            final String buildingName = infos.get("buildingName");
            final String floorName = infos.get("floorName");
            final String objType = infos.get("objType");
            String className = null;
            if (!"equipment".equals(objType)) {
                List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                        new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionClassCode, classCode));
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
            final List<InfoPointBasicObjectParamDto> infoPointBasicObjectParamDtoList = infoPointService.getInfoPointBasicObjectParamDto(infoPointObjectParamDto);
            if (CollectionUtils.isEmpty(infoPointBasicObjectParamDtoList)) {
                continue;
            }
            for (InfoPointBasicObjectParamDto infoPointBasicObjectParamDto : infoPointBasicObjectParamDtoList) {
                ObjectInfoPointVo objectInfoPointVo = new ObjectInfoPointVo();
                objectInfoPointVo.setBuildingName(buildingName);
                objectInfoPointVo.setId(objectId);
                objectInfoPointVo.setLocalId(localId);
                objectInfoPointVo.setFloorName(floorName);
                objectInfoPointVo.setLocalName(localName);
                objectInfoPointVo.setProjectId(projectId);
                objectInfoPointVo.setInfoPoint(infoPointBasicObjectParamDto);
                objectInfoPointVo.setClassCode(classCode);
                objectInfoPointVo.setClassName(className);
                objectInfoPointVo.setReading(infoPointBasicObjectParamDto.getReading());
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
        List<Map<String, Object>> mapList;
        try {
            mapList = spaceClientFeignHandler.getByIds(id);
        } catch (CustomException e) {
            return null;
        }
        List<ObjectInfoPointListVo> list = new ArrayList<>();
        for (Map<String, Object> obj : mapList) {
            ObjectInfoPointListVo objectInfoPointListVo = buildObjectListVo(obj, false);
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
            objectDto = new ObjectDto();
            if (!flag) {
                return objectDto;
            }
            List<Map<String, Object>> mapList;
            try {
                mapList = spaceClientFeignHandler.getByIds(objectId);
            } catch (Exception e) {
                return null;
            }
            objectDto.setLocalName(String.valueOf(mapList.get(0).get("localName")));
            if (objectId.contains("Eq")) {
                String classCode = String.valueOf(mapList.get(0).get("classCode"));
                final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.getByClassCode(classCode);
                objType = systemEquipmentTypes.size() > 0 ? systemEquipmentTypes.get(0).getName() : classCode;
            } else if (objectId.contains("Sp")) {
                String classCode = String.valueOf(mapList.get(0).get("classCode"));
                final List<ConstructionMapping> constructionMappings = constructionMappingService.list(
                        new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionClassCode, classCode));
                objType = CollectionUtils.isEmpty(constructionMappings) ? null : constructionMappings.get(0).getName();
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
     * @param map
     * @return
     */
    private ObjectInfoPointListVo buildObjectListVo(Map<String, Object> map, boolean flag) {
        ObjectInfoPointListVo objectInfoPointListVo = new ObjectInfoPointListVo();
        //主对象
        String projectId = String.valueOf(map.get("jdProjectId"));
        String id = String.valueOf(map.get("id"));
        String localId = String.valueOf(map.get("localId"));
        String classCode = String.valueOf(map.get("classCode"));
        String objType = String.valueOf(map.get("objType"));
        String localName = String.valueOf(map.get("localName"));
        //对象基础信息开始
        objectInfoPointListVo.setId(id);
        objectInfoPointListVo.setLocalId(localId);
        objectInfoPointListVo.setLocalName(localName);
        objectInfoPointListVo.setProjectId(projectId);
        objectInfoPointListVo.setClassCode(classCode);
        //主对象的从对象infos
        final Map<String, String> infos = (Map<String, String>) map.get("infos");

        objectInfoPointListVo.setBuildingName(infos.get("buildingName"));
        objectInfoPointListVo.setFloorName(infos.get("floorName"));
        if (!StringUtils.isEmpty(classCode) && !"equipment".equals(objType)) {
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionClassCode, classCode));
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
                objectInfoPointListVo.getId(), objectInfoPointListVo.getLocalName(), objectInfoPointListVo.getClassCode(), flag));
        return objectInfoPointListVo;
    }

    /**
     * 同步设备台账到大数据中心
     */
    public void syncLedger() {
        List<Map<String, Object>> data = spaceClientFeignHandler.getJdProjectList();
        for (int i = 0; i < data.size(); i++) {
            Map<String, Object> map = data.get(i);
            String projectId = String.valueOf(map.get("jdProjectId"));
            String leaseProjectId = String.valueOf(map.get("leaseProjectId"));
            //同步设备台账
            syncEquipmentLedgerByProjectId(projectId, leaseProjectId);
            //同步系统级设备台账
            syncSystemLedgerByProjectId(projectId, leaseProjectId);
        }

    }

    /**
     * 根据广场id同步设备台账
     *
     * @param projectId
     * @param leaseProjectId
     */
    public void syncEquipmentLedgerByProjectId(String projectId, String leaseProjectId) {
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", tenantId);
        params.put("objType", "equipment");
        List<Map<String, Object>> data;
        try {
            data = spaceClientFeignHandler.getSpaceList(params);
        } catch (CustomException e) {
            return;
        }
        //遍历发送设备数据
        for (int i = 0; i < data.size(); i++) {
            Map<String, Object> map = data.get(i);
            sendMsg(projectId, leaseProjectId, String.valueOf(map.get("classCode")), String.valueOf(map.get("id")),
                    String.valueOf(map.get("localName")));
        }
    }

    /**
     * 根据广场id同步系统台账
     *
     * @param projectId
     * @param leaseProjectId
     */
    public void syncSystemLedgerByProjectId(String projectId, String leaseProjectId) {
        //获取系统数据
        BasicSystem basicSystemParam = new BasicSystem();
        basicSystemParam.setProjectId(projectId);
        basicSystemParam.setStatus(0);
        List<BasicSystem> basicSystems = basicSystemService.list(new LambdaQueryWrapper<BasicSystem>().setEntity(basicSystemParam));
        if (CollectionUtils.isEmpty(basicSystems)) {
            return;
        }
        //遍历发送系统数据
        for (int i = 0; i < basicSystems.size(); i++) {
            final BasicSystem basicSystem = basicSystems.get(i);
            sendMsg(projectId, leaseProjectId, basicSystem.getClassCode(), basicSystem.getId(), basicSystem.getLocalName());
        }
    }

    /**
     * 发送kafka
     *
     * @param projectId
     * @param leaseProjectId
     * @param classCode
     * @param objectId
     * @param localName
     */
    private void sendMsg(String projectId, String leaseProjectId, String classCode, String objectId, String localName) {
        List<XkzxClassCodeDto> xkzxClassCodeDtos = systemEquipmentTypeService.queryXkzxClassCodeDto(classCode);
        if (CollectionUtils.isEmpty(xkzxClassCodeDtos)) {
            log.error("推送DMP设备台账失败，系统设备类型为空。对象id为：{}", objectId);
            return;
        }
        String syClassCode = xkzxClassCodeDtos.get(0).getSyClassCode();
        String eqClassCode = xkzxClassCodeDtos.get(0).getEqClassCode();
        if (ObjectUtils.isEmpty(syClassCode) || ObjectUtils.isEmpty(eqClassCode)) {
            log.error("推送DMP设备台账失败，系统设备类型信科中心编码为空,跳过。对象id为：{},信科系统编码:{},信科设备编码:{}", objectId, syClassCode, eqClassCode);
            return;
        }
        List<BasicObjectParamInfoPointDto> objectParamInfoPointDtos = infoPointService
                .getBasicObjectParamInfoPointDto(projectId, objectId, "huiyunzongbumingcheng");
        String mountSite = CollectionUtils.isEmpty(objectParamInfoPointDtos) ? null : objectParamInfoPointDtos.get(0).getOutParamId();
        final MessageModelDto messageModelDto = fromModel(mountSite, leaseProjectId, syClassCode,
                eqClassCode, buildBatchNo(projectId), objectId, localName);
        TypeUtils.compatibleWithJavaBean = true;
        String str = JSONObject.toJSONStringWithDateFormat(messageModelDto, "yyyy-MM-dd HH:mm:ss", SerializerFeature.WriteMapNullValue);
        log.info("推送DMP设备台账数据为：{}", str);
        // 消息消费响应信息返回到响应队列，等待进一步处理
        ListenableFuture<SendResult<String, String>> future = xkzxdmpKafkaTemplate.send(topic, str);
        // 异步回调，确认响应信息生产是否成功
        future.addCallback(okResult -> log.info("推送DMP设备台账成功，offset:{} ", okResult.getRecordMetadata().offset()),
                failResult -> log.error("推送DMP设备台账失败:{} ", failResult.getMessage()));
    }

    /**
     * 转换推送大数据中心实体
     *
     * @param mountSite    设备名称 localName
     * @param projectCode  广场编码 jdProjectId转换
     * @param systemCode   子系统编码 classCode反向查找-映射
     * @param batchNo      批次号 生成
     * @param deviceType   设备类型编码 classCode映射
     * @param objectId     对象id
     * @param deviceCnName 设备中文名称（带楼层） localName
     * @return
     */
    private MessageModelDto fromModel(String mountSite, String projectCode, String systemCode,
                                      String deviceType, int batchNo, String objectId, String deviceCnName) {
        MessageModelDto entity = new MessageModelDto();
        entity.setMountSite(mountSite);
        entity.setBuildingCode(projectCode);
        entity.setSystemCode(systemCode);
        entity.setDeviceType(deviceType);
        entity.setBatchNo(batchNo);
        entity.setOperationTime(new Date());
        entity.setDeviceUID(objectId);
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
