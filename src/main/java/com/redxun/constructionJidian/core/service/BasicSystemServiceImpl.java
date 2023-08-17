package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPage;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import com.redxun.constructionJidian.core.entity.Infopoint;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.BasicSystemMapper;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import com.redxun.constructionJidian.core.vo.ObjectInfopointListVo;
import com.redxun.constructionJidian.core.vo.ObjectInfopointVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * [系统表]业务服务类
 */
@Slf4j
@Service
public class BasicSystemServiceImpl extends SuperServiceImpl<BasicSystemMapper, BasicSystem> implements BaseService<BasicSystem> {

    @Resource
    private BasicSystemMapper basicSystemMapper;

    @Autowired
    private SystemEquipmentTypeServiceImpl systemEquipmentTypeService;

    @Autowired
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Override
    public BaseDao<BasicSystem> getRepository() {
        return basicSystemMapper;
    }

    /**
     * 分页获取数据
     *
     * @param queryData     查询条件
     * @param showInfoPoint 是否显示信息点
     * @return
     */
    public JsonPageResult list(QueryData queryData, boolean showInfoPoint) {
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            //参数转换
            Map<String, String> params = queryData.getParams();
            String classCode = params.get("classCode");
            String projectId = params.get("projectId");
            String localId = params.get("localId");
            String localName = params.get("localName");
            Page<BasicSystem> page = new Page(queryData.getPageNo(), queryData.getPageSize());
            page = this.page(page, new LambdaQueryWrapper<BasicSystem>().eq(BasicSystem::getStatus, 0)
                    .eq(StringUtils.isNotEmpty(projectId), BasicSystem::getProjectId, projectId)
                    .eq(StringUtils.isNotEmpty(classCode), BasicSystem::getClassCode, classCode)
                    .like(StringUtils.isNotEmpty(localId), BasicSystem::getLocalId, localId)
                    .like(StringUtils.isNotEmpty(localName), BasicSystem::getLocalName, localName)
            );
            List<ObjectInfopointListVo> list = new ArrayList<>();
            for (BasicSystem basicSystem : page.getRecords()) {
                ObjectInfopointListVo objectInfopointListVo = new ObjectInfopointListVo();
                if (showInfoPoint) {
                    objectInfopointListVo = buildObjectListVo(basicSystem);
                } else {
                    BeanUtils.copyProperties(basicSystem, objectInfopointListVo);
                }
                list.add(objectInfopointListVo);
            }
            Page<ObjectInfopointListVo> objectInfopointListVoPage = new Page();
            BeanUtils.copyProperties(page, objectInfopointListVoPage);
            objectInfopointListVoPage.setRecords(list);
            jsonResult.setPageData(objectInfopointListVoPage);
            int allCount = this.count(new LambdaQueryWrapper<BasicSystem>()
                    .eq(StringUtils.isNotEmpty(projectId), BasicSystem::getProjectId, projectId)
                    .eq(BasicSystem::getStatus, 0)
            );
            Map<String, Object> map = new HashMap<>();
            map.put("allCount", allCount);
            jsonResult.getResult().setSummaryMap(map);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
        return jsonResult;
    }

    /**
     * 分页获取数据（切换视图）
     *
     * @return
     */
    public JsonPageResult listSwitchViews(QueryData queryData, String collectorCode, String paramName) {
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            //参数转换
            Map<String, String> params = queryData.getParams();
            String projectId = params.get("projectId");
            String classCode = params.get("classCode");
            String localId = params.get("localId");
            String localName = params.get("localName");
            final List<BasicSystem> data = this.list(new LambdaQueryWrapper<BasicSystem>()
                    .eq(StringUtils.isNotBlank(projectId), BasicSystem::getProjectId, projectId).eq(BasicSystem::getStatus, 0)
                    .eq(StringUtils.isNotBlank(classCode), BasicSystem::getClassCode, classCode)
                    .like(StringUtils.isNotBlank(localId), BasicSystem::getLocalId, localId)
                    .like(StringUtils.isNotBlank(localName), BasicSystem::getLocalName, localName)
            );

            List<ObjectInfopointVo> list = new ArrayList<>();
            for (BasicSystem basicSystem : data) {
                String objectId = basicSystem.getId();
                String basicSystemClassCode = basicSystem.getClassCode();
                String className = null;
                List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(
                        new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, basicSystemClassCode));
                if (!CollectionUtils.isEmpty(systemEquipmentTypes)) {
                    className = systemEquipmentTypes.get(0).getName();
                }
                Infopoint infopointEntity = new Infopoint();
                infopointEntity.setClassCode(basicSystemClassCode);
                infopointEntity.setProjectId(projectId);
                infopointEntity.setCode(paramName);
                infopointEntity.setContructionShow(1);
                final List<BasicObjectParamVo> basicObjectParamVoList = basicObjectParamService.buildBasicObjectParamVo(infopointEntity, objectId, collectorCode);
                if (CollectionUtils.isEmpty(basicObjectParamVoList)) {
                    continue;
                }
                for (BasicObjectParamVo infopoint : basicObjectParamVoList) {
                    ObjectInfopointVo objectInfopointVo = new ObjectInfopointVo();
                    objectInfopointVo.setId(objectId);
                    objectInfopointVo.setLocalId(basicSystem.getLocalId());
                    objectInfopointVo.setLocalName(basicSystem.getLocalName());
                    objectInfopointVo.setClassCode(basicSystem.getClassCode());
                    objectInfopointVo.setProjectId(projectId);
                    objectInfopointVo.setClassCode(classCode);
                    objectInfopointVo.setClassName(className);
                    objectInfopointVo.setInfopoint(infopoint);
                    list.add(objectInfopointVo);
                }
            }
            final Integer pageNo = queryData.getPageNo();
            final Integer pageSize = queryData.getPageSize();
            // 记录总数
            Integer count = list.size();
            // 页数
            Integer pageCount;
            if (count % pageSize == 0) {
                pageCount = count / pageSize;
            } else {
                pageCount = count / pageSize + 1;
            }
            int fromIndex; // 开始索引
            int toIndex; // 结束索引
            if (!pageCount.equals(pageNo + 1)) {
                fromIndex = pageNo * pageSize;
                toIndex = fromIndex + pageSize;
                if (toIndex > count) {
                    fromIndex = (pageNo - 1) * pageSize;
                    toIndex = count;
                }
            } else {
                fromIndex = pageNo * pageSize;
                toIndex = count;
            }
            List<ObjectInfopointVo> pageList = list.subList(fromIndex, toIndex);
            final JsonPage jsonPage = new JsonPage(new Page());
            jsonPage.setPageNo(Long.valueOf(pageNo));
            jsonPage.setPageSize(Long.valueOf(pageSize));
            jsonPage.setTotalPage(Long.valueOf(pageCount));
            jsonPage.setTotalCount(Long.valueOf(count));
            jsonPage.setData(pageList);

            int allCount = this.count(new LambdaQueryWrapper<BasicSystem>().eq(BasicSystem::getStatus, 0)
                    .eq(StringUtils.isNotEmpty(projectId), BasicSystem::getProjectId, projectId)
            );
            Map<String, Object> map = new HashMap<>();
            map.put("allCount", allCount);
            jsonPage.setSummaryMap(map);
            jsonPageResult.setResult(jsonPage);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonPageResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonPageResult.setMessage("查询失败");
        }
        return jsonPageResult;
    }

    /**
     * 根据ids（逗号分隔）获取数据
     *
     * @param ids
     * @return
     */
    public JsonResult getByIds(String ids) {
        JsonResult jsonResult = new JsonResult();
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            List<String> listId = Arrays.asList(ids.split(","));
            List<BasicSystem> basicSystems = listByIds(listId);
            List<ObjectInfopointListVo> list = new ArrayList<>();
            for (BasicSystem basicSystem : basicSystems) {
                ObjectInfopointListVo objectInfopointListVo = buildObjectListVo(basicSystem);
                list.add(objectInfopointListVo);
            }
            jsonResult.setData(list);
            jsonResult.setMessage("查询成功");
            jsonResult.setShow(false);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
        return jsonResult;

    }


    /**
     * 组装对象视图实体
     *
     * @param basicSystem
     * @return
     */
    private ObjectInfopointListVo buildObjectListVo(BasicSystem basicSystem) {
        //对象基础信息开始
        ObjectInfopointListVo objectInfopointListVo = new ObjectInfopointListVo();
        BeanUtils.copyProperties(basicSystem, objectInfopointListVo);
        List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                .eq(SystemEquipmentType::getClassCode, objectInfopointListVo.getClassCode()));
        if (!CollectionUtils.isEmpty(list)) {
            objectInfopointListVo.setClassName(list.get(0).getName());
        }
        //对象动态态信息结束
        objectInfopointListVo.setInfopoint(basicObjectParamService.buildParamOrInfoPoint(
                basicSystem.getProjectId(), objectInfopointListVo.getId(), objectInfopointListVo.getClassCode()));
        return objectInfopointListVo;
    }

}
