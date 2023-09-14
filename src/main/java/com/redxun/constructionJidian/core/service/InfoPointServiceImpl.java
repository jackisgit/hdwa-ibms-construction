package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.AllInfoPointDto;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.mapper.InfoPointMapper;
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
 *
 * @author 孙率众
 */
@Service
@Slf4j
public class InfoPointServiceImpl extends SuperServiceImpl<InfoPointMapper, InfoPoint> implements BaseService<InfoPoint> {

    @Resource
    private InfoPointMapper infoPointMapper;

    @Override
    public BaseDao<InfoPoint> getRepository() {
        return infoPointMapper;
    }

    public List<BasicObjectParamVo> queryAllPoint(AllInfoPointDto allInfoPointDto) {
        return infoPointMapper.queryAllPoint(allInfoPointDto);
    }

    public Integer countAllPoint(AllInfoPointDto allInfoPointDto) {
        return infoPointMapper.countAllPoint(allInfoPointDto);
    }

    /**
     * 根据参数获取信息点（筛选项目id）
     * 线搜索
     *
     * @return
     */
    public List<InfoPoint> listByEntity(InfoPoint infoPoint) {
        //赋值给新对象，防止set污染源对象
        InfoPoint infoPointParam = new InfoPoint();
        BeanUtils.copyProperties(infoPoint, infoPointParam);
        //先查询有projectId的
        List<InfoPoint> listProject = list(new LambdaQueryWrapper<InfoPoint>().setEntity(infoPointParam));
        //然后优先使用有projectId的点位覆盖projectId为0的点位
        infoPointParam.setProjectId("0");
        final LambdaQueryWrapper<InfoPoint> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.setEntity(infoPointParam);
        //如果列表为空则查询项目id为0的；如果列表不为空则需要查询项目id为0且code重复的数据
        if (!CollectionUtils.isEmpty(listProject)) {
            List<String> listCode = new ArrayList<>();
            for (int i = 0; i < listProject.size(); i++) {
                listCode.add(listProject.get(i).getCode());
            }
            lambdaQueryWrapper.notIn(InfoPoint::getCode, listCode);
        }
        List<InfoPoint> listNoProject = list(lambdaQueryWrapper);
        listNoProject.addAll(listProject);
        return listNoProject;
    }

}
