package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.SystemEquipmentTypeMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * [系统与设备类型]业务服务类
 */
@Service
public class SystemEquipmentTypeServiceImpl extends SuperServiceImpl<SystemEquipmentTypeMapper, SystemEquipmentType> implements BaseService<SystemEquipmentType> {

    @Resource
    private SystemEquipmentTypeMapper systemEquipmentTypeMapper;

    @Override
    public BaseDao<SystemEquipmentType> getRepository() {
        return systemEquipmentTypeMapper;
    }

}
