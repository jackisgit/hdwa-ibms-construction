package com.hdwa.constructionJidian.core.mapper;

import com.hdwa.constructionJidian.core.entity.Season;
import com.redxun.common.base.db.BaseDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 季节设定数据库访问层
 */
@Mapper
public interface SeasonMapper extends BaseDao<Season> {

}
