package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.dto.XkzxClassCodeDto;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统与设备类型数据库访问层
 */
@Mapper
public interface SystemEquipmentTypeMapper extends BaseDao<SystemEquipmentType> {

    /**
     * 查询XkzxClassCodeDto
     *
     * @param classCode
     * @return
     */
    List<XkzxClassCodeDto> queryXkzxClassCodeDto(@Param("classCode") String classCode);

}
