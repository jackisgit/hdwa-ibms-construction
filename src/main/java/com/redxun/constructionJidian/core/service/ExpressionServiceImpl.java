package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.Expression;
import com.redxun.constructionJidian.core.mapper.ExpressionMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author abao
 * @since 2024/1/4
 * 计算表达式服务
 */
@Service
public class ExpressionServiceImpl extends SuperServiceImpl<ExpressionMapper, Expression> implements BaseService<Expression> {

    @Resource
    private ExpressionMapper expressionMapper;

    @Override
    public BaseDao<Expression> getRepository() {
        return expressionMapper;
    }
}
