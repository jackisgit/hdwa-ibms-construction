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
import com.redxun.constructionJidian.core.dto.InfoPointBasicObjectParamDto;
import com.redxun.constructionJidian.core.dto.InfoPointDto;
import com.redxun.constructionJidian.core.dto.InfoPointObjectParamDto;
import com.redxun.constructionJidian.core.entity.BasicSystem;
import com.redxun.constructionJidian.core.entity.SystemEquipmentType;
import com.redxun.constructionJidian.core.mapper.BasicSystemMapper;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointListVo;
import com.redxun.constructionJidian.core.vo.ObjectInfoPointVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * [系统表]业务服务类
 */
@Slf4j
@Service
public class BasicSystemServiceImpl extends SuperServiceImpl<BasicSystemMapper, BasicSystem> implements BaseService<BasicSystem> {

    @Resource
    private BasicSystemMapper basicSystemMapper;

    @Resource
    private SystemEquipmentTypeServiceImpl systemEquipmentTypeService;

    @Resource
    private BasicObjectParamServiceImpl basicObjectParamService;

    @Resource
    private InfoPointServiceImpl infoPointService;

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
            Page<BasicSystem> page = new Page(queryData.getPageNo(), queryData.getPageSize());
            BasicSystem BasicSystemParams = new BasicSystem();
            BasicSystemParams.setProjectId(params.get("projectId"));
            BasicSystemParams.setClassCode(params.get("classCode"));
            BasicSystemParams.setLocalId(params.get("localId"));
            BasicSystemParams.setLocalName(params.get("localName"));
            BasicSystemParams.setStatus(0);
            page = this.page(page, new LambdaQueryWrapper<BasicSystem>().setEntity(BasicSystemParams).orderByAsc(BasicSystem::getLocalId));
            List<ObjectInfoPointListVo> list = new ArrayList<>();
            for (BasicSystem basicSystem : page.getRecords()) {
                ObjectInfoPointListVo objectInfoPointListVo = new ObjectInfoPointListVo();
                if (showInfoPoint) {
                    objectInfoPointListVo = buildObjectListVo(basicSystem, true);
                } else {
                    BeanUtils.copyProperties(basicSystem, objectInfoPointListVo);
                }
                list.add(objectInfoPointListVo);
            }
            Page<ObjectInfoPointListVo> objectInfoPointListVoPage = new Page();
            BeanUtils.copyProperties(page, objectInfoPointListVoPage);
            objectInfoPointListVoPage.setRecords(list);
            jsonResult.setPageData(objectInfoPointListVoPage);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("失败");
        }
        return jsonResult;
    }

    /**
     * 分页获取数据（切换视图）
     *
     * @return
     */
    public JsonPageResult listSwitchViews(QueryData queryData, String collectorCode, String infoPointCode, String infoPointName) {
        JsonPageResult jsonPageResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            //参数转换
            Map<String, String> params = queryData.getParams();
            BasicSystem BasicSystemParams = new BasicSystem();
            BasicSystemParams.setProjectId(params.get("projectId"));
            BasicSystemParams.setClassCode(params.get("classCode"));
            BasicSystemParams.setLocalId(params.get("localId"));
            BasicSystemParams.setLocalName(params.get("localName"));
            BasicSystemParams.setStatus(0);
            final List<BasicSystem> data = this.list(new LambdaQueryWrapper<BasicSystem>().setEntity(BasicSystemParams).orderByAsc(BasicSystem::getLocalId));
            if (CollectionUtils.isEmpty(data)) {
                log.error("接口返回列表为空");
                return JsonPageResult.getFail("查询接口为空");
            }
            List<ObjectInfoPointVo> list = new ArrayList<>();
            for (BasicSystem basicSystem : data) {
                String className = null;
                List<SystemEquipmentType> systemEquipmentTypes = systemEquipmentTypeService.list(
                        new LambdaQueryWrapper<SystemEquipmentType>().eq(SystemEquipmentType::getClassCode, basicSystem.getClassCode()));
                if (!CollectionUtils.isEmpty(systemEquipmentTypes)) {
                    className = systemEquipmentTypes.get(0).getName();
                }
                InfoPointDto infoPointDto = new InfoPointDto();
                infoPointDto.setClassCode(basicSystem.getClassCode());
                infoPointDto.setProjectId(basicSystem.getProjectId());
                infoPointDto.setCode(infoPointCode);
                infoPointDto.setName(infoPointName);
                infoPointDto.setConstructionShow("1");

                InfoPointObjectParamDto infoPointObjectParamDto = new InfoPointObjectParamDto();
                infoPointObjectParamDto.setClassCode(basicSystem.getClassCode());
                infoPointObjectParamDto.setProjectId(basicSystem.getProjectId());
                infoPointObjectParamDto.setConstructionShow("1");
                infoPointObjectParamDto.setCode(infoPointCode);
                infoPointObjectParamDto.setName(infoPointName);
                infoPointObjectParamDto.setObjectId(basicSystem.getId());
                infoPointObjectParamDto.setLocalName(basicSystem.getLocalName());
                infoPointObjectParamDto.setCollectorCode(collectorCode);
                final List<InfoPointBasicObjectParamDto> infoPointBasicObjectParamDtoList = infoPointService.getInfoPointBasicObjectParamDto(infoPointObjectParamDto);
                if (CollectionUtils.isEmpty(infoPointBasicObjectParamDtoList)) {
                    continue;
                }
                for (InfoPointBasicObjectParamDto infoPoint : infoPointBasicObjectParamDtoList) {
                    ObjectInfoPointVo objectInfoPointVo = ObjectInfoPointVo.basicSystem2ObjectInfoPointVo(basicSystem);
                    objectInfoPointVo.setClassName(className);
                    objectInfoPointVo.setInfoPoint(infoPoint);
                    list.add(objectInfoPointVo);
                }
            }
            final Integer pageNo = queryData.getPageNo();
            final Integer pageSize = queryData.getPageSize();
            // 一共多少条记录
            int totalRecord = list.size();
            // 一共多少页
            int totalPage = totalRecord % pageSize;
            if (totalPage > 0) {
                totalPage = totalRecord / pageSize + 1;
            } else {
                totalPage = totalRecord / pageSize;
            }
            // 当前第几页数据
            int currentPage = totalPage < pageNo ? totalPage : pageNo;
            // 起始索引
            int fromIndex = pageSize * (currentPage - 1);
            // 结束索引
            int toIndex = pageSize * currentPage > totalRecord ? totalRecord : pageSize * currentPage;
            List<ObjectInfoPointVo> pageList = list.subList(fromIndex, toIndex);
            JsonPage jsonPage = new JsonPage(
                    Long.valueOf(pageSize), Long.valueOf(pageNo), Long.valueOf(totalRecord), Long.valueOf(totalPage), pageList);
            jsonPageResult.setResult(jsonPage);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonPageResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonPageResult.setMessage("失败");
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
            List<ObjectInfoPointListVo> list = new ArrayList<>();
            if (!CollectionUtils.isEmpty(basicSystems)) {
                for (BasicSystem basicSystem : basicSystems) {
                    ObjectInfoPointListVo objectInfoPointListVo = buildObjectListVo(basicSystem, false);
                    list.add(objectInfoPointListVo);
                }
            }
            jsonResult.setData(list);
            jsonResult.setMessage("成功");
            jsonResult.setShow(false);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("失败");
        }
        return jsonResult;

    }


    /**
     * 组装对象视图实体
     *
     * @param basicSystem
     * @return
     */
    private ObjectInfoPointListVo buildObjectListVo(BasicSystem basicSystem, boolean flag) {
        //对象基础信息开始
        ObjectInfoPointListVo objectInfoPointListVo = new ObjectInfoPointListVo();
        BeanUtils.copyProperties(basicSystem, objectInfoPointListVo);
        List<SystemEquipmentType> list = systemEquipmentTypeService.list(new LambdaQueryWrapper<SystemEquipmentType>()
                .eq(SystemEquipmentType::getClassCode, objectInfoPointListVo.getClassCode()));
        if (!CollectionUtils.isEmpty(list)) {
            objectInfoPointListVo.setClassName(list.get(0).getName());
        }
        //对象动态态信息结束
        objectInfoPointListVo.setInfoPoint(basicObjectParamService.buildParamOrInfoPoint(
                basicSystem.getProjectId(), basicSystem.getId(), basicSystem.getLocalName(), objectInfoPointListVo.getClassCode(), flag));
        return objectInfoPointListVo;
    }

}
