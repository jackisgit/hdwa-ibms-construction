package com.redxun.constructionJidian.core.mapper;

import com.redxun.common.base.db.BaseDao;
import com.redxun.constructionJidian.core.entity.Expression;
import com.redxun.constructionJidian.core.entity.SysUserProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 计算表达式
 */
@Mapper
public interface ExpressionMapper extends BaseDao<Expression> {

}
