package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.*;
import com.redxun.constructionJidian.core.mapper.BasicObjectMapper;
import com.redxun.constructionJidian.core.vo.ObjectVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [对象实例表]业务服务类
 */
@Slf4j
@Service
public class BasicObjectServiceImpl extends SuperServiceImpl<BasicObjectMapper, BasicObject> implements BaseService<BasicObject> {

    @Resource
    private BasicObjectMapper basicObjectMapper;

    @Autowired
    private InfopointServiceImpl infopointService;

    @Autowired
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Autowired
    private ConstructionMappingServiceImpl constructionMappingService;

    @Autowired
    private SpaceClient spaceClient;

    @Autowired
    private CollectorServiceImpl collectorService;

    @Autowired
    private SystemEquipmentTypeServiceImpl systemEquipmentTypeService;

    @Override
    public BaseDao<BasicObject> getRepository() {
        return basicObjectMapper;
    }

    /**
     * 分页获取数据
     *
     * @return
     */
    public JsonPageResult listByParam(QueryData queryData) {
        Map<String, String> params = queryData.getParams();
        String classCode = params.get("classCode");
        String queryType = params.get("queryType");
        if (!StringUtils.isEmpty(classCode) && "1".equals(queryType)) {
            List<ConstructionMapping> spaceList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
            if (!CollectionUtils.isEmpty(spaceList)) {
                params.put("classCode", spaceList.get(0).getConstructionCode());
            }
        }
        JsonPageResult spacePage = spaceClient.getSpacePage(queryData);
        log.info(JSONObject.toJSONString(spacePage));
        if (!spacePage.getSuccess()) {
            log.error("调用接口失败");
            return spacePage;
        }
        List data = spacePage.getResult().getData();
        if (data.size() == 0) {
            log.error("接口返回列表为空");
            return spacePage;
        }
        List<ObjectVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectVo objectVo = buildObjectVo(obj);
            if (!ObjectUtils.isEmpty(objectVo)) {
                list.add(objectVo);
            }
        }
        spacePage.getResult().setData(list);
        return spacePage;
    }

    /**
     * 根据ids（逗号分隔）获取数据
     *
     * @param id
     * @return
     */
    public List<ObjectVo> getByIds(String id) {
        JsonResult jsonResult = spaceClient.getByIds(id);
        log.info(JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            log.error("调用接口失败");
            return null;
        }
        List data = (List) jsonResult.getData();
        if (data.size() == 0) {
            log.error("接口返回列表为空");
            return null;
        }
        List<ObjectVo> list = new ArrayList<>();
        for (Object obj : data) {
            ObjectVo objectVo = buildObjectVo(obj);
            if (!ObjectUtils.isEmpty(objectVo)) {
                list.add(objectVo);
            }
        }
        return list;
    }

    /**
     * 组装对象视图实体
     *
     * @param obj
     * @return
     */
    private ObjectVo buildObjectVo(Object obj) {
        //主对象
        JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
        String projectId = jsonObject.getString("jdProjectId");
        //主对象的从对象infos
        JSONObject infos = (JSONObject) JSON.toJSON(jsonObject.get("infos"));
        //对象基础信息开始
        ObjectVo objectVo = new ObjectVo();
        objectVo.setBuildingName(infos.getString("buildingName"));
        objectVo.setId(jsonObject.getString("id"));
        objectVo.setLocalId(jsonObject.getString("localId"));
        objectVo.setFloorName(infos.getString("floorName"));
        objectVo.setLocalName(jsonObject.getString("localName"));
        String classCode = jsonObject.getString("classCode");
        if (!StringUtils.isEmpty(classCode)) {
            List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                    new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
            if (CollectionUtils.isEmpty(constructionMappingList)) {
                List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, classCode));
                if(!CollectionUtils.isEmpty(list)){
                    objectVo.setClassName(list.get(0).getName());
                }
            } else {
                objectVo.setClassCode(constructionMappingList.get(0).getClassCode());
                objectVo.setClassName(constructionMappingList.get(0).getName());
            }
        }

        Map<String, List<ObjectVo.BasicObjectParamVo>> objectVoInfopointVo = new HashMap<>();
        //对象基础信息结束

        //对象静态信息开始
        //查询infopoint中的信息点
        List<Infopoint> infopointsStatic = infopointService.listByPrams(projectId, objectVo.getClassCode(), 1);
        if (!CollectionUtils.isEmpty(infopointsStatic)) {
            List<ObjectVo.BasicObjectParamVo> basicObjectParamVosStatic = new ArrayList<>();
            for (Infopoint infopoint : infopointsStatic) {
                ObjectVo.BasicObjectParamVo basicObjectParamVo = new ObjectVo.BasicObjectParamVo();
                List<BasicObjectParam> basicObjectParamList = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>()
                        .eq(BasicObjectParam::getObjectId, objectVo.getId()).eq(BasicObjectParam::getParamName, infopoint.getCode())
                );
                //如果已绑定点位为空则都为待绑定点位，直接使用infopoint对象；
                //如果不为空则为已经绑点点位，需要使用infopoint和basicObjectParamList的第一条
                BeanUtils.copyProperties(infopoint, basicObjectParamVo);
                basicObjectParamVo.setParamId(infopoint.getGnh());
                basicObjectParamVo.setParamName(infopoint.getCode());
                if (!CollectionUtils.isEmpty(basicObjectParamList)) {
                    BeanUtils.copyProperties(basicObjectParamList.get(0), basicObjectParamVo);
                } else {
                    //清空infopoint复制过来的id
                    basicObjectParamVo.setId(null);
                }
                //如果点位的编码为采集器（collectorCode），则查询数据库获取下拉列表
                if ("collectorCode".equals(basicObjectParamVo.getParamName())) {
                    List<Collector> collectorList = collectorService.list(
                            new LambdaQueryWrapper<Collector>().eq(Collector::getProjectId, projectId));
                    basicObjectParamVo.setDataSource(JSONObject.toJSONString(collectorList));
                }
                basicObjectParamVosStatic.add(basicObjectParamVo);
            }
            objectVoInfopointVo.put("static", basicObjectParamVosStatic);
        }
        //对象静态信息结束

        //对象动态态信息开始
        List<Infopoint> infopointsDynamic = infopointService.listByPrams(projectId, objectVo.getClassCode(), 2);
        if (!CollectionUtils.isEmpty(infopointsDynamic)) {
            List<ObjectVo.BasicObjectParamVo> basicObjectParamVosDynamic = new ArrayList<>();
            for (Infopoint infopoint : infopointsDynamic) {
                ObjectVo.BasicObjectParamVo basicObjectParamVo = new ObjectVo.BasicObjectParamVo();
                List<BasicObjectParam> basicObjectParamList = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>()
                        .eq(BasicObjectParam::getObjectId, objectVo.getId()).eq(BasicObjectParam::getParamName, infopoint.getCode())
                );
                //如果已绑定点位为空则都为待绑定点位，直接使用infopoint对象；
                //如果不为空则为已经绑点点位，需要使用infopoint和basicObjectParamList的第一条
                BeanUtils.copyProperties(infopoint, basicObjectParamVo);
                basicObjectParamVo.setParamId(infopoint.getGnh());
                basicObjectParamVo.setParamName(infopoint.getCode());
                if (!CollectionUtils.isEmpty(basicObjectParamList)) {
                    BeanUtils.copyProperties(basicObjectParamList.get(0), basicObjectParamVo);
                } else {
                    //清空infopoint复制过来的id
                    basicObjectParamVo.setId(null);
                }
                basicObjectParamVosDynamic.add(basicObjectParamVo);
            }
            objectVoInfopointVo.put("dynamic", basicObjectParamVosDynamic);
        }
        //对象动态态信息结束
        objectVo.setInfopoint(objectVoInfopointVo);
        return objectVo;
    }
}
