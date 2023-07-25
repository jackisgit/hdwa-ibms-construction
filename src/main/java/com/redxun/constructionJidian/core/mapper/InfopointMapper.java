package com.redxun.constructionJidian.core.mapper;

import com.redxun.constructionJidian.core.entity.Infopoint;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 信息点定义表数据库访问层
*/
@Mapper
public interface InfopointMapper extends BaseDao<Infopoint> {

}
