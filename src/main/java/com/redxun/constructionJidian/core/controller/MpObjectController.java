package com.redxun.constructionJidian.core.controller;

import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.entity.IUser;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.utils.ContextUtil;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.service.InfopointServiceImpl;
import com.redxun.constructionJidian.core.service.MpObjectServiceImpl;
import com.redxun.constructionJidian.core.vo.ObjectVo;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObject")
@Api(tags = "中台对象实例表")
@ClassDefine(title = "对象实例表", alias = "BasicObjectController", path = "/constructionJidian/core/basicObject", packages = "core", packageName = "子系统名称")
public class MpObjectController {

    @Autowired
    MpObjectServiceImpl basicObjectService;

    @Autowired
    BasicObjectParamServiceImpl basicObjectParamService;

    @Autowired
    InfopointServiceImpl infopointService;

    /**
     * 查询列表
     *
     * @param queryData
     * @return
     * @throws Exception
     */
    @PostMapping({"/query"})
    public JsonPageResult queryWithSpace(@RequestBody QueryData queryData) throws Exception {
        JsonPageResult jsonResult = JsonPageResult.getSuccess("返回数据成功!");
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            Map<String, String> params = queryData.getParams();
            //参数转换
            QueryData mdQueryData = new QueryData();
            BeanUtils.copyProperties(queryData, mdQueryData);
            Map<String, String> mdParams = mdQueryData.getParams();
            mdParams.put("jdProjectId", params.get("projectId"));
            mdParams.put("buildingId", params.get("buildingId"));
            mdParams.put("floorId", params.get("floorId"));
            IUser currentUser = ContextUtil.getCurrentUser();
            mdParams.put("tenantId", currentUser.getTenantId());
            mdParams.put("objType", "snap,guard");
            jsonResult = basicObjectService.listSpaceByParam(mdQueryData);
            log.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            log.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
        return jsonResult;
    }

    /**
     * 查询详情
     *
     * @param ids
     * @return
     * @throws Exception
     */
    @GetMapping({"/queryByIds"})
    public JsonResult queryByIds(@RequestParam String ids) {
        JsonResult jsonResult = new JsonResult();
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            List<ObjectVo> list = basicObjectService.getByIds(ids);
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

    public static void main(String[] args) {
        System.out.println(11111);
    }

}

