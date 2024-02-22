package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目构建-机电——项目构建字典映射数据库访问层
 */
@Mapper
public interface ConstructionMappingMapper extends BaseDao<ConstructionMapping> {

}
