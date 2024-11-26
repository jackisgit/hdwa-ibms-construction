package com.hdwa.constructionJidian.core.service;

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
import com.hdwa.constructionJidian.Exception.CustomException;
import com.hdwa.constructionJidian.constants.Constant;
import com.hdwa.constructionJidian.constants.RelationModelEnum;
import com.hdwa.constructionJidian.core.dto.*;
import com.hdwa.constructionJidian.core.dto.ledger.*;
import com.hdwa.constructionJidian.core.entity.BasicRelation;
import com.hdwa.constructionJidian.core.entity.BasicSystem;
import com.hdwa.constructionJidian.core.entity.ConstructionMapping;
import com.hdwa.constructionJidian.core.entity.SystemEquipmentType;
import com.hdwa.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.hdwa.constructionJidian.core.util.CommonUtil;
import com.hdwa.constructionJidian.core.util.FileUtil;
import com.hdwa.constructionJidian.core.vo.ObjectInfoPointListVo;
import com.hdwa.constructionJidian.core.vo.ObjectInfoPointVo;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.core.entity.DmpInParam;
import com.redxun.core.feign.DmpFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.util.concurrent.ListenableFuture;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * [中台对象实例表]业务服务类
 */
@Slf4j
@Service
public class MpObjectServiceImpl {

    @Value("${wzt.tenantId}")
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
    @Resource(name = "xkzxdmpCloudKafkaTemplate")
    private KafkaTemplate<String, String> xkzxdmpCloudKafkaTemplate;
    @Resource
    private DmpFeignClient dmpFeignClient;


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
        Map<String, Object> exportProjectDTO = exportProjectDTO(projectId);
        if (!ObjectUtils.isEmpty(exportProjectDTO)) {
            sheetsList.add(exportProjectDTO);
        }
        Map<String, Object> exportBuildingDTO = exportBuildingDTO(projectId);
        if (!ObjectUtils.isEmpty(exportBuildingDTO)) {
            sheetsList.add(exportBuildingDTO);
        }
        Map<String, Object> exportFloorDTO = exportFloorDTO(projectId);
        if (!ObjectUtils.isEmpty(exportFloorDTO)) {
            sheetsList.add(exportFloorDTO);
        }
        Map<String, Object> exportSpaceDTO = exportSpaceDTO(projectId);
        if (!ObjectUtils.isEmpty(exportSpaceDTO)) {
            sheetsList.add(exportSpaceDTO);
        }
        Map<String, Object> exportSystemDTO = exportSystemDTO(projectId);
        if (!ObjectUtils.isEmpty(exportSystemDTO)) {
            sheetsList.add(exportSystemDTO);
        }
        Map<String, Object> exportEquipmentDTO = exportEquipmentDTO(projectId);
        if (!ObjectUtils.isEmpty(exportEquipmentDTO)) {
            sheetsList.add(exportEquipmentDTO);
        }
        //导出操作
        FileUtil.exportExcel(sheetsList, "台账数据--" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".xlsx", response);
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
        List<Map<String, Object>> data;
        try {
            data = spaceClientFeignHandler.getObjectByJdProjectIdList(projectIds);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return null;
        }
        String jsonString = JSONObject.toJSONString(data);
        List<ProjectDTO> list = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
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
            Object maxFloor = JSONPath.read(jsonString, "$[" + i + "].totalFloorNum");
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
        map.put(Constant.TITLE, exportParams);
        map.put(Constant.ENTITY, ProjectDTO.class);
        map.put(Constant.DATA, list);
        return map;
    }

    /**
     * 导出建筑
     *
     * @param projectId
     * @return
     */
    private Map<String, Object> exportBuildingDTO(String projectId) {
        List<Map<String, Object>> buildings;
        try {
            buildings = getObjectList(projectId, Constant.BUILDING, null, false);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return null;
        }
        List<BuildingDTO> list = new ArrayList<>();
        for (int i = 0; i < buildings.size(); i++) {
            BuildingDTO buildingDTO = new BuildingDTO();
            int index = i + 1;
            buildingDTO.setIndex(index);
            Object localId = buildings.get(i).get(Constant.LOCAL_ID);
            buildingDTO.setLocalId(localId);
            Object localName = buildings.get(i).get(Constant.LOCAL_NAME);
            buildingDTO.setLocalName(localName);
            list.add(buildingDTO);
        }
        final String sheetNameOne = "建筑";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put(Constant.TITLE, exportParams);
        map.put(Constant.ENTITY, BuildingDTO.class);
        map.put(Constant.DATA, list);
        return map;
    }

    /**
     * 导出楼层
     *
     * @param projectId
     * @return
     */
    private Map<String, Object> exportFloorDTO(String projectId) {
        List<Map<String, Object>> floors;
        try {
            floors = getObjectList(projectId, Constant.FLOOR, null, false);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return null;
        }
        List<FloorDTO> list = new ArrayList<>();
        for (int i = 0; i < floors.size(); i++) {
            FloorDTO floorDTO = new FloorDTO();
            int index = i + 1;
            floorDTO.setIndex(index);
            Object localId = floors.get(i).get(Constant.LOCAL_ID);
            floorDTO.setLocalId(localId);
            Object localName = floors.get(i).get(Constant.LOCAL_NAME);
            floorDTO.setLocalName(localName);
            list.add(floorDTO);
        }
        final String sheetNameOne = "楼层";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put(Constant.TITLE, exportParams);
        map.put(Constant.ENTITY, FloorDTO.class);
        map.put(Constant.DATA, list);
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
        StringBuilder objType = new StringBuilder();
        StringBuilder classCode = new StringBuilder();
        for (ConstructionMapping constructionMapping : constructionMappings) {
            if (!objType.toString().contains(constructionMapping.getConstructionType())) {
                objType.append(constructionMapping.getConstructionType() + ",");
            }
            if (!classCode.toString().contains(constructionMapping.getConstructionClassCode())) {
                classCode.append(constructionMapping.getConstructionClassCode() + ",");
            }
        }
        List<SpaceDTO> list = new ArrayList<>();
        List<Map<String, Object>> spaces;
        try {
            spaces = getObjectList(projectId, objType.toString(), classCode.toString(), true);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return null;
        }
        for (int i = 0; i < spaces.size(); i++) {
            SpaceDTO spaceDTO = new SpaceDTO();
            int index = i + 1;
            spaceDTO.setIndex(index);
            Object localId = spaces.get(i).get(Constant.LOCAL_ID);
            spaceDTO.setLocalId(localId);
            Object localName = spaces.get(i).get(Constant.LOCAL_NAME);
            String constructionObjType = String.valueOf(spaces.get(i).get(Constant.OBJ_TYPE));
            String constructionClassCode = String.valueOf(spaces.get(i).get(Constant.CLASS_CODE));
            spaceDTO.setLocalName(localName);
            ConstructionMapping constructionMapping = getConstructionMapping(constructionMappings, constructionObjType, constructionClassCode);
            spaceDTO.setType(ObjectUtils.isNotEmpty(constructionMapping) ? constructionMapping.getName() : null);
            list.add(spaceDTO);
        }
        final String sheetNameOne = "空间";
        Map<String, Object> map = Maps.newHashMap();
        final ExportParams exportParams = new ExportParams(null, sheetNameOne, ExcelType.XSSF);
        // 以下3个参数为API中写死的参数名 分别是sheet配置/导出类（注解定义）/数据集
        map.put(Constant.TITLE, exportParams);
        map.put(Constant.ENTITY, SpaceDTO.class);
        map.put(Constant.DATA, list);
        return map;
    }

    /**
     * 通过类型和编码从数据库中获取映射的名称
     *
     * @param constructionMappings
     * @param constructionType
     * @param constructionClassCode
     * @return
     */
    private ConstructionMapping getConstructionMapping(List<ConstructionMapping> constructionMappings, String constructionType, String constructionClassCode) {
        if (CollectionUtils.isEmpty(constructionMappings)) {
            return null;
        }
        for (ConstructionMapping constructionMapping : constructionMappings) {
            if (constructionType.equalsIgnoreCase(constructionMapping.getConstructionType()) &&
                    constructionClassCode.equalsIgnoreCase(constructionMapping.getConstructionClassCode())) {
                return constructionMapping;
            }
        }
        return null;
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
            equipments = getObjectList(projectId, Constant.EQUIPMENT, null, true);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return null;
        }
        List<EquimentDTO> list = new ArrayList<>();
        for (int i = 0; i < equipments.size(); i++) {
            EquimentDTO equimentDTO = new EquimentDTO();
            int index = i + 1;
            equimentDTO.setIndex(index);
            Object classCode = equipments.get(i).get(Constant.CLASS_CODE);
            List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getClassCode, classCode).eq(SystemEquipmentType::getIfTree, 1)
            );
            equimentDTO.setType(CollectionUtils.isEmpty(systemEquipmentTypes) ? null : systemEquipmentTypes.get(0).getName());
            Object localId = equipments.get(i).get(Constant.LOCAL_ID);
            equimentDTO.setLocalId(localId);
            Object localName = equipments.get(i).get(Constant.LOCAL_NAME);
            equimentDTO.setLocalName(localName);
            Object id = equipments.get(i).get(Constant.ID);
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
        map.put(Constant.TITLE, exportParams);
        map.put(Constant.ENTITY, EquimentDTO.class);
        map.put(Constant.DATA, list);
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
        map.put(Constant.TITLE, exportParams);
        map.put(Constant.ENTITY, SystemDTO.class);
        map.put(Constant.DATA, list);
        return map;
    }

    /**
     * 获取对象
     *
     * @param projectId
     * @return
     */
    private List<Map<String, Object>> getObjectList(String projectId, String objType, String classCode, Boolean belongSystem) {
        Map<String, String> params = new HashMap<>();
        params.put(Constant.JD_PROJECT_ID, projectId);
        params.put(Constant.TENANT_ID, tenantId);
        params.put(Constant.OBJ_TYPE, objType);
        if (!StringUtils.isEmpty(classCode)) {
            params.put(Constant.CLASS_CODE, classCode);
        }
        if (belongSystem) {
            params.put(Constant.BELONG_SYSTEM, Constant.JIDIAN);
        }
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
        JsonResult jsonResult = JsonResult.Success("成功!");
        List<Map<String, String>> list = new ArrayList<>();
        //从中台查询项目、楼座（建筑）、楼层、空间、设备
        getSpaceList(list, projectId);
        //从项目构建-机电查询系统
        buildSystem(list, projectId);
        jsonResult.setData(list);
        return jsonResult;
    }

    /**
     * 查询中台数据
     *
     * @param list
     * @param projectId
     */
    public void getSpaceList(List<Map<String, String>> list, String projectId) {
        List<String> objTypes = Arrays.asList(Constant.PROJECT, Constant.BUILDING, Constant.FLOOR, Constant.EQUIPMENT);
        for (String objType : objTypes) {
            List<Map<String, Object>> objList;
            try {
                boolean belongSystem = false;
                if (Constant.EQUIPMENT.equals(objType)) {
                    belongSystem = true;
                }
                objList = getObjectList(projectId, objType, null, belongSystem);
            } catch (CustomException e) {
                log.error("数据异常", e);
                continue;
            }
            buildInfos(objList, list);
        }
        //空间
        StringBuilder objType = new StringBuilder();
        StringBuilder classCode = new StringBuilder();
        List<ConstructionMapping> constructionMappings = constructionMappingService.list();
        if (!CollectionUtils.isEmpty(constructionMappings)) {
            for (ConstructionMapping constructionMapping : constructionMappings) {
                if (!objType.toString().contains(constructionMapping.getConstructionType())) {
                    objType.append(constructionMapping.getConstructionType() + ",");
                }
                if (!classCode.toString().contains(constructionMapping.getConstructionClassCode())) {
                    classCode.append(constructionMapping.getConstructionClassCode() + ",");
                }
            }
        }
        List<Map<String, Object>> spaceList;
        try {
            spaceList = getObjectList(projectId, objType.toString(), classCode.toString(), true);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return;
        }
        buildInfos(spaceList, list);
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
        List<String> objTypes = Arrays.asList(Constant.PROJECT, Constant.BUILDING, Constant.FLOOR, Constant.EQUIPMENT);
        for (Map<String, Object> data : dataList) {
            String objType = String.valueOf(data.get(Constant.OBJ_TYPE));
            String classCode = String.valueOf(data.get(Constant.CLASS_CODE));
            String maxFloor = String.valueOf(data.get(Constant.TOTAL_FLOOR_NUM));
            //如果对象类型不为项目、建筑、楼层、设备为空间且对象编码不为空则要转换空间类型和空间编码
            if (!objTypes.contains(objType) && ObjectUtils.isNotEmpty(classCode)) {
                List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                        new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionType, objType)
                                .eq(ConstructionMapping::getConstructionClassCode, classCode));
                if (!CollectionUtils.isEmpty(constructionMappingList)) {
                    final ConstructionMapping constructionMapping = constructionMappingList.get(0);
                    objType = Constant.SPACE;
                    classCode = constructionMapping.getClassCode();
                }
            }
            Map<String, String> map = new HashMap<>();
            final Map<String, String> infos = (Map<String, String>) data.get(Constant.INFOS);
            if (!CollectionUtils.isEmpty(infos)) {
                for (Map.Entry<String, String> entry : infos.entrySet()) {
                    map.put(entry.getKey(), entry.getValue());
                }
            }
            if (!StringUtils.isEmpty(maxFloor)) {
                map.put(Constant.MAX_FLOOR, maxFloor);
            }
            buildBasicObject(map, String.valueOf(data.get(Constant.ID)), String.valueOf(data.get(Constant.JD_PROJECT_ID)), classCode,
                    objType, String.valueOf(data.get(Constant.LOCAL_ID)), String.valueOf(data.get(Constant.LOCAL_NAME)));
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
                    Constant.SYSTEM, basicSystem.getLocalId(), basicSystem.getLocalName());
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
        map.put(Constant.ID, id);
        map.put(Constant.PROJECT_ID, projectId);
        map.put(Constant.CLASS_CODE, classCode);
        map.put(Constant.OBJ_TYPE, objectType);
        map.put(Constant.LOCAL_ID, localId);
        map.put(Constant.LOCAL_NAME, localName);
        String objectId = String.valueOf(id);
        List<BasicObjectParamInfoPointDto> basicObjectParamInfoPointDtos =
                infoPointService.getBasicObjectParamInfoPointDto(projectId, objectId, "");
        if (CollectionUtils.isEmpty(basicObjectParamInfoPointDtos)) {
            return;
        }
        for (BasicObjectParamInfoPointDto basicObjectParamInfoPointDto : basicObjectParamInfoPointDtos) {
            try {
                if ("1".equals(basicObjectParamInfoPointDto.getType())) {
                    map.put(basicObjectParamInfoPointDto.getCode(), basicObjectParamInfoPointDto.getOutParamId());
                } else if ("2".equals(basicObjectParamInfoPointDto.getType())) {
                    map.put(basicObjectParamInfoPointDto.getCode(), objectId + "-" + basicObjectParamInfoPointDto.getGnh());
                }
            } catch (Exception e) {
                log.error("构建对象基础信息失败,项目id为:{},对象id为:{},数据为:{}", projectId, objectId, JSONObject.toJSONString(basicObjectParamInfoPointDto));
            }
        }

    }

    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult list(QueryData queryData) {
        queryData.getParams().put(Constant.TENANT_ID, tenantId);
        JsonPageResult jsonPageResult = spaceClientFeignHandler.getSpacePage(queryData);
        if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
            return jsonPageResult;
        }
        List<Map<String, Object>> data = (List<Map<String, Object>>) jsonPageResult.getResult().getData();
        List<ObjectInfoPointListVo> list = new ArrayList<>();
        for (Map<String, Object> map : data) {
            ObjectInfoPointListVo objectInfoPointListVo = buildObjectListVo(map, true);
            if (!ObjectUtils.isEmpty(objectInfoPointListVo)) {
                list.add(objectInfoPointListVo);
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
    public JsonPageResult listSwitchViews(QueryData queryData, String collectorCode, String infoPointCode, String infoPointName) {
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("成功");
        final Map<String, String> queryDataParams = queryData.getParams();
        String jdProjectIdParam = queryDataParams.get(Constant.JD_PROJECT_ID);
        String objTypeParam = queryDataParams.get(Constant.OBJ_TYPE);
        String classCodeParam = queryDataParams.get(Constant.CLASS_CODE);
        String localIdParam = queryDataParams.get(Constant.LOCAL_ID);
        String localNameParam = queryDataParams.get(Constant.LOCAL_NAME);
        String belongSystem = queryDataParams.get(Constant.BELONG_SYSTEM);
        final Integer pageNo = queryData.getPageNo();
        final Integer pageSize = queryData.getPageSize();
        Map<String, String> params = new HashMap<>();
        params.put(Constant.JD_PROJECT_ID, jdProjectIdParam);
        params.put(Constant.TENANT_ID, tenantId);
        params.put(Constant.OBJ_TYPE, objTypeParam);
        params.put(Constant.CLASS_CODE, classCodeParam);
        params.put(Constant.LOCAL_ID, localIdParam);
        params.put(Constant.LOCAL_NAME, localNameParam);
        params.put(Constant.BELONG_SYSTEM, belongSystem);
        List<Map<String, Object>> data;
        try {
            data = spaceClientFeignHandler.getSpaceList(params);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return jsonPageResult;
        }
        List<ObjectInfoPointVo> list = new ArrayList<>();
        for (Map<String, Object> map : data) {
            final String objectId = String.valueOf(map.get(Constant.ID));
            final String projectId = String.valueOf(map.get(Constant.JD_PROJECT_ID));
            final String localId = String.valueOf(map.get(Constant.LOCAL_ID));
            final String localName = String.valueOf(map.get(Constant.LOCAL_NAME));
            String classCode = String.valueOf(map.get(Constant.CLASS_CODE));
            final String objType = String.valueOf(map.get(Constant.OBJ_TYPE));
            //主对象的从对象infos
            final Map<String, String> infos = (Map<String, String>) map.get(Constant.INFOS);
            //对象基础信息开始
            final String buildingName = infos.get(Constant.BUILDING_NAME);
            final String floorName = infos.get(Constant.FLOOR_NAME);
            String className = null;
            if (!Constant.EQUIPMENT.equals(objType)) {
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
        jsonPageResult.setResult(CommonUtil.page(list, pageNo, pageSize));
        return jsonPageResult;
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
            log.error("数据异常", e);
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
    public ObjectDto buildObjectDto(String projectId, String objectId, boolean flag) {
        String objType = null;
        ObjectDto objectDto;
        if (objectId.contains(Constant.SY)) {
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

            //先去dmp查询数据
            Map<String, Object> object = new LinkedHashMap<>();
            try {
                DmpInParam dmpInParam = new DmpInParam();
                dmpInParam.setProjectId(projectId);
                dmpInParam.setId(objectId);
                object = (LinkedHashMap<String, Object>) dmpFeignClient.getObjectDataByIdFeign(dmpInParam).getData();
            } catch (Exception e) {
                log.error("查询DMP数据出现异常", e);
            }

            if (object == null || object.size() == 0) {
                log.error("未查询到DMP数据id：" + objectId);
                return null;
            }
            objectDto.setLocalName(String.valueOf(object.get(Constant.LOCAL_NAME)));
            if (objectId.toUpperCase().contains(Constant.EQ.toUpperCase())) {
                String classCode = String.valueOf(object.get(Constant.CLASS_CODE));
                final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.getByClassCode(classCode);
                objType = systemEquipmentTypes.size() > 0 ? systemEquipmentTypes.get(0).getName() : classCode;
            } else if (objectId.toUpperCase().contains(Constant.SP.toUpperCase())) {
                String constructionClassCode = String.valueOf(object.get(Constant.CLASS_CODE));
                String constructionObjType = String.valueOf(object.get(Constant.OBJ_TYPE));
                final List<ConstructionMapping> constructionMappings = constructionMappingService.list(new LambdaQueryWrapper<ConstructionMapping>()
                        .eq(ConstructionMapping::getConstructionType, constructionObjType)
                        .eq(ConstructionMapping::getConstructionClassCode, constructionClassCode));
                objType = CollectionUtils.isEmpty(constructionMappings) ? null : constructionMappings.get(0).getName();
            } else if (objectId.toUpperCase().contains(Constant.FL.toUpperCase())) {
                objType = "楼层";
            } else if (objectId.toUpperCase().contains(Constant.BD.toUpperCase())) {
                objType = "建筑";
            } else if (objectId.toUpperCase().contains(Constant.PJ.toUpperCase())) {
                objType = "项目";
            }
        }
        objectDto.setObjType(objType);
        return objectDto;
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
        if (objectId.contains(Constant.SY)) {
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
            } catch (CustomException e) {
                log.error("数据异常", e);
                return null;
            }
            objectDto.setLocalName(String.valueOf(mapList.get(0).get(Constant.LOCAL_NAME)));
            if (objectId.toUpperCase().contains(Constant.EQ.toUpperCase())) {
                String classCode = String.valueOf(mapList.get(0).get(Constant.CLASS_CODE));
                final List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.getByClassCode(classCode);
                objType = systemEquipmentTypes.size() > 0 ? systemEquipmentTypes.get(0).getName() : classCode;
            } else if (objectId.toUpperCase().contains(Constant.SP.toUpperCase())) {
                String constructionClassCode = String.valueOf(mapList.get(0).get(Constant.CLASS_CODE));
                String constructionObjType = String.valueOf(mapList.get(0).get(Constant.OBJ_TYPE));
                final List<ConstructionMapping> constructionMappings = constructionMappingService.list(new LambdaQueryWrapper<ConstructionMapping>()
                        .eq(ConstructionMapping::getConstructionType, constructionObjType)
                        .eq(ConstructionMapping::getConstructionClassCode, constructionClassCode));
                objType = CollectionUtils.isEmpty(constructionMappings) ? null : constructionMappings.get(0).getName();
            } else if (objectId.toUpperCase().contains(Constant.FL.toUpperCase())) {
                objType = "楼层";
            } else if (objectId.toUpperCase().contains(Constant.BD.toUpperCase())) {
                objType = "建筑";
            } else if (objectId.toUpperCase().contains(Constant.PJ.toUpperCase())) {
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
        String projectId = String.valueOf(map.get(Constant.JD_PROJECT_ID));
        String id = String.valueOf(map.get(Constant.ID));
        String localId = String.valueOf(map.get(Constant.LOCAL_ID));
        String classCode = String.valueOf(map.get(Constant.CLASS_CODE));
        String objType = String.valueOf(map.get(Constant.OBJ_TYPE));
        String localName = String.valueOf(map.get(Constant.LOCAL_NAME));
        //对象基础信息开始
        objectInfoPointListVo.setId(id);
        objectInfoPointListVo.setLocalId(localId);
        objectInfoPointListVo.setLocalName(localName);
        objectInfoPointListVo.setProjectId(projectId);
        objectInfoPointListVo.setClassCode(classCode);
        //主对象的从对象infos
        final Map<String, String> infos = (Map<String, String>) map.get(Constant.INFOS);

        objectInfoPointListVo.setBuildingName(infos.get(Constant.BUILDING_NAME));
        objectInfoPointListVo.setFloorName(infos.get(Constant.FLOOR_NAME));
        if (!StringUtils.isEmpty(classCode) && !Constant.EQUIPMENT.equals(objType)) {
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(new LambdaQueryWrapper<ConstructionMapping>()
                    .eq(ConstructionMapping::getConstructionType, objType)
                    .eq(ConstructionMapping::getConstructionClassCode, classCode));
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
        if (Constant.EQUIPMENT.equals(objType)) {
            List<SystemDto> systemDtos = basicRelationService.getSystemDtoByObjectId(projectId, id);
            if (!CollectionUtils.isEmpty(systemDtos)) {
                objectInfoPointListVo.setSystemName(systemDtos.get(0).getLocalName());
            }
        }
        //对象基础信息结束
        objectInfoPointListVo.setInfoPoint(basicObjectParamService.buildParamOrInfoPoint(projectId,
                objectInfoPointListVo.getId(), objectInfoPointListVo.getLocalName(), objectInfoPointListVo.getClassCode(), flag));
        return objectInfoPointListVo;
    }

    @Async("taskExecutor")
    public Future<String> toBigData(Map<String, Object> map) {
        String projectId = String.valueOf(map.get(Constant.JD_PROJECT_ID));
        log.info("同步广场:{}开始", projectId);
        String leaseProjectId = String.valueOf(map.get(Constant.LEASE_PROJECT_ID));
        //同步设备台账
        syncEquipmentLedgerByProjectId(projectId, leaseProjectId);
        //同步系统级设备台账
        syncSystemLedgerByProjectId(projectId, leaseProjectId);
        log.info("同步广场:{}结束", projectId);
        return new AsyncResult(projectId);
    }

    /**
     * 根据广场id同步设备台账
     *
     * @param projectId
     * @param leaseProjectId
     */
    private void syncEquipmentLedgerByProjectId(String projectId, String leaseProjectId) {
        Map<String, String> params = new HashMap<>();
        params.put(Constant.JD_PROJECT_ID, projectId);
        params.put(Constant.TENANT_ID, tenantId);
        params.put(Constant.OBJ_TYPE, Constant.EQUIPMENT);
        params.put(Constant.BELONG_SYSTEM, Constant.JIDIAN);
        List<Map<String, Object>> data;
        try {
            data = spaceClientFeignHandler.getSpaceList(params);
        } catch (CustomException e) {
            log.error("数据异常：{}", e.getMessage());
            return;
        }
        //遍历发送设备数据
        for (Map<String, Object> map : data) {
            sendMsg(projectId, leaseProjectId, String.valueOf(map.get(Constant.CLASS_CODE)), String.valueOf(map.get(Constant.ID)),
                    String.valueOf(map.get(Constant.LOCAL_NAME)));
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
            log.info("推送DMP设备台账失败，系统设备类型为空。对象id为：{}", objectId);
            return;
        }
        String syClassCode = xkzxClassCodeDtos.get(0).getSyClassCode();
        String eqClassCode = xkzxClassCodeDtos.get(0).getEqClassCode();
        if (ObjectUtils.isEmpty(syClassCode) || ObjectUtils.isEmpty(eqClassCode)) {
            log.info("推送DMP设备台账失败，系统设备类型信科中心编码为空,跳过。对象id为：{},信科系统编码:{},信科设备编码:{}", objectId, syClassCode, eqClassCode);
            return;
        }
        List<BasicObjectParamInfoPointDto> objectParamInfoPointDtos = infoPointService
                .getBasicObjectParamInfoPointDto(projectId, objectId, Constant.HUI_YUN_ZONG_BU_MING_CHENG);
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

        ListenableFuture<SendResult<String, String>> future2 = xkzxdmpCloudKafkaTemplate.send(topic, str);
        // 异步回调，确认响应信息生产是否成功
        future2.addCallback(okResult -> log.info("推送DMP-cloud设备台账成功，offset:{} ", okResult.getRecordMetadata().offset()),
                failResult -> log.error("推送DMP-cloud设备台账失败:{} ", failResult.getMessage()));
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
        String result = (String) redisTemplate.opsForValue().get(Constant.EQUIPMENT_UNIQUE_NO_DAY_1);
        if (StringUtils.isEmpty(result)) {
            redisTemplate.opsForValue().set(Constant.EQUIPMENT_UNIQUE_NO_DAY_1, DateUtil.format(new Date(), "yyyy-MM-dd"));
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
