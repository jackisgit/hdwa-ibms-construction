package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.AllInfopointDto;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.mapper.InfopointMapper;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * [信息点定义表]业务服务类
 */
@Service
@Slf4j
public class InfopointServiceImpl extends SuperServiceImpl<InfopointMapper, Infopoint> implements BaseService<Infopoint> {

    @Resource
    private InfopointMapper infopointMapper;

    @Override
    public BaseDao<Infopoint> getRepository() {
        return infopointMapper;
    }

    public List<BasicObjectParamVo> queryAllPoint(AllInfopointDto allInfopointDto) {
        return infopointMapper.queryAllPoint(allInfopointDto);
    }

    public Integer countAllPoint(AllInfopointDto allInfopointDto) {
        return infopointMapper.countAllPoint(allInfopointDto);
    }

    /**
     * 根据参数获取信息点（筛选项目id）
     * 线搜索
     *
     * @return
     */
    public List<Infopoint> listByEntity(Infopoint infopoint) {
        //赋值给新对象，防止set污染源对象
        Infopoint infopointParam = new Infopoint();
        BeanUtils.copyProperties(infopoint, infopointParam);
        //先查询有projectId的
        List<Infopoint> listProject = list(new LambdaQueryWrapper<Infopoint>().setEntity(infopointParam));
        //然后优先使用有projectId的点位覆盖projectId为0的点位
        infopointParam.setProjectId("0");
        final LambdaQueryWrapper<Infopoint> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.setEntity(infopointParam);
        //如果列表为空则查询项目id为0的；如果列表不为空则需要查询项目id为0且code重复的数据
        if (!CollectionUtils.isEmpty(listProject)) {
            List<String> listCode = new ArrayList<>();
            for (int i = 0; i < listProject.size(); i++) {
                listCode.add(listProject.get(i).getCode());
            }
            lambdaQueryWrapper.notIn(Infopoint::getCode, listCode);
        }
        List<Infopoint> listNoProject = list(lambdaQueryWrapper);
        listNoProject.addAll(listProject);
        return listNoProject;
    }

}
