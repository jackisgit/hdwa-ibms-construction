package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统日志数据库访问层
 */
@Mapper
public interface SysLogMapper extends BaseDao<SysLog> {

}
