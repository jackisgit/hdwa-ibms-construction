package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.SysUserProject;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户和角色关系表数据库访问层
 */
@Mapper
public interface sysUserProjectMapper extends BaseDao<SysUserProject> {

}
