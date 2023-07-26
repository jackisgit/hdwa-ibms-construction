package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import org.apache.ibatis.annotations.Mapper;

/**
 * 对象点位（系统、空间、设备）数据库访问层
 */
@Mapper
public interface BasicObjectParamMapper extends BaseDao<BasicObjectParam> {

}
