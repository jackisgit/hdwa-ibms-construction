package com.redxun.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.BasicSystemMapper;
import com.redxun.constructionJidian.core.vo.ObjectVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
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
     * @return
     */
    public JsonPageResult list(QueryData queryData) {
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
            List<ObjectVo> list = new ArrayList<>();
            for (BasicSystem basicSystem : page.getRecords()) {
                ObjectVo objectVo = buildObjectVo(basicSystem);
                if (!ObjectUtils.isEmpty(objectVo)) {
                    list.add(objectVo);
                }
            }
            Page<ObjectVo> pageObjectVo = new Page();
            BeanUtils.copyProperties(page, pageObjectVo);
            pageObjectVo.setRecords(list);
            jsonResult.setPageData(pageObjectVo);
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
            List<ObjectVo> list = new ArrayList<>();
            for (BasicSystem basicSystem : basicSystems) {
                ObjectVo objectVo = buildObjectVo(basicSystem);
                if (!ObjectUtils.isEmpty(objectVo)) {
                    list.add(objectVo);
                }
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
    private ObjectVo buildObjectVo(BasicSystem basicSystem) {
        //对象基础信息开始
        ObjectVo objectVo = new ObjectVo();
        BeanUtils.copyProperties(basicSystem, objectVo);
        List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                .eq(SystemEquipmentType::getClassCode, objectVo.getClassCode()));
        if (!CollectionUtils.isEmpty(list)) {
            objectVo.setClassName(list.get(0).getName());
        }
        //对象动态态信息结束
        objectVo.setInfopoint(basicObjectParamService.buildParamOrInfoPoint(
                basicSystem.getProjectId(), objectVo.getId(), objectVo.getClassCode()));
        return objectVo;
    }
}
