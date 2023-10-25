package com.redxun.constructionJidian.core.service;

import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.BasicObjectParamInfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointObjectParamDto;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.mapper.InfoPointMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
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

//    /**
//     * 根据参数获取信息点（筛选项目id）
//     * 线搜索
//     *
//     * @return
//     */
//    public List<InfoPoint> listByEntity(InfoPoint infoPoint) {
//        //赋值给新对象，防止set污染源对象
//        InfoPoint infoPointParam = new InfoPoint();
//        BeanUtils.copyProperties(infoPoint, infoPointParam);
//        //先查询有projectId的
//        List<InfoPoint> listProject = list(new LambdaQueryWrapper<InfoPoint>().setEntity(infoPointParam));
//        //然后优先使用有projectId的点位覆盖projectId为0的点位
//        infoPointParam.setProjectId("0");
//        final LambdaQueryWrapper<InfoPoint> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//        lambdaQueryWrapper.setEntity(infoPointParam);
//        //如果列表为空则查询项目id为0的；如果列表不为空则需要查询项目id为0且code重复的数据
//        if (!CollectionUtils.isEmpty(listProject)) {
//            List<String> listCode = new ArrayList<>();
//            for (int i = 0; i < listProject.size(); i++) {
//                listCode.add(listProject.get(i).getCode());
//            }
//            lambdaQueryWrapper.notIn(InfoPoint::getCode, listCode);
//        }
//        List<InfoPoint> listNoProject = list(lambdaQueryWrapper);
//        listNoProject.addAll(listProject);
//        return listNoProject;
//    }

    public List<InfoPoint> listByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.queryByInfoPointDto(infoPointDto);
    }

    public int countByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.countByInfoPointDto(infoPointDto);
    }

    public List<String> listIdByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.queryIdByInfoPointDto(infoPointDto);
    }

    public List<String> listCodeByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.queryCodeByInfoPointDto(infoPointDto);
    }

    public List<InfoPointBasicObjectParamDto> getInfoPointBasicObjectParamDto(InfoPointObjectParamDto infoPointObjectParamDto) {
        return infoPointMapper.getInfoPointBasicObjectParamDto(infoPointObjectParamDto);
    }

    public List<BasicObjectParamInfoPointDto> getBasicObjectParamInfoPointDto(String projectId,String objectId) {
        return infoPointMapper.getBasicObjectParamInfoPointDto(projectId,objectId);
    }
}
