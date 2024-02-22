package com.hdwa.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.hdwa.constructionJidian.core.entity.Photo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图片管理数据库访问层
 */
@Mapper
public interface PhotoMapper extends BaseDao<Photo> {

}
