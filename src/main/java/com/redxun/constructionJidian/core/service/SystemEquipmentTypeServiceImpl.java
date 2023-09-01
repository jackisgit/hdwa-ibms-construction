package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.SystemEquipmentTypeMapper;
import com.redxun.constructionJidian.core.vo.OverviewVo;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * [系统与设备类型]业务服务类
 */
@Service
public class SystemEquipmentTypeServiceImpl extends SuperServiceImpl<SystemEquipmentTypeMapper, SystemEquipmentType> implements BaseService<SystemEquipmentType> {

    @Resource
    private SystemEquipmentTypeMapper systemEquipmentTypeMapper;
    @Resource
    private InfopointServiceImpl infopointService;
    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;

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
            //todo 取redis中
            overviewVo.setOnline(1);
            //todo 查询中台设备数量
            overviewVo.setEquipmentAll(100);
            //todo 查询中台已描点数量
            overviewVo.setEquipmentDotted(50);
            final List<SystemEquipmentType> equipmentTypes = this.list(new LambdaQueryWrapper<SystemEquipmentType>()
                    .eq(SystemEquipmentType::getParentId, systemEquipmentType.getClassCode()).select(SystemEquipmentType::getClassCode));
            if (!CollectionUtils.isEmpty(equipmentTypes)) {
                String[] classCodes = equipmentTypes.stream()
                        .map(SystemEquipmentType::getClassCode)
                        .toArray(String[]::new);
                //查询是infopoint表dmp是1的量
                int dmpAll = infopointService.count(new LambdaQueryWrapper<Infopoint>()
                        .eq(Infopoint::getDmp, 1).in(Infopoint::getClassCode, classCodes));
                overviewVo.setDmpAll(dmpAll);
                //todo 查询是infopoint表dmp是1的且已绑点甚至能采集到数据
                overviewVo.setDmpNotNull(50);
                //信息点总数
                int infopointAll = infopointService.count(new LambdaQueryWrapper<Infopoint>().in(Infopoint::getClassCode, classCodes));
                overviewVo.setInfopointAll(infopointAll);
                //todo 已绑点数量
//                basicObjectParamService.count(new LambdaQueryWrapper<BasicObjectParam>().in(BasicObjectParam::getcla));
                overviewVo.setInfopointTied(50);
            }


            data.add(overviewVo);
        }
        return result.setData(data);
    }


}
