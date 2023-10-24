package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.constants.RelationModelEnum;
import com.redxun.constructionJidian.core.dto.DataSourceDto;
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.dto.InfoPointObjectParamDto;
import com.redxun.constructionJidian.core.dto.ParamDto;
import com.redxun.constructionJidian.core.entity.*;
import com.redxun.constructionJidian.core.mapper.BasicObjectParamMapper;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.core.entity.ProjectDeviceDto;
import com.redxun.core.entity.ProjectPointDto;
import com.redxun.core.feign.DatacenterFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [对象点位（系统、空间、设备）]业务服务类
 *
 * @author 孙率众
 */
@Slf4j
@Service
public class BasicObjectParamServiceImpl extends SuperServiceImpl<BasicObjectParamMapper, BasicObjectParam> implements BaseService<BasicObjectParam> {

    @Resource
    private BasicObjectParamMapper basicObjectParamMapper;

    @Resource
    private InfoPointServiceImpl infoPointService;

    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Resource
    private CollectorServiceImpl collectorService;

    @Resource
    private BasicSystemServiceImpl basicSystemService;

    @Resource
    private SpaceClient spaceClient;

    @Resource(name = "iepcKafkaTemplate")
    private KafkaTemplate<String, String> iepcKafkaTemplate;

    @Resource
    private ConstructionMappingServiceImpl constructionMappingService;

    @Resource
    private BasicRelationServiceImpl basicRelationService;

    @Resource
    private DatacenterFeignClient datacenterFeignClient;

    @Override
    public BaseDao<BasicObjectParam> getRepository() {
        return basicObjectParamMapper;
    }

    /**
     * 逐层获取采集器编码
     *
     * @param basicObjectParam
     * @return
     */
    public String getCollectorCodeLayer(BasicObjectParam basicObjectParam) {
        //如果自身的collectorCode不为空则取自身的
        if (StringUtils.isNotBlank(basicObjectParam.getCollectorCode())) {
            return basicObjectParam.getCollectorCode();
        }
        String systemId = basicObjectParam.getObjectId();
        if (!basicObjectParam.getObjectId().startsWith("Sy")) {
            final JsonResult jsonResult = spaceClient.getByIds(basicObjectParam.getObjectId());
            if (!jsonResult.getSuccess()) {
                log.error("调用中台接口失败");
                return null;
            }
            if (ObjectUtils.isEmpty(jsonResult.getData())) {
                log.error("调用中台接口结果为空");
                return null;
            }
            List<Map<String, String>> mapList = (List<Map<String, String>>) jsonResult.getData();
            String classCode = mapList.get(0).get("classCode");
            final String equipmentCollectorCode = getCollectorCodeByClassCodeAndSystemId(classCode, basicObjectParam.getObjectId());
            if (!StringUtils.isEmpty(equipmentCollectorCode)) {
                return equipmentCollectorCode;
            }
            final List<BasicRelation> basicRelations = basicRelationService.list(new LambdaQueryWrapper<BasicRelation>()
                    .eq(BasicRelation::getRelCode, RelationModelEnum.SY2EQ).eq(BasicRelation::getObjTo, basicObjectParam.getObjectId())
                    .eq(BasicRelation::getStatus, 0));
            //如果系统下设备为空则返回
            if (CollectionUtils.isEmpty(basicRelations)) {
                return null;
            }
            //获取系统id然后获取系统采集器
            systemId = basicRelations.get(0).getObjFrom();
        }
        final BasicSystem basicSystem = basicSystemService.getById(systemId);
        final String systemCollectorCode = getCollectorCodeByClassCodeAndSystemId(basicSystem.getClassCode(), systemId);
        return systemCollectorCode;
    }

    /**
     * 通过classCode和systemId获取采集器编号
     *
     * @param classCode
     * @param objectId
     * @return
     */
    private String getCollectorCodeByClassCodeAndSystemId(String classCode, String objectId) {
        final List<InfoPoint> infoPoints = infoPointService.list(new LambdaQueryWrapper<InfoPoint>().eq(InfoPoint::getClassCode, classCode)
                .eq(InfoPoint::getCode, "collectorCode").select(InfoPoint::getId));
        //如果点位为空则返回
        if (CollectionUtils.isEmpty(infoPoints)) {
            return null;
        }
        final List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>()
                .eq(BasicObjectParam::getObjectId, objectId).eq(BasicObjectParam::getInfoPointId, infoPoints.get(0).getId()));
        if (CollectionUtils.isEmpty(basicObjectParams)) {
            return null;
        }
        return basicObjectParams.get(0).getOutParamId();
    }

    /**
     * excel导入
     *
     * @param file 文件
     * @throws Exception
     */
    public JsonResult importExcel(MultipartFile file, String projectId) {
        // 先将excel数据转换为list集合数据
        List<InfoPointBasicObjectParamDto> list = FileUtil.importExcel(file, 1, 1, InfoPointBasicObjectParamDto.class);
        log.info("从Excel导入数据到数据库的详细为 ：{}", JSONObject.toJSONString(list));
        if (CollectionUtils.isEmpty(list)) {
            return JsonResult.Fail("Excel数据为空，excel转化失败！");
        }

        // 申请提示返回对象
        StringBuffer lastMsg = new StringBuffer();
        lastMsg.append("共计【" + list.size() + "】条！");

        // 当前行索引
        int successIndex = 0;
        for (InfoPointBasicObjectParamDto infoPointBasicObjectParamDto : list) {
            BasicObjectParam basicObjectParam = new BasicObjectParam();
            BeanUtils.copyProperties(infoPointBasicObjectParamDto, basicObjectParam);
            try {
                final InfoPoint infoPoint = infoPointService.getById(basicObjectParam.getInfoPointId());
                if (ObjectUtils.isEmpty(infoPoint)) {
                    continue;
                }
                if ("2".equals(infoPoint.getType())) {
                    final String collectorCode = getCollectorCodeLayer(basicObjectParam);
                    if (StringUtils.isBlank(collectorCode)) {
                        continue;
                    }
                    basicObjectParam.setCollectorCode(collectorCode);
                }
                if (StringUtils.isEmpty(infoPointBasicObjectParamDto.getId())) {
                    basicObjectParam.setId(infoPointBasicObjectParamDto.getObjectId() + "-" + infoPoint.getGnh());
                }
                basicObjectParam.setProjectId(projectId);
                saveOrUpdate(basicObjectParam);
                successIndex++;
            } catch (Exception e) {
                log.error("保存数据失败", e);
            }
            try {
                buildParamDtoAndSend(basicObjectParam, false);
            } catch (Exception e) {
                log.error("同步点位异常", e);
            }
        }
        // 返回提示
        if (successIndex == list.size()) {
            lastMsg.append("导入成功【" + successIndex + "】条！");
        } else {
            if (successIndex == list.size()) {
                lastMsg.append("导入成功【" + successIndex + "】条！");
            } else {
                lastMsg.append("注：导入失败【" + (list.size() - successIndex) + "】条！导入成功【" + successIndex + "】条！");
            }
        }
        // 返回结果
        return JsonResult.Success(lastMsg.toString());
    }

    /**
     * 通过参数导出excel
     *
     * @param res
     */
    public void exportExcelByParam(QueryData queryData, String collectorCode, String code, String name, HttpServletResponse res) {
        List<InfoPointBasicObjectParamDto> data = new ArrayList<>();
        final String objTypeParam = queryData.getParams().get("objType");
        final String classCodeParam = queryData.getParams().get("classCode");
        final String projectIdParam;
        final JsonPageResult jsonPageResult;
        if ("system".equals(objTypeParam)) {
            projectIdParam = queryData.getParams().get("projectId");
            jsonPageResult = basicSystemService.list(queryData, false);
        } else {
            projectIdParam = queryData.getParams().get("jdProjectId");
            jsonPageResult = spaceClient.getSpacePage(queryData);
        }
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口失败");
            return;
        }
        if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
            log.error("调用中台接口结果为空");
            return;
        }
        List list = jsonPageResult.getResult().getData();
        if (!CollectionUtils.isEmpty(list)) {
            for (Object obj : list) {
                JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
                String id = jsonObject.getString("id");
                String localName = jsonObject.getString("localName");
                String projectId = StringUtils.isNotBlank(jsonObject.getString("jdProjectId"))
                        ? jsonObject.getString("jdProjectId") : jsonObject.getString("projectId");
                String classCode = jsonObject.getString("classCode");
                if (StringUtils.isNotBlank(classCode)) {
                    List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                            new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
                    if (!CollectionUtils.isEmpty(constructionMappingList)) {
                        classCode = constructionMappingList.get(0).getClassCode();
                    }
                }
                InfoPointObjectParamDto infoPointObjectParamDto = new InfoPointObjectParamDto();
                infoPointObjectParamDto.setClassCode(classCode);
                infoPointObjectParamDto.setProjectId(projectId);
                infoPointObjectParamDto.setConstructionShow("1");
                infoPointObjectParamDto.setCode(code);
                infoPointObjectParamDto.setName(name);
                infoPointObjectParamDto.setObjectId(id);
                infoPointObjectParamDto.setLocalName(localName);
                infoPointObjectParamDto.setCollectorCode(collectorCode);
                final List<InfoPointBasicObjectParamDto> infoPointBasicObjectParamDtoList = infoPointService.getInfoPointBasicObjectParamDto(infoPointObjectParamDto);
                data.addAll(infoPointBasicObjectParamDtoList);
            }
        }
        //导出的excel的名称
        String fileName = "对象点位";
        FileUtil.exportExcel(data, fileName, fileName, InfoPointBasicObjectParamDto.class, fileName + projectIdParam + classCodeParam + ".xlsx", res);
    }

    /**
     * 构建参数和信息点分组（静态、动态）显示
     *
     * @param projectId
     * @param objectId
     * @param localName
     * @param classCode
     * @param flag
     * @return
     */
    public Map<String, List<InfoPointBasicObjectParamDto>> buildParamOrInfoPoint(String projectId, String objectId, String localName, String classCode, boolean flag) {
        Map<String, List<InfoPointBasicObjectParamDto>> objectVoInfoPointVo = new HashMap<>();
        InfoPointObjectParamDto infoPointObjectParamDto = new InfoPointObjectParamDto();
        infoPointObjectParamDto.setClassCode(classCode);
        infoPointObjectParamDto.setProjectId(projectId);
        infoPointObjectParamDto.setConstructionShow("1");
        infoPointObjectParamDto.setObjectId(objectId);
        infoPointObjectParamDto.setLocalName(localName);
        infoPointObjectParamDto.setType("1");
        objectVoInfoPointVo.put("static", infoPointService.getInfoPointBasicObjectParamDto(infoPointObjectParamDto));
        //对象静态信息结束

        //对象动态态信息开始
        infoPointObjectParamDto.setType("2");
        List<InfoPointBasicObjectParamDto> dynamicInfoPointBasicObjectParamDtos = infoPointService.getInfoPointBasicObjectParamDto(infoPointObjectParamDto);
        //对象动态信息结束
        //查询实时数据并赋值reading
        if (flag) {
            buildReading(projectId, objectId, dynamicInfoPointBasicObjectParamDtos);
        }
        objectVoInfoPointVo.put("dynamic", dynamicInfoPointBasicObjectParamDtos);
        //组合reading结束
        return objectVoInfoPointVo;
    }

    /**
     * 构建reading
     *
     * @param projectId
     * @param objectId
     * @param dynamicInfoPointBasicObjectParamDtos
     */
    private void buildReading(String projectId, String objectId, List<InfoPointBasicObjectParamDto> dynamicInfoPointBasicObjectParamDtos) {
        try {
            ProjectDeviceDto projectDeviceDto = new ProjectDeviceDto();
            projectDeviceDto.setProjectId(projectId);
            List<ProjectPointDto> list = new ArrayList<>();
            for (InfoPointBasicObjectParamDto infoPointBasicObjectParamDto : dynamicInfoPointBasicObjectParamDtos) {
                final String infoPointCode = infoPointBasicObjectParamDto.getInfoPointCode();
                ProjectPointDto projectPointDto = new ProjectPointDto();
                projectPointDto.setObjectId(objectId);
                projectPointDto.setInfoCode(infoPointCode);
                list.add(projectPointDto);
            }
            projectDeviceDto.setData(list);
            log.info("获取实时数据参数为：{}", JSONObject.toJSONString(projectDeviceDto));
            final List<ProjectPointDto> projectPointDtos = datacenterFeignClient.findDevicePointListFeign(projectDeviceDto);

            for (InfoPointBasicObjectParamDto infoPointBasicObjectParamDto : dynamicInfoPointBasicObjectParamDtos) {
                for (ProjectPointDto projectPointDto : projectPointDtos) {
                    if (projectPointDto.getData() == null) {
                        continue;
                    }
                    String data = String.valueOf(projectPointDto.getData());
                    if (!objectId.equals(projectPointDto.getObjectId()) || !infoPointBasicObjectParamDto.getInfoPointCode().equals(projectPointDto.getInfoCode())) {
                        continue;
                    }
                    infoPointBasicObjectParamDto.setReading(data);
                    final String dataSource = infoPointBasicObjectParamDto.getDataSource();
                    if (!StringUtils.isEmpty(dataSource)) {
                        continue;
                    }
                    List<DataSourceDto> dataSourceDtos = JSONObject.parseArray(dataSource, DataSourceDto.class);
                    for (DataSourceDto dataSourceDto : dataSourceDtos) {
                        if (data.replace(".0", "").equals(dataSourceDto.getCode())) {
                            infoPointBasicObjectParamDto.setReading(dataSourceDto.getName());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("调用findDevicePointListFeign失败", e);
        }
    }

//    /**
//     * 构建参数和信息点
//     *
//     * @param infoPointDto  信息点对象
//     * @param objectId      对象id
//     * @param localName     对象名称
//     * @param collectorCode 采集器编号
//     * @return
//     */
//    public List<InfoPointBasicObjectParamDto> buildBasicObjectParamVo(InfoPointDto infoPointDto, String objectId, String localName, String collectorCode) {
//        List<InfoPointBasicObjectParamDto> InfoPointBasicObjectParamDtoList = new ArrayList<>();
//        //信息点数组
//        List<InfoPoint> infoPointList = infoPointService.listByInfoPointDto(infoPointDto);
//        if (CollectionUtils.isEmpty(infoPointList)) {
//            return InfoPointBasicObjectParamDtoList;
//        }
//        for (InfoPoint infoPoint : infoPointList) {
//            BasicObjectParam basicObjectParamParam = new BasicObjectParam();
//            basicObjectParamParam.setObjectId(objectId);
//            basicObjectParamParam.setCollectorCode(collectorCode);
//            basicObjectParamParam.setInfoPointId(infoPoint.getId());
//            List<BasicObjectParam> basicObjectParamList = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>()
//                    .setEntity(basicObjectParamParam)
//            );
//            //如果采集器编号collectorCode不为空,且查询后basicObjectParamList数据为空，则不单独显示infoPoint跳过continue
//            if (StringUtils.isNotBlank(collectorCode) && CollectionUtils.isEmpty(basicObjectParamList)) {
//                continue;
//            }
//            //如果点位的编码为采集器（collectorCode），则查询数据库获取下拉列表
//            if ("collectorCode".equals(infoPoint.getCode()) && StringUtils.isNotBlank(infoPointDto.getProjectId())) {
//                List<Collector> collectorList = collectorService.list(
//                        new LambdaQueryWrapper<Collector>().eq(Collector::getProjectId, infoPointDto.getProjectId()));
//                infoPoint.setDataSource(JSONObject.toJSONString(collectorList));
//            }
//            InfoPointBasicObjectParamDto InfoPointBasicObjectParamDto = InfoPointBasicObjectParamDto.infoPoint2BasicObjectParamVo(infoPoint);
//            InfoPointBasicObjectParamDto.setLocalName(localName);
//            InfoPointBasicObjectParamDto.setObjectId(objectId);
//            if (!CollectionUtils.isEmpty(basicObjectParamList)) {
//                final BasicObjectParam basicObjectParam = basicObjectParamList.get(0);
//                BeanUtils.copyProperties(basicObjectParam, InfoPointBasicObjectParamDto);
//                if ("1".equals(infoPoint.getType()) && !ObjectUtils.isEmpty(infoPoint.getDataSource())) {
//                    List<DataSourceDto> dataSourceDtos = JSONObject.parseArray(infoPoint.getDataSource(), DataSourceDto.class);
//                    for (DataSourceDto dataSourceDto : dataSourceDtos) {
//                        if (dataSourceDto.getCode().equals(basicObjectParam.getOutParamId())) {
//                            InfoPointBasicObjectParamDto.setReading(dataSourceDto.getName());
//                        }
//                    }
//                }
//            }
//            InfoPointBasicObjectParamDtoList.add(InfoPointBasicObjectParamDto);
//        }
//        return InfoPointBasicObjectParamDtoList;
//    }

    /**
     * 同步项目下所有点位（除系统外）
     *
     * @param projectId
     */
    public void syncObjectParam(String projectId, String classCode) {
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", "1");
        if (StringUtils.isNotBlank(classCode)) {
            params.put("classCode", classCode);
        }
        final JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口失败");
            return;
        }
        List<Map<String, String>> dataList = (List<Map<String, String>>) jsonPageResult.getData();
        if (CollectionUtils.isEmpty(dataList)) {
            log.error("调用中台接口结果为空");
            return;
        }
        for (Map<String, String> map : dataList) {
            syncSingle(map.get("id"));
        }
    }

    /**
     * 同步项目下所有点位（仅系统）
     *
     * @param projectId
     */
    public void syncSystemParam(String projectId, String classCode) {
        BasicSystem basicSystemParam = new BasicSystem();
        basicSystemParam.setStatus(0);
        basicSystemParam.setProjectId(projectId);
        if (StringUtils.isNotBlank(classCode)) {
            basicSystemParam.setClassCode(classCode);
        }
        final List<BasicSystem> basicSystems = basicSystemService.list(new LambdaQueryWrapper<BasicSystem>()
                .setEntity(basicSystemParam).select(BasicSystem::getId));
        for (BasicSystem basicSystem : basicSystems) {
            syncSingle(basicSystem.getId());
        }
    }

    /**
     * 同步项目下多个设备
     *
     * @param objectIds
     */
    public void syncMultiple(String objectIds) {
        final String[] strings = objectIds.split(",");
        for (String str : strings) {
            syncSingle(str);
        }
    }

    /**
     * 同步单个设备点位
     */
    private void syncSingle(String objectId) {
        final List<BasicObjectParam> basicObjectParams = this.list(
                new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, objectId));
        if (CollectionUtils.isEmpty(basicObjectParams)) {
            return;
        }
        for (BasicObjectParam basicObjectParam : basicObjectParams) {
            buildParamDtoAndSend(basicObjectParam, false);
        }
    }

    /**
     * 构建点位和发送消息队列
     *
     * @param basicObjectParam
     * @param delFlag          true删除，false保存
     */
    public void buildParamDtoAndSend(BasicObjectParam basicObjectParam, boolean delFlag) {
        final InfoPoint infoPoint = infoPointService.getById(basicObjectParam.getInfoPointId());
        if (ObjectUtils.isEmpty(infoPoint) || StringUtils.isEmpty(infoPoint.getGnh())) {
            log.error("信息点不存在，信息点：{}", basicObjectParam.getInfoPointId());
            return;
        }
        //如果信息点类型为1（静态），则跳过
        if ("1".equals(infoPoint.getType())) {
            return;
        }
        String topic;
        String value;
        ParamDto paramDto = new ParamDto();
        BeanUtils.copyProperties(basicObjectParam, paramDto);
        paramDto.setEqId(basicObjectParam.getObjectId());
        paramDto.setCollectCode(basicObjectParam.getCollectorCode());
        paramDto.setParamId(Integer.valueOf(infoPoint.getGnh()));
        if (delFlag) {
            topic = basicObjectParam.getProjectId() + "_iepc_del";
        } else {
            paramDto.setFormula(basicObjectParam.getOperator() + basicObjectParam.getOperatorParam());
            paramDto.setValue(basicObjectParam.getReading());
            paramDto.setOpratorControlString(basicObjectParam.getOperatorControl());
            paramDto.setOpratorStatusString(basicObjectParam.getOperatorStatus());
            paramDto.setParamName(infoPoint.getCode());
            topic = basicObjectParam.getProjectId() + "_iepc_sync";
        }
        value = JSONObject.toJSONString(paramDto);
        iepcKafkaTemplate.send(topic, value);
    }

}
