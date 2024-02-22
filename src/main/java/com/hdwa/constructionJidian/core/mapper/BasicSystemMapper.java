package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.entity.BasicSystem;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统表数据库访问层
 */
@Mapper
public interface BasicSystemMapper extends BaseDao<BasicSystem> {

}
