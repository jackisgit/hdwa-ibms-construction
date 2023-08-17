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
import com.redxun.common.tool.IdGenerator;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.entity.Collector;
import com.redxun.constructionJidian.core.entity.ConstructionMapping;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.mapper.BasicObjectParamMapper;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.BasicObjectParamExcelVo;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [对象点位（系统、空间、设备）]业务服务类
 */
@Slf4j
@Service
public class BasicObjectParamServiceImpl extends SuperServiceImpl<BasicObjectParamMapper, BasicObjectParam> implements BaseService<BasicObjectParam> {

    @Resource
    private BasicObjectParamMapper basicObjectParamMapper;

    @Autowired
    private InfopointServiceImpl infopointService;

    @Autowired
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Autowired
    private CollectorServiceImpl collectorService;

    @Autowired
    private BasicSystemServiceImpl basicSystemService;

    @Autowired
    private SpaceClient spaceClient;

    @Autowired
    private ConstructionMappingServiceImpl constructionMappingService;


    @Override
    public BaseDao<BasicObjectParam> getRepository() {
        return basicObjectParamMapper;
    }

    /**
     * excel导入
     *
     * @param file 文件
     * @throws Exception
     */
    public JsonResult importExcel(MultipartFile file) {
        // 先将excel数据转换为list集合数据
        List<BasicObjectParamExcelVo> list = FileUtil.importExcel(file, 1, 1, BasicObjectParamExcelVo.class);
        log.info("从Excel导入数据到数据库的详细为 ：{}", JSONObject.toJSONString(list));
        if (CollectionUtils.isEmpty(list)) {
            return JsonResult.Fail("Excel数据为空，excel转化失败！");
        }

        // 申请提示返回对象
        StringBuffer lastMsg = new StringBuffer();
        lastMsg.append("共计【" + list.size() + "】条！");

        // 当前行索引
        int successIndex = 0;
        BasicObjectParam basicObjectParam = new BasicObjectParam();
        for (BasicObjectParamExcelVo basicObjectParamExcelVo : list) {
            BeanUtils.copyProperties(basicObjectParamExcelVo, basicObjectParam);
            if (StringUtils.isEmpty(basicObjectParam.getId())) {
                basicObjectParam.setId(IdGenerator.getIdStr());
            }
            try {
                saveOrUpdate(basicObjectParam);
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
     * 通过参数导出excel
     *
     * @param res
     */
    public void exportExcelByParam(QueryData queryData, String collectorCode, String paramName, HttpServletResponse res) {
        List<BasicObjectParamExcelVo> data = new ArrayList<>();
        final String objType = queryData.getParams().get("objType");
        final JsonPageResult jsonPageResult;
        if ("system".equals(objType)) {
            jsonPageResult = basicSystemService.list(queryData, false);
        } else {
            jsonPageResult = spaceClient.getSpacePage(queryData);
            log.info("调用中台列表接口返回：{}", JSONObject.toJSONString(jsonPageResult));
        }
        if (!jsonPageResult.getSuccess()) {
            return;
        }
        List list = jsonPageResult.getResult().getData();
        if (!CollectionUtils.isEmpty(list)) {
            for (Object obj : list) {
                JSONObject jsonObject = (JSONObject) JSON.toJSON(obj);
                String id = jsonObject.getString("id");
                String localName = jsonObject.getString("localName");
                String projectId = jsonObject.getString("jdProjectId");
                String classCode = jsonObject.getString("classCode");
                if (StringUtils.isNotBlank(classCode)) {
                    List<ConstructionMapping> constructionMappingList = constructionMappingService.list(
                            new LambdaQueryWrapper<ConstructionMapping>().eq(ConstructionMapping::getConstructionCode, classCode));
                    if (!CollectionUtils.isEmpty(constructionMappingList)) {
                        classCode = constructionMappingList.get(0).getClassCode();
                    }
                }
                Infopoint infopointEntity = new Infopoint();
                infopointEntity.setClassCode(classCode);
                infopointEntity.setProjectId(projectId);
                infopointEntity.setContructionShow(1);
                infopointEntity.setCode(paramName);
                final List<BasicObjectParamVo> basicObjectParamList = buildBasicObjectParamVo(infopointEntity, id, collectorCode);
                if (CollectionUtils.isEmpty(basicObjectParamList)) {
                    continue;
                }
                for (BasicObjectParamVo basicObjectParam : basicObjectParamList) {
                    BasicObjectParamExcelVo basicObjectParamExcelVo = new BasicObjectParamExcelVo();
                    BeanUtils.copyProperties(basicObjectParam, basicObjectParamExcelVo);
                    basicObjectParamExcelVo.setObjectName(localName);
                    basicObjectParamExcelVo.setParamCnName(basicObjectParam.getName());
                    data.add(basicObjectParamExcelVo);
                }
            }
        }
        //导出的excel的名称
        String fileName = "对象点位";
        FileUtil.exportExcel(data, fileName, fileName, BasicObjectParamExcelVo.class, fileName + System.currentTimeMillis() + ".xlsx", res);
    }

    /**
     * 构建参数和信息点分组（静态、动态）显示
     *
     * @param projectId
     * @param id
     * @param classCode
     * @return
     */
    public Map<String, List<BasicObjectParamVo>> buildParamOrInfoPoint(String projectId, String id, String classCode) {
        Map<String, List<BasicObjectParamVo>> objectVoInfopointVo = new HashMap<>();
        Infopoint infopointEntity = new Infopoint();
        infopointEntity.setClassCode(classCode);
        infopointEntity.setProjectId(projectId);
        infopointEntity.setContructionShow(1);
        //对象静态信息开始
        //查询infopoint中的信息点
        infopointEntity.setType(1);
        objectVoInfopointVo.put("static", buildBasicObjectParamVo(infopointEntity, id, null));
        //对象静态信息结束

        //对象动态态信息开始
        infopointEntity.setType(2);
        objectVoInfopointVo.put("dynamic", buildBasicObjectParamVo(infopointEntity, id, null));
        //对象动态信息结束
        return objectVoInfopointVo;
    }

    /**
     * 构建参数和信息点
     *
     * @param infopointParam 信息点对象
     * @param objectId       对象id
     * @param collectorCode  采集器编号
     * @return
     */
    public List<BasicObjectParamVo> buildBasicObjectParamVo(Infopoint infopointParam, String objectId, String collectorCode) {
        List<BasicObjectParamVo> basicObjectParamVoList = new ArrayList<>();
        if (StringUtils.isNotBlank(objectId) && StringUtils.isNotBlank(collectorCode)) {
            BasicObjectParam basicObjectParamParam = new BasicObjectParam();
            basicObjectParamParam.setObjectId(objectId);
            basicObjectParamParam.setCollectorCode(collectorCode);
            basicObjectParamParam.setParamName(infopointParam.getCode());
            List<BasicObjectParam> basicObjectParamList = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>().setEntity(basicObjectParamParam));
            if (CollectionUtils.isEmpty(basicObjectParamList)) {
                return null;
            }
            for (BasicObjectParam basicObjectParam : basicObjectParamList) {
                BasicObjectParamVo basicObjectParamVo = new BasicObjectParamVo();
                BeanUtils.copyProperties(basicObjectParam, basicObjectParamVo);
                basicObjectParamVoList.add(basicObjectParamVo);
            }
        } else {
            List<Infopoint> infopointList = infopointService.listByEntity(infopointParam);
            for (Infopoint infopoint : infopointList) {
                BasicObjectParamVo basicObjectParamVo = new BasicObjectParamVo();
                //如果已绑定点位为空则都为待绑定点位，直接使用infopoint对象；
                //如果不为空则为已经绑点点位，需要使用infopoint和basicObjectParamList的第一条
                BeanUtils.copyProperties(infopoint, basicObjectParamVo);
                basicObjectParamVo.setParamId(infopoint.getGnh());
                basicObjectParamVo.setParamName(infopoint.getCode());
                List<BasicObjectParam> basicObjectParamList = null;
                if (StringUtils.isNotBlank(objectId)) {
                    BasicObjectParam basicObjectParam = new BasicObjectParam();
                    basicObjectParam.setObjectId(objectId);
                    basicObjectParam.setParamName(infopoint.getCode());
                    basicObjectParamList = basicObjectParamService.list(new LambdaQueryWrapper<BasicObjectParam>().setEntity(basicObjectParam));
                }
                if (!CollectionUtils.isEmpty(basicObjectParamList)) {
                    BeanUtils.copyProperties(basicObjectParamList.get(0), basicObjectParamVo);
                } else {
                    //清空infopoint复制过来的id
                    basicObjectParamVo.setId(null);
                }
                //如果点位的编码为采集器（collectorCode），则查询数据库获取下拉列表
                if ("collectorCode".equals(basicObjectParamVo.getParamName())) {
                    List<Collector> collectorList = collectorService.list(
                            new LambdaQueryWrapper<Collector>().eq(Collector::getProjectId, infopointParam.getProjectId()));
                    basicObjectParamVo.setDataSource(JSONObject.toJSONString(collectorList));
                }
                basicObjectParamVoList.add(basicObjectParamVo);
            }
        }
        return basicObjectParamVoList;
    }

}
