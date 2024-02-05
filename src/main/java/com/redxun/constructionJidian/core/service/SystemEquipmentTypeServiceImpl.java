package com.redxun.constructionJidian.core.service;

import com.alibaba.druid.sql.visitor.functions.Concat;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.Exception.CustomException;
import com.redxun.constructionJidian.constants.Constant;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.dto.XkzxClassCodeDto;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.feignHandlder.IbmsMonitorFeignHandler;
import com.redxun.constructionJidian.core.feignHandlder.ObjectClientFeignHandler;
import com.redxun.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.redxun.constructionJidian.core.mapper.SystemEquipmentTypeMapper;
import com.redxun.constructionJidian.core.vo.OverviewVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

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

    @Value("${tenant-id}")
    String tenantId;
    @Resource
    private SystemEquipmentTypeMapper systemEquipmentTypeMapper;
    @Resource
    private InfoPointServiceImpl infoPointService;
    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;
    @Resource
    private SpaceClientFeignHandler spaceClientFeignHandler;
    @Resource
    private ObjectClientFeignHandler objectClientFeignHandler;
    @Resource
    private IbmsMonitorFeignHandler ibmsMonitorFeignHandler;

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
                .eq(SystemEquipmentType::getType, Constant.SYSTEM).select(SystemEquipmentType::getName, SystemEquipmentType::getClassCode));
        List<OverviewVo> data = new ArrayList<>();
        if (CollectionUtils.isEmpty(systemEquipmentTypes)) {
            return result;
        }
        Map<String, Integer> map = new HashMap<>();
        try {
            map = ibmsMonitorFeignHandler.queryDmpData(projectId);
        } catch (CustomException e) {
        }
        for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {
            OverviewVo overviewVo = new OverviewVo();
            overviewVo.setName(systemEquipmentType.getName());

            final List<SystemEquipmentType> equipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getParentId, systemEquipmentType.getClassCode()).select(SystemEquipmentType::getClassCode));
            if (!CollectionUtils.isEmpty(equipmentTypes)) {
                //设备信息开始
                String classCodes = equipmentTypes.stream().map(SystemEquipmentType::getClassCode).collect(Collectors.joining(","));
                Integer equipmentAll = 0;
                Integer equipmentDotted = 0;
                try {
                    equipmentAll = objectClientFeignHandler.countObject(projectId, Constant.EQUIPMENT, classCodes, null);
                    equipmentDotted = objectClientFeignHandler.countObject(projectId, Constant.EQUIPMENT, classCodes, "1");
                } catch (CustomException e) {
                }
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
                .eq(SystemEquipmentType::getType, Constant.SYSTEM).select(SystemEquipmentType::getName, SystemEquipmentType::getClassCode));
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
        params.put(Constant.JD_PROJECT_ID, projectId);
        params.put(Constant.TENANT_ID, tenantId);
        params.put(Constant.OBJ_TYPE, Constant.EQUIPMENT);
        params.put(Constant.CLASS_CODE, classCodes);
        List<Map<String, Object>> data;
        try {
            data = spaceClientFeignHandler.getSpaceList(params);
        } catch (CustomException e) {
            return list;
        }
        for (Map<String, Object> dataMap : data) {
            Map<String, Object> map = new HashMap<>();
            final String id = String.valueOf(dataMap.get(Constant.ID));
            final String classCode = String.valueOf(dataMap.get(Constant.CLASS_CODE));
            String key = Constant.PREFIX + projectId + "." + id;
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
     * 查询XkzxClassCodeDto
     *
     * @param classCode
     * @return
     */
    List<XkzxClassCodeDto> queryXkzxClassCodeDto(String classCode) {
        return systemEquipmentTypeMapper.queryXkzxClassCodeDto(classCode);
    }

}
