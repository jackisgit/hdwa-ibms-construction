package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.mapper.InfopointMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * [信息点定义表]业务服务类
 */
@Service
public class InfopointServiceImpl extends SuperServiceImpl<InfopointMapper, Infopoint> implements BaseService<Infopoint> {

    @Resource
    private InfopointMapper infopointMapper;

    @Override
    public BaseDao<Infopoint> getRepository() {
        return infopointMapper;
    }


    /**
     * 根据参数获取信息点（筛选项目id）
     *
     * @param projectId
     * @param classCode
     * @param type      1静态，2动态
     * @return
     */
    public List<Infopoint> listByPrams(String projectId, String classCode, int type) {
        //先查询有projectId的，然后优先使用有projectId的点位覆盖projectId为的点位
        List<Infopoint> listProject = list(
                new LambdaQueryWrapper<Infopoint>().eq(Infopoint::getClassCode, classCode).eq(Infopoint::getContructionShow, "1")
                        .eq(Infopoint::getProjectId, projectId).eq(Infopoint::getType, type)
        );
        LambdaQueryWrapper<Infopoint> infopointLambdaQueryWrapper = new LambdaQueryWrapper<>();
        //如果列表为空则查询项目id为0的；如果列表不为空则需要查询项目id为0且code重复的数据
        if (CollectionUtils.isEmpty(listProject)) {
            infopointLambdaQueryWrapper.eq(Infopoint::getClassCode, classCode).eq(Infopoint::getContructionShow, "1")
                    .eq(Infopoint::getProjectId, "0").eq(Infopoint::getType, type);
        } else {
            List<String> listCode = new ArrayList<>();
            for (int i = 0; i < listProject.size(); i++) {
                listCode.add(listProject.get(i).getCode());
            }
            infopointLambdaQueryWrapper.eq(Infopoint::getClassCode, classCode).eq(Infopoint::getContructionShow, "1")
                    .eq(Infopoint::getProjectId, "0").eq(Infopoint::getType, type).notIn(Infopoint::getCode, listCode);
        }
        List<Infopoint> listNoProject = list(infopointLambdaQueryWrapper);
        listNoProject.addAll(listProject);
        return listNoProject;
    }

    public List<Infopoint> listByPrams(String projectId, String classCode) {
        //先查询有projectId的，然后优先使用有projectId的点位覆盖projectId为的点位
        List<Infopoint> listProject = list(
                new LambdaQueryWrapper<Infopoint>().eq(Infopoint::getClassCode, classCode).eq(Infopoint::getHuiyunShow, "1")
                        .eq(Infopoint::getProjectId, projectId)
        );
        LambdaQueryWrapper<Infopoint> infopointLambdaQueryWrapper = new LambdaQueryWrapper<>();
        //如果列表为空则查询项目id为0的；如果列表不为空则需要查询项目id为0且code重复的数据
        if (CollectionUtils.isEmpty(listProject)) {
            infopointLambdaQueryWrapper.eq(Infopoint::getClassCode, classCode).eq(Infopoint::getHuiyunShow, "1")
                    .eq(Infopoint::getProjectId, "0");
        } else {
            List<String> listCode = new ArrayList<>();
            for (int i = 0; i < listProject.size(); i++) {
                listCode.add(listProject.get(i).getCode());
            }
            infopointLambdaQueryWrapper.eq(Infopoint::getClassCode, classCode).eq(Infopoint::getHuiyunShow, "1")
                    .eq(Infopoint::getProjectId, "0").notIn(Infopoint::getCode, listCode);
        }
        List<Infopoint> listNoProject = list(infopointLambdaQueryWrapper);
        listNoProject.addAll(listProject);
        return listNoProject;
    }
}
