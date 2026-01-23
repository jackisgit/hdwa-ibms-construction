package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.dto.XkzxClassCodeDto;
import com.hdwa.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.common.base.db.BaseDao;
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

    /**
     * 查询所有XkzxClassCodeDto
     *
     * @return
     */
    List<XkzxClassCodeDto> queryAllXkzxClassCode();

}
