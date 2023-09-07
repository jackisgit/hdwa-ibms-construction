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
import com.redxun.common.tool.IdGenerator;
import com.redxun.constructionJidian.core.dto.DeviceSyncDto;
import com.redxun.constructionJidian.core.entity.*;
import com.redxun.constructionJidian.core.mapper.BasicObjectParamMapper;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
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

    @Autowired
    private InfopointServiceImpl infopointService;

    @Autowired
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Autowired
    private CollectorServiceImpl collectorService;

    @Autowired
    private BasicSystemServiceImpl basicSystemService;

    @Autowired
    private SpaceClient spaceClient;

    @Autowired
    private ConstructionMappingServiceImpl constructionMappingService;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;
    @Autowired
    private SeasonServiceImpl seasonService;

    @Override
    public BaseDao<BasicObjectParam> getRepository() {
        return basicObjectParamMapper;
    }

    /**
     * excel导入
     *
     * @param file 文件
     * @throws Exception
     */
    public JsonResult importExcel(MultipartFile file) {
        // 先将excel数据转换为list集合数据
        List<BasicObjectParamVo> list = FileUtil.importExcel(file, 1, 1, BasicObjectParamVo.class);
        log.info("从Excel导入数据到数据库的详细为 ：{}", JSONObject.toJSONString(list));
        if (CollectionUtils.isEmpty(list)) {
            return JsonResult.Fail("Excel数据为空，excel转化失败！");
        }

        // 申请提示返回对象
        StringBuffer lastMsg = new StringBuffer();
        lastMsg.append("共计【" + list.size() + "】条！");

        // 当前行索引
        int successIndex = 0;
        BasicObjectParam basicObjectParam = new BasicObjectParam();
        for (BasicObjectParamVo basicObjectParamVo : list) {
            BeanUtils.copyProperties(basicObjectParamVo, basicObjectParam);
            if (StringUtils.isEmpty(basicObjectParam.getId())) {
                basicObjectParam.setId(IdGenerator.getIdStr());
            }
            try {
                saveOrUpdate(basicObjectParam);
                successIndex++;
            } catch (Exception e) {
                log.error("保存数据失败", e);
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
        List<BasicObjectParamVo> data = new ArrayList<>();
        final String objType = queryData.getParams().get("objType");
        final JsonPageResult jsonPageResult;
        if ("system".equals(objType)) {
            jsonPageResult = basicSystemService.list(queryData, false);
        } else {
            jsonPageResult = spaceClient.getSpacePage(queryData);
            log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        }
        if (!jsonPageResult.getSuccess()) {
            return;
        }
        List list = jsonPageResult.getResult().getData();
        if (!CollectionUtils.isEmpty(list)) {
            for (Object obj : list) {
                JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
                String id = jsonObject.getString("id");
                String localName = jsonObject.getString("localName");
                String projectId = jsonObject.getString("jdProjectId");
                String classCode = jsonObject.getString("classCode");
                if (StringUtils.isNotBlank(classCode)) {
                    List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                            new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
                    if (!CollectionUtils.isEmpty(constructionMappingList)) {
                        classCode = constructionMappingList.get(0).getClassCode();
                    }
                }
                Infopoint infopointEntity = new Infopoint();
                infopointEntity.setClassCode(classCode);
                infopointEntity.setProjectId(projectId);
                infopointEntity.setContructionShow(1);
                infopointEntity.setCode(code);
                infopointEntity.setName(name);
                final List<BasicObjectParamVo> basicObjectParamVoList = buildBasicObjectParamVo(infopointEntity, id, localName, collectorCode);
                data.addAll(basicObjectParamVoList);
            }
        }
        //导出的excel的名称
        String fileName = "对象点位";
        FileUtil.exportExcel(data, fileName, fileName, BasicObjectParamVo.class, fileName + System.currentTimeMillis() + ".xlsx", res);
    }

    /**
     * 构建参数和信息点分组（静态、动态）显示
     *
     * @param projectId
     * @param localName
     * @param classCode
     * @return
     */
    public Map<String, List<BasicObjectParamVo>> buildParamOrInfoPoint(String projectId, String objectId, String localName, String classCode) {
        Map<String, List<BasicObjectParamVo>> objectVoInfopointVo = new HashMap<>();
        Infopoint infopointEntity = new Infopoint();
        infopointEntity.setClassCode(classCode);
        infopointEntity.setProjectId(projectId);
        infopointEntity.setContructionShow(1);
        //对象静态信息开始
        //查询infopoint中的信息点
        infopointEntity.setType(1);
        objectVoInfopointVo.put("static", buildBasicObjectParamVo(infopointEntity, objectId, localName, null));
        //对象静态信息结束

        //对象动态态信息开始
        infopointEntity.setType(2);
        objectVoInfopointVo.put("dynamic", buildBasicObjectParamVo(infopointEntity, objectId, localName, null));
        //对象动态信息结束
        return objectVoInfopointVo;
    }

    /**
     * 构建参数和信息点
     *
     * @param infopointParam 信息点对象
     * @param objectId       对象id
     * @param localName      对象名称
     * @param collectorCode  采集器编号
     * @return
     */
    public List<BasicObjectParamVo> buildBasicObjectParamVo(Infopoint infopointParam, String objectId, String localName, String collectorCode) {
        List<BasicObjectParamVo> basicObjectParamVoList = new ArrayList<>();
        //信息点数组
        List<Infopoint> infopointList = infopointService.listByEntity(infopointParam);
        if (CollectionUtils.isEmpty(infopointList)) {
            return basicObjectParamVoList;
        }
        for (Infopoint infopoint : infopointList) {
            BasicObjectParam basicObjectParamParam = new BasicObjectParam();
            basicObjectParamParam.setObjectId(objectId);
            basicObjectParamParam.setCollectorCode(collectorCode);
            basicObjectParamParam.setInfopointId(infopoint.getId());
            List<BasicObjectParam> basicObjectParamList = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>()
                    .setEntity(basicObjectParamParam)
            );
            //如果采集器编号collectorCode不为空,且查询后basicObjectParamList数据为空，则不单独显示infopoint跳过continue
            if (StringUtils.isNotBlank(collectorCode) && CollectionUtils.isEmpty(basicObjectParamList)) {
                continue;
            }
            //如果点位的编码为采集器（collectorCode），则查询数据库获取下拉列表
            if ("collectorCode".equals(infopoint.getCode()) && StringUtils.isNotBlank(infopointParam.getProjectId())) {
                List<Collector> collectorList = collectorService.list(
                        new LambdaQueryWrapper<Collector>().eq(Collector::getProjectId, infopointParam.getProjectId()));
                infopoint.setDataSource(JSONObject.toJSONString(collectorList));
            }
            BasicObjectParamVo basicObjectParamVo = BasicObjectParamVo.infopoint2BasicObjectParamVo(infopoint);
            basicObjectParamVo.setLocalName(localName);
            if (!CollectionUtils.isEmpty(basicObjectParamList)) {
                BeanUtils.copyProperties(basicObjectParamList.get(0), basicObjectParamVo);

            }
            basicObjectParamVoList.add(basicObjectParamVo);
        }
        return basicObjectParamVoList;
    }

    /**
     * 同步项目下所有点位
     *
     * @param projectId
     */
    public void syncAll(String projectId) {
        final List<BasicObjectParam> basicObjectParams = this.list(new LambdaQueryWrapper<BasicObjectParam>()
                .eq(StringUtils.isNotBlank(projectId), BasicObjectParam::getProjectId, projectId)
                .groupBy(BasicObjectParam::getObjectId)
                .select(BasicObjectParam::getObjectId, BasicObjectParam::getProjectId));
        if (CollectionUtils.isEmpty(basicObjectParams)) {
            return;
        }
        for (BasicObjectParam basicObjectParam : basicObjectParams) {
            syncSingle(basicObjectParam.getProjectId(), basicObjectParam.getObjectId());
        }
    }

    /**
     * 同步项目下多个设备
     *
     * @param projectId
     */
    public void syncMultiple(String projectId, String objectIds) {
        final String[] strings = objectIds.split(",");
        for (String str : strings) {
            syncSingle(projectId, str);
        }
    }

    /**
     * 同步单个设备点位
     */
    public void syncSingle(String projectId, String objectId) {
        final List<BasicObjectParam> basicObjectParams = this.list(
                new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, objectId));
        if (CollectionUtils.isEmpty(basicObjectParams)) {
            return;
        }
        DeviceSyncDto deviceSyncDto = new DeviceSyncDto();
        deviceSyncDto.setEqId(objectId);
        deviceSyncDto.setProjectId(projectId);
        List<DeviceSyncDto.Param> params = new ArrayList<>();
        for (BasicObjectParam basicObjectParam : basicObjectParams) {
            DeviceSyncDto.Param param = new DeviceSyncDto.Param();
            BeanUtils.copyProperties(basicObjectParam, param);
            param.setCollectCode(basicObjectParam.getCollectorCode());
            param.setFormula(basicObjectParam.getOperator() + basicObjectParam.getOperatorParam());
            param.setOpratorControlString(basicObjectParam.getOperatorControl());
            param.setOpratorStatusString(basicObjectParam.getOperatorStatus());
            final Infopoint infopoint = infopointService.getById(basicObjectParam.getInfopointId());
            param.setParamId(infopoint.getGnh());
            params.add(param);
        }
        deviceSyncDto.setParams(params);
        final String jsonString = JSONObject.toJSONString(deviceSyncDto);
        log.info("同步数据：{}", jsonString);
        String topic = projectId + "_iepc_sync";
        kafkaTemplate.send(topic, jsonString);
    }

    /**
     * 获取气候带
     * @param projectId
     * @return
     */
    public List<Season> getClimate(String projectId) {
        Map<String, String> mapFrom = new HashMap<>();
        mapFrom.put("jdProjectId", projectId);
        final JsonPageResult jsonPageResult = spaceClient.getSpaceByJdId(mapFrom);
        log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            return null;
        }
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(jsonPageResult.getData()));
        if (ObjectUtils.isEmpty(jsonObject)) {
            return null;
        }
        final JSONObject info = jsonObject.getJSONObject("infos");
        if (!info.isEmpty()) {
            String climateZone = info.getString("climateZone");
            final List<Season> list = seasonService.list(new LambdaQueryWrapper<Season>().eq(Season::getValue, climateZone));
            return list;
        }
        return null;
    }

}
