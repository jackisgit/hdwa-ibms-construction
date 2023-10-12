package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.ObjectClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.SystemEquipmentTypeMapper;
import com.redxun.constructionJidian.core.vo.OverviewVo;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * [系统与设备类型]业务服务类
 */
@Service
public class SystemEquipmentTypeServiceImpl extends SuperServiceImpl<SystemEquipmentTypeMapper, SystemEquipmentType> implements BaseService<SystemEquipmentType> {

    @Resource
    private SystemEquipmentTypeMapper systemEquipmentTypeMapper;
    @Resource
    private InfoPointServiceImpl infoPointService;
    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;
    @Resource
    private ObjectClient objectClient;

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("1");
        list.add("2");
        String collect = list.stream().map(String::valueOf).collect(Collectors.joining(","));
        System.out.println(collect);
    }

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
        for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {
            OverviewVo overviewVo = new OverviewVo();
            overviewVo.setName(systemEquipmentType.getName());
            // todo 取redis中，在线状态开始
            overviewVo.setOnline(1);
            //在线状态结束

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
                overviewVo.setDmpAll(dmpAll* equipmentAll);
                // todo 查询是dmp但是没有采集到数据的点位
                overviewVo.setDmpNotNull(new Random().nextInt(20));
                //DMP数据结束
            }
            data.add(overviewVo);
        }
        return result.setData(data);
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
        final JsonResult jsonResult = objectClient.queryObjectNum(param);
        if (!jsonResult.getSuccess()) {
            log.error("调用中台接口失败");
            return 0;
        }
        return (Integer) jsonResult.getData();
    }


}
