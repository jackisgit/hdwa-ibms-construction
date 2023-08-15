package com.redxun.constructionJidian.core.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * 系统表数据库访问层
 */
@Mapper
public interface BasicSystemMapper extends BaseDao<BasicSystem> {

    Page<Map<String, Object>> queryBasicSysObjParams(Page page, @Param("map") Map<String, Object> map);
}
