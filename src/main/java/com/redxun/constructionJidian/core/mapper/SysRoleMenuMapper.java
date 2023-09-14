package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色和菜单关系表数据库访问层
 */
@Mapper
public interface SysRoleMenuMapper extends BaseDao<SysRoleMenu> {

}
