package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.Collector;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采集器管理数据库访问层
 */
@Mapper
public interface CollectorMapper extends BaseDao<Collector> {

}
