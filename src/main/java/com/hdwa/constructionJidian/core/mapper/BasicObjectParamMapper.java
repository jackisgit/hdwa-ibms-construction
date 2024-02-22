package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 对象点位（系统、空间、设备）数据库访问层
 */
@Mapper
public interface BasicObjectParamMapper extends BaseDao<BasicObjectParam> {

}
