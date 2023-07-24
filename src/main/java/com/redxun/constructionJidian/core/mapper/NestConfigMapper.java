package com.redxun.constructionJidian.core.mapper;

import com.redxun.constructionJidian.core.entity.NestConfig;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 嵌套页面管理数据库访问层
*/
@Mapper
public interface NestConfigMapper extends BaseDao<NestConfig> {

}
