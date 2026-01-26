package com.hdwa.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.hdwa.constructionJidian.core.dto.*;
import com.hdwa.constructionJidian.core.entity.BasicObjectParam;
import com.hdwa.constructionJidian.core.entity.InfoPoint;
import com.hdwa.constructionJidian.core.mapper.InfoPointMapper;
import com.hdwa.constructionJidian.core.util.FileUtil;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.tool.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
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
        //根据项目id和点位id查询已经绑点的数组
        List<BasicObjectParam> basicObjectParams = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>()
                .eq(BasicObjectParam::getProjectId, projectId).eq(BasicObjectParam::getInfoPointId, infoPoint.getId()));
        if (!CollectionUtils.isEmpty(basicObjectParams)) {
            //查询出已绑点的id数组
            List<String> ids = basicObjectParams.stream().map(BasicObjectParam::getId).collect(Collectors.toList());
            //把已绑点的点位id更换为新的点位id
            LambdaUpdateChainWrapper<BasicObjectParam> lambdaUpdateWrapper = basicObjectParamService.lambdaUpdate();
            lambdaUpdateWrapper.set(BasicObjectParam::getInfoPointId, idStr).in(BasicObjectParam::getId, ids).update();
        }
        //保存infoPoint
        infoPoint.setId(idStr);
        infoPoint.setProjectId(projectId);
        this.save(infoPoint);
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
     * 通过参数导出excel
     */
    public void exportExcel(String projectId, String classCode, String code, String name, HttpServletResponse res) {
        InfoPointDto infoPointDto = new InfoPointDto();
        infoPointDto.setProjectId(projectId);
        infoPointDto.setClassCode(classCode);
        infoPointDto.setCode(code);
        infoPointDto.setName(name);
        List<InfoPoint> list = infoPointMapper.queryByInfoPointDto(infoPointDto);
        //导出的excel的名称
        String fileName = "点位";
        FileUtil.exportExcel(list, fileName + ("导入时仅导入修改数据"), fileName, InfoPoint.class, fileName + projectId + ".xlsx", res);
    }

    /**
     * excel导入
     *
     * @param list
     * @throws Exception
     */
    public JsonResult importExcel(List<InfoPoint> list, String projectId) {
        int size = list.size();
        log.info("从Excel导入数据到数据库的数量为 ：{}", size);
        // 申请提示返回对象
        StringBuffer lastMsg = new StringBuffer();
        lastMsg.append("共计【" + size + "】条！");
        // 当前行索引
        int successIndex = 0;
        for (InfoPoint infoPoint : list) {
            try {
                if ("0".equals(infoPoint.getProjectId())) {
                    updateInfoPointAndObjectParam(infoPoint, projectId);
                } else {
                    this.update(infoPoint);
                }
                successIndex++;
            } catch (Exception e) {
                log.error("保存数据失败", e);
            }
        }
        // 返回提示
        if (successIndex == list.size()) {
            lastMsg.append("导入成功【" + successIndex + "】条！");
        } else {
            if (successIndex == list.size()) {
                lastMsg.append("导入成功【" + successIndex + "】条！");
            } else {
                lastMsg.append("注：导入失败【" + (list.size() - successIndex) + "】条！导入成功【" + successIndex + "】条！");
            }
        }
        // 返回结果
        return JsonResult.Success(lastMsg.toString());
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

    /**
     * 获取一个广场的对象安装位置
     *
     * @param projectId
     * @return
     */
    public Map<String, String> getMountSiteList(String projectId) {
        List<MountSiteDto> list = infoPointMapper.getMountSiteList(projectId);
        return list.stream()
                .collect(Collectors.toMap(
                        MountSiteDto::getObjectId,
                        MountSiteDto::getOutParamId,
                        (a, b) -> a
                ));
    }
}
