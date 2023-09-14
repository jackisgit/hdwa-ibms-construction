package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单模块表数据库访问层
 */
@Mapper
public interface SysMenuMapper extends BaseDao<SysMenu> {

}
