package com.redxun.constructionJidian.core.mapper;

import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 项目构建映射数据库访问层
*/
@Mapper
public interface ConstructionMappingMapper extends BaseDao<ConstructionMapping> {

}
