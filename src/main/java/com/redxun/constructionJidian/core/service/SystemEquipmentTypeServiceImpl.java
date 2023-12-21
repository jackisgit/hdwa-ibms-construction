package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.ObjectClient;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.dto.XkzxClassCodeDto;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.feign.IbmsMonitorFeignClient;
import com.redxun.constructionJidian.core.mapper.SystemEquipmentTypeMapper;
import com.redxun.constructionJidian.core.vo.OverviewVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * [系统与设备类型]业务服务类
 */
@Service
@Slf4j
public class SystemEquipmentTypeServiceImpl extends SuperServiceImpl<SystemEquipmentTypeMapper, SystemEquipmentType> implements BaseService<SystemEquipmentType> {

    /**
     * 返回给数据中心的前缀
     */
    private static final String prefix = "root.wanda.";
    @Value("${tenant-id}")
    String tenantId;
    @Resource
    private SystemEquipmentTypeMapper systemEquipmentTypeMapper;
    @Resource
    private InfoPointServiceImpl infoPointService;
    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;
    @Resource
    private ObjectClient objectClient;
    @Resource
    private SpaceClient spaceClient;
    @Resource
    private IbmsMonitorFeignClient ibmsMonitorFeignClient;

    @Override
    public BaseDao<SystemEquipmentType> getRepository() {
        return systemEquipmentTypeMapper;
    }

    /**
     * 根据classCode查询
     *
     * @param classCode 类型编码
     * @return
     */
    public List<SystemEquipmentType> getByClassCode(String classCode) {
        final List<SystemEquipmentType> list = this.list(
                new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, classCode));
        return list;
    }

    /**
     * 子系统概览
     *
     * @return
     * @description 统计系统以及系统下设备的信息
     */
    public JsonResult getOverview(String projectId) {
        JsonResult result = JsonResult.Success("成功").setShow(false);
        final List<SystemEquipmentType> systemEquipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                .eq(SystemEquipmentType::getType, "system").select(SystemEquipmentType::getName, SystemEquipmentType::getClassCode));
        List<OverviewVo> data = new ArrayList<>();
        if (CollectionUtils.isEmpty(systemEquipmentTypes)) {
            return result;
        }
        final JsonResult jsonResult = ibmsMonitorFeignClient.queryDmpData(projectId);
        Map<String, Integer> map = new HashMap<>();
        if (jsonResult.getSuccess() && !ObjectUtils.isEmpty(jsonResult.getData())) {
            map = (Map<String, Integer>) jsonResult.getData();
        }

        for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {
            OverviewVo overviewVo = new OverviewVo();
            overviewVo.setName(systemEquipmentType.getName());

            final List<SystemEquipmentType> equipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getParentId, systemEquipmentType.getClassCode()).select(SystemEquipmentType::getClassCode));
            if (!CollectionUtils.isEmpty(equipmentTypes)) {
                //设备信息开始
                String classCodes = equipmentTypes.stream().map(SystemEquipmentType::getClassCode).collect(Collectors.joining(","));
                final Integer equipmentAll = countObject(projectId, "equipment", classCodes, null);
                final Integer equipmentDotted = countObject(projectId, "equipment", classCodes, "1");
                overviewVo.setEquipmentAll(equipmentAll);
                overviewVo.setEquipmentDotted(equipmentDotted);
                //设备信息结束

                //点位状态开始
                InfoPointDto infoPointDtoParam = new InfoPointDto();
                infoPointDtoParam.setClassCodes(classCodes);
                infoPointDtoParam.setProjectId(projectId);
                final List<String> ids = infoPointService.listIdByInfoPointDto(infoPointDtoParam);
                if (!CollectionUtils.isEmpty(ids)) {
                    int infoPointAll = ids.size();
                    overviewVo.setInfoPointAll(infoPointAll * equipmentAll);
                    int infoPointTied = basicObjectParamService.count(new LambdaQueryWrapper<BasicObjectParam>()
                            .eq(BasicObjectParam::getProjectId, projectId).in(BasicObjectParam::getInfoPointId, ids));
                    overviewVo.setInfoPointTied(infoPointTied);
                }
                //点位状态结束

                //DMP数据开始
                infoPointDtoParam.setDmp("1");
                int dmpAll = infoPointService.countByInfoPointDto(infoPointDtoParam);
                overviewVo.setDmpAll(dmpAll * equipmentAll);
                //DMP数据开始
                final Integer count = map.get(systemEquipmentType.getClassCode());
                overviewVo.setDmpNotNull(count == null ? 0 : count);
                //DMP数据结束
            }
            data.add(overviewVo);
        }
        return result.setData(data);
    }

    public Map<String, Object> multipleObjectParam(String projectId) {
        Map<String, Object> data = new HashMap<>();
        final List<SystemEquipmentType> systemEquipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                .eq(SystemEquipmentType::getType, "system").select(SystemEquipmentType::getName, SystemEquipmentType::getClassCode));
        if (CollectionUtils.isEmpty(systemEquipmentTypes)) {
            return data;
        }
        for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {
            final List<SystemEquipmentType> equipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getParentId, systemEquipmentType.getClassCode()).select(SystemEquipmentType::getClassCode));
            if (!CollectionUtils.isEmpty(equipmentTypes)) {
                //设备信息开始
                String classCodes = equipmentTypes.stream().map(SystemEquipmentType::getClassCode).collect(Collectors.joining(","));
                final List<Map<String, Object>> mapList = singleObjectParam(projectId, classCodes);
                data.put(systemEquipmentType.getClassCode(), mapList);
            }
        }
        return data;
    }

    public List<Map<String, Object>> singleObjectParam(String projectId, String classCodes) {
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, String> params = new HashMap<>();
        params.put("jdProjectId", projectId);
        params.put("tenantId", tenantId);
        params.put("objType", "equipment");
        params.put("classCode", classCodes);
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceList", JSONObject.toJSONString(params));
        final JsonPageResult jsonPageResult = spaceClient.getSpaceList(params);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getSpaceList", JSONObject.toJSONString(jsonPageResult));
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口失败");
            return list;
        }
        if (ObjectUtils.isEmpty(jsonPageResult.getData())) {
            log.error("调用中台接口结果为空");
            return list;
        }
        List<Map<String, String>> dataList = (List<Map<String, String>>) jsonPageResult.getData();
        for (Map<String, String> data : dataList) {
            Map<String, Object> map = new HashMap<>();
            final String id = data.get("id");
            final String classCode = data.get("classCode");
            String key = prefix + projectId + "." + id;
            InfoPointDto infoPointDtoParam = new InfoPointDto();
            infoPointDtoParam.setClassCode(classCode);
            infoPointDtoParam.setProjectId(projectId);
            infoPointDtoParam.setDmp("1");
            final List<String> codes = infoPointService.listCodeByInfoPointDto(infoPointDtoParam);
            map.put(key, codes);
            list.add(map);
        }
        return list;
    }

    /**
     * 调用中台获取对象数量
     *
     * @param projectId
     * @param objectType
     * @param classCode
     * @param tracingPointStatus
     * @return
     */
    private Integer countObject(String projectId, String objectType, String classCode, String tracingPointStatus) {
        Map<String, String> param = new HashMap<>();
        param.put("jdProjectId", projectId);
        param.put("objType", objectType);
        param.put("classCode", classCode);
        param.put("tracingPointStatus", tracingPointStatus);
        log.info("调用中台接口:{},参数:{}", "objectClient.queryObjectNum", JSONObject.toJSONString(param));
        final JsonResult jsonResult = objectClient.queryObjectNum(param);
        log.info("调用中台接口:{},返回:{}", "objectClient.queryObjectNum", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            log.error("调用中台接口失败");
            return 0;
        }
        return (Integer) jsonResult.getData();
    }

    /**
     * 查询XkzxClassCodeDto
     *
     * @param classCode
     * @return
     */
    List<XkzxClassCodeDto> queryXkzxClassCodeDto(String classCode) {
        return systemEquipmentTypeMapper.queryXkzxClassCodeDto(classCode);
    }

}
