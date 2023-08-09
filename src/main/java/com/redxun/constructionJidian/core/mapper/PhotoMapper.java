package com.redxun.constructionJidian.core.mapper;

import com.redxun.constructionJidian.core.entity.Photo;
import org.apache.ibatis.annotations.Mapper;
import com.redxun.common.base.db.BaseDao;

/**
* 图片管理数据库访问层
*/
@Mapper
public interface PhotoMapper extends BaseDao<Photo> {

}
