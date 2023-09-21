package com.redxun.constructionJidian.core.service;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.dto.ObjectDto;
import com.redxun.constructionJidian.core.dto.SystemDto;
import com.redxun.constructionJidian.core.entity.BasicRelation;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import com.redxun.constructionJidian.core.mapper.BasicRelationMapper;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.RelationCountVo;
import com.redxun.constructionJidian.core.vo.RelationDetailVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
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

    @Autowired
    private BasicSystemServiceImpl basicSystemService;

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
        List<RelationDetailVo> data = new ArrayList<>();
        //查询项目构建-机电（本项目）的对象数据
        List<BasicRelation> list = list(new LambdaQueryWrapper<BasicRelation>()
                .eq(StringUtils.isNotBlank(projectId), BasicRelation::getProjectId, projectId)
                .eq(StringUtils.isNotBlank(relCode), BasicRelation::getRelCode, relCode)
                .eq(StringUtils.isNotBlank(objFrom), BasicRelation::getObjFrom, objFrom)
                .eq(StringUtils.isNotBlank(objTo), BasicRelation::getObjTo, objTo)
                .eq(BasicRelation::getStatus, 0));
        if (!CollectionUtils.isEmpty(list)) {
            data.addAll(basicRelation2RelationDetailVo(list));
        }
        Map<String, String> map = new HashMap<>();
        map.put("jdProjectId", projectId);
        map.put("type", relCode);
        final JsonPageResult jsonPageResult = spaceClient.getSpacerRelationListByJdId(map);
        log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        if (jsonPageResult.getSuccess() && ObjectUtils.isNotEmpty(jsonPageResult.getData())) {
            List<Map<String, Object>> dataList = (List<Map<String, Object>>) jsonPageResult.getData();
            data.addAll(object2RelationDetailVo(dataList));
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

    /**
     * 关系转RelationDetailVo数组
     *
     * @param list
     * @return
     */
    public List<RelationDetailVo> basicRelation2RelationDetailVo(List<BasicRelation> list) {
        List<RelationDetailVo> data = new ArrayList<>();
        for (BasicRelation basicRelation : list) {
            data.add(getRelationDetailVo(basicRelation));
        }
        return data;
    }

    /**
     * 中台对象转RelationDetailVo数组
     *
     * @param list
     * @return
     */
    public List<RelationDetailVo> object2RelationDetailVo(List<Map<String, Object>> list) {
        List<RelationDetailVo> data = new ArrayList<>();
        for (Map<String, Object> map : list) {
            BasicRelation basicRelation = JSON.parseObject(JSON.toJSONString(map), BasicRelation.class);
            data.add(getRelationDetailVo(basicRelation));
        }
        return data;
    }

    /**
     * 构建getRelationDetailVo
     *
     * @param basicRelation
     * @return
     */
    private RelationDetailVo getRelationDetailVo(BasicRelation basicRelation) {
        //如果对象的id是以Sy开头则查询项目构建-机电数据库，否则查询中台数据
        final String objFrom = basicRelation.getObjFrom();
        final String objTo = basicRelation.getObjTo();
        ObjectDto objFromDto = buildObjectDto(objFrom);
        String fromName = null, fromType = null, toName = null, toType = null;
        if (ObjectUtils.isNotEmpty(objFromDto)) {
            fromName = objFromDto.getObjName();
            fromType = objFromDto.getObjType();
        }
        ObjectDto objToDto = buildObjectDto(objTo);
        if (ObjectUtils.isNotEmpty(objToDto)) {
            toName = objToDto.getObjName();
            toType = objToDto.getObjType();
        }
        RelationDetailVo relationDetailVo = RelationDetailVo
                .basicRelation2RelationDetail(basicRelation, fromName, fromType, toName, toType);
        return relationDetailVo;
    }

    /**
     * 构建buildObjectDto
     *
     * @param objectId
     * @return
     */
    public ObjectDto buildObjectDto(String objectId) {
        ObjectDto objectDto = null;
        if (objectId.startsWith("Sy")) {
            final BasicSystem basicSystem = basicSystemService.getById(objectId);
            if (ObjectUtils.isEmpty(basicSystem)) {
                return null;
            }
            objectDto = new ObjectDto();
            objectDto.setObjName(basicSystem.getLocalName());
            objectDto.setObjType("system");
        } else {
            final JsonResult jsonResult = spaceClient.getByIds(objectId);
            if (jsonResult.getSuccess() && ObjectUtils.isNotEmpty(jsonResult.getData())) {
                List<Map<String, Object>> mapList = (List<Map<String, Object>>) jsonResult.getData();
                objectDto = new ObjectDto();
                objectDto.setObjName(mapList.get(0).get("localName").toString());
                objectDto.setObjType(mapList.get(0).get("objType").toString());
            }
        }
        return objectDto;
    }

    /**
     * 根据对象id获取系统
     * @param objectId
     * @return
     */
    public SystemDto getSystemDtoByObjectId(String objectId) {
        return basicRelationMapper.getSystemDtoByObjectId(objectId);
    }
}
