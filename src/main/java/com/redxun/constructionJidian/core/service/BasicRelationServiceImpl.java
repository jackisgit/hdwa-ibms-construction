package com.redxun.constructionJidian.core.service;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.mapper.BasicRelationMapper;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.RelationCountVo;
import com.redxun.constructionJidian.core.vo.RelationDetailVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [w_basic_relation]业务服务类
 */
@Slf4j
@Service
public class BasicRelationServiceImpl extends SuperServiceImpl<BasicRelationMapper, BasicRelation> implements BaseService<BasicRelation> {

    @Resource
    private BasicRelationMapper basicRelationMapper;

    @Autowired
    private SpaceClient spaceClient;

    @Override
    public BaseDao<BasicRelation> getRepository() {
        return basicRelationMapper;
    }


    /**
     * 根据项目id按照关系类型进行分组
     *
     * @param projectId
     * @return
     */
    public List<RelationCountVo> groupByRelCode(String projectId) {
        List<RelationCountVo> list = basicRelationMapper.groupByRelCode(projectId);
        return list;
    }

    /**
     * 根据关系类型获取列表
     *
     * @param projectId 项目id
     * @param relCode   关系类型
     * @return
     */
    public List<RelationDetailVo> listByProjectIdAndRelCode(String projectId, String relCode, String objFrom, String objTo) {
        //查询项目构建-机电（本项目）的对象数据
        List<BasicRelation> list = list(new LambdaQueryWrapper<BasicRelation>()
                .eq(StringUtils.isNotBlank(projectId), BasicRelation::getProjectId, projectId)
                .eq(StringUtils.isNotBlank(relCode), BasicRelation::getRelCode, relCode)
                .eq(StringUtils.isNotBlank(objFrom), BasicRelation::getObjFrom, objFrom)
                .eq(StringUtils.isNotBlank(objTo), BasicRelation::getObjTo, objTo)
                .eq(BasicRelation::getStatus, 0));
        // todo 本项目和中台项目构建数据集取合集

        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        List<RelationDetailVo> data = new ArrayList<>();
        for (BasicRelation basicRelation : list) {
            // todo 查询中台项目构建的对象数据
            Map<String, String> mapFrom = new HashMap<>();
            mapFrom.put("jdId", basicRelation.getObjFrom());
            final JsonPageResult jsonPageResultFrom = spaceClient.getSpaceByJdId(mapFrom);

            Map<String, String> mapTo = new HashMap<>();
            mapTo.put("jdId", basicRelation.getObjTo());
            final JsonPageResult jsonPageResultTo = spaceClient.getSpaceByJdId(mapTo);

            // todo 根据类型查询项目、建筑、空间、楼层、系统、设备等显示名称、类型等显示数据。
            RelationDetailVo relationDetailVo = RelationDetailVo.basicRelation2RelationDetail(basicRelation);
            data.add(relationDetailVo);
        }
        return data;
    }

    /**
     * excel导入
     *
     * @param file 文件
     * @throws Exception
     */
    public JsonResult importExcel(MultipartFile file, String projectId) {
        // 先将excel数据转换为list集合数据
        List<RelationDetailVo> list = FileUtil.importExcel(file, 1, 1, RelationDetailVo.class);
        log.info("从Excel导入数据到数据库的详细为 ：{}", JSONObject.toJSONString(list));
        if (CollectionUtils.isEmpty(list)) {
            return JsonResult.Fail("Excel数据为空，excel转化失败！");
        }

        // 申请提示返回对象
        StringBuffer lastMsg = new StringBuffer();
        lastMsg.append("共计【" + list.size() + "】条！");

        // 当前行索引
        int successIndex = 0;
        BasicRelation basicRelation = new BasicRelation();

        for (RelationDetailVo relationDetailVo : list) {
            BeanUtils.copyProperties(relationDetailVo, basicRelation);
            if (StringUtils.isEmpty(basicRelation.getId())) {
                Snowflake snowflake = IdUtil.getSnowflake(1, 1);
                basicRelation.setId(snowflake.nextIdStr());
                basicRelation.setStatus(0);
                basicRelation.setProjectId(projectId);
            }
            try {
                saveOrUpdate(basicRelation);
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

}
