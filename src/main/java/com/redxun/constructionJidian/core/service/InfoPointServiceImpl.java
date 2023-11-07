package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.tool.IdGenerator;
import com.redxun.constructionJidian.core.dto.BasicObjectParamInfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointObjectParamDto;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.InfoPoint;
import com.redxun.constructionJidian.core.mapper.InfoPointMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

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
    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Override
    public BaseDao<InfoPoint> getRepository() {
        return infoPointMapper;
    }


    @Transactional(rollbackFor = Exception.class)
    public void updateInfoPointAndObjectParam(InfoPoint infoPoint, String projectId) {
        //新infoPoint表id
        String idStr = IdGenerator.getIdStr();
        //编辑已经绑定点位的数据，为新的infoPointId
        List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>()
                .eq(BasicObjectParam::getProjectId, projectId).eq(BasicObjectParam::getInfoPointId, infoPoint.getId()));
        if (CollectionUtils.isEmpty(basicObjectParams)) {
            return;
        }
        List<String> ids = basicObjectParams.stream().map(BasicObjectParam::getId).collect(Collectors.toList());
        LambdaUpdateChainWrapper<BasicObjectParam> lambdaUpdateWrapper = basicObjectParamService.lambdaUpdate();
        lambdaUpdateWrapper.set(BasicObjectParam::getInfoPointId, idStr).in(BasicObjectParam::getId, ids).update();
        infoPoint.setId(idStr);
        infoPoint.setProjectId(projectId);
        //保存infoPoint
        this.save(infoPoint);
//        //同步点位，暂时用不到，redis中存储的数据不含infoPoint的更改项
//        for (BasicObjectParam basicObjectParam : basicObjectParams) {
//            basicObjectParamService.buildParamDtoAndSend(basicObjectParam, false);
//        }
    }

    /**
     * 查询InfoPoint
     *
     * @param infoPointDto
     * @return
     */
    public List<InfoPoint> listByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.queryByInfoPointDto(infoPointDto);
    }

    /**
     * 计算数量InfoPoint
     *
     * @param infoPointDto
     * @return
     */
    public int countByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.countByInfoPointDto(infoPointDto);
    }

    /**
     * 获取所有id
     *
     * @param infoPointDto
     * @return
     */
    public List<String> listIdByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.queryIdByInfoPointDto(infoPointDto);
    }

    /**
     * 获取所有code
     *
     * @param infoPointDto
     * @return
     */
    public List<String> listCodeByInfoPointDto(InfoPointDto infoPointDto) {
        return infoPointMapper.queryCodeByInfoPointDto(infoPointDto);
    }

    /**
     * 获取InfoPointBasicObjectParamDto
     *
     * @param infoPointObjectParamDto
     * @return
     */
    public List<InfoPointBasicObjectParamDto> getInfoPointBasicObjectParamDto(InfoPointObjectParamDto infoPointObjectParamDto) {
        return infoPointMapper.getInfoPointBasicObjectParamDto(infoPointObjectParamDto);
    }

    /**
     * 获取BasicObjectParamInfoPointDto
     *
     * @param projectId
     * @param objectId
     * @param code
     * @return
     */
    public List<BasicObjectParamInfoPointDto> getBasicObjectParamInfoPointDto(String projectId, String objectId, String code) {
        return infoPointMapper.getBasicObjectParamInfoPointDto(projectId, objectId, code);
    }
}
