package com.redxun.constructionJidian.core.mapper;

import com.redxun.constructionJidian.core.entity.BasicObject;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 对象实例表数据库访问层
*/
@Mapper
public interface BasicObjectMapper extends BaseDao<BasicObject> {

}
