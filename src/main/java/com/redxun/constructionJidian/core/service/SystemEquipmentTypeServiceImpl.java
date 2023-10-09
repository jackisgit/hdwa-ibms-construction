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
        JsonResult result = JsonResult.Success("查询成功").setShow(false);
        final List<SystemEquipmentType> systemEquipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                .eq(SystemEquipmentType::getType, "system").select(SystemEquipmentType::getName, SystemEquipmentType::getClassCode));
        List<OverviewVo> data = new ArrayList<>();
        if (CollectionUtils.isEmpty(systemEquipmentTypes)) {
            return result;
        }
        for (SystemEquipmentType systemEquipmentType : systemEquipmentTypes) {
            OverviewVo overviewVo = new OverviewVo();
            overviewVo.setName(systemEquipmentType.getName());
            final Integer equipmentAll = countObject(projectId, "equipment,snap,guard", null, null);
            final Integer equipmentDotted = countObject(projectId, "equipment,snap,guard", null, "1");
            //todo 取redis中，系统是否在线
            int online = 1;
            //todo 查询是dmp但是没有采集到数据的点位
            final int dmpNotNull = new Random().nextInt(20);
            int infoPointAll;
            int infoPointTied;
            overviewVo.setOnline(online);
            overviewVo.setEquipmentAll(equipmentAll);
            overviewVo.setEquipmentDotted(equipmentDotted);
            final List<SystemEquipmentType> equipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getParentId, systemEquipmentType.getClassCode()).select(SystemEquipmentType::getClassCode));
            if (!CollectionUtils.isEmpty(equipmentTypes)) {
                List<String> classCodes = equipmentTypes.stream().map(SystemEquipmentType::getClassCode).collect(Collectors.toList());
                classCodes.add(systemEquipmentType.getClassCode());
                InfoPointDto infoPointDto = new InfoPointDto();
                infoPointDto.setClassCodes(classCodes);
                infoPointDto.setProjectId(projectId);
                infoPointDto.setDmp("1");
                int dmpAll = infoPointService.countByInfoPointDto(infoPointDto);
                overviewVo.setDmpAll(dmpAll);
                overviewVo.setDmpNotNull(dmpNotNull);
                //信息点总数
                InfoPointDto infoPointDto1 = new InfoPointDto();
                infoPointDto1.setClassCodes(classCodes);
                infoPointDto1.setProjectId(projectId);
                final List<String> ids = infoPointService.listIdByInfoPointDto(infoPointDto1);
                if (!CollectionUtils.isEmpty(ids)) {
                    infoPointAll = ids.size();
                    overviewVo.setInfoPointAll(infoPointAll * equipmentAll);
                    infoPointTied = basicObjectParamService.count(new LambdaQueryWrapper<BasicObjectParam>()
                            .eq(BasicObjectParam::getProjectId, projectId).in(BasicObjectParam::getInfoPointId, ids));
                    overviewVo.setInfoPointTied(infoPointTied);
                }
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
