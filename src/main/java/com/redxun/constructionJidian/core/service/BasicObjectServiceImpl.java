
package com.redxun.constructionJidian.core.service;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.tool.IdGenerator;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.BasicObject;
import com.redxun.constructionJidian.core.mapper.BasicObjectMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Resource;

/**
* [对象实例表]业务服务类
*/
@Service
public class BasicObjectServiceImpl extends SuperServiceImpl<BasicObjectMapper, BasicObject> implements BaseService<BasicObject> {

    @Resource
    private BasicObjectMapper basicObjectMapper;

    @Override
    public BaseDao<BasicObject> getRepository() {
        return basicObjectMapper;
    }

}
