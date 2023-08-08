
package com.redxun.constructionJidian.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.mapper.ConstructionMappingMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [项目构建映射]业务服务类
*/
@Service
public class ConstructionMappingServiceImpl extends SuperServiceImpl<ConstructionMappingMapper, ConstructionMapping> implements BaseService<ConstructionMapping> {

    @Resource
    private ConstructionMappingMapper constructionMappingMapper;

    @Override
    public BaseDao<ConstructionMapping> getRepository() {
        return constructionMappingMapper;
    }

}
