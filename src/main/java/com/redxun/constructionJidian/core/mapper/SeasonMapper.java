package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.Season;
import org.apache.ibatis.annotations.Mapper;

/**
 * 季节设定数据库访问层
 */
@Mapper
public interface SeasonMapper extends BaseDao<Season> {

}
