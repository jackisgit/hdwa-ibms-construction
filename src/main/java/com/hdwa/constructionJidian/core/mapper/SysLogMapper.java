package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.entity.SysLog;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统日志数据库访问层
 */
@Mapper
public interface SysLogMapper extends BaseDao<SysLog> {

}
