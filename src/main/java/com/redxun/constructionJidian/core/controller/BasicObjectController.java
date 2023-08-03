package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.QueryData;
import com.redxun.common.utils.ExceptionUtil;
import com.redxun.constructionJidian.core.entity.BasicObject;
import com.redxun.constructionJidian.core.service.BasicObjectServiceImpl;
import com.redxun.constructionJidian.core.vo.JsonPageResultVo;
import com.redxun.constructionJidian.core.vo.SpaceVo;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObject")
@Api(tags = "对象实例表")
@ClassDefine(title = "对象实例表", alias = "BasicObjectController", path = "/constructionJidian/core/basicObject", packages = "core", packageName = "子系统名称")
public class BasicObjectController extends BaseController<BasicObject> {

    @Autowired
    BasicObjectServiceImpl basicObjectService;

    @Override
    public BaseService getBaseService() {
        return basicObjectService;
    }

    @Override
    public String getComment() {
        return "对象实例表";
    }

    /**
     * 查询
     *
     * @param queryData
     * @return
     * @throws Exception
     */
    @Override
    @PostMapping({"/query"})
    public JsonPageResultVo query(@RequestBody QueryData queryData) throws Exception {
        JsonPageResultVo jsonResult = new JsonPageResultVo();
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            // todo 查询中台项目构建的对象数据,现在为mock
            IPage page = new Page();
            List<SpaceVo> list = new ArrayList<>();
            SpaceVo spaceVo1 = new SpaceVo();
            spaceVo1.setBuilding("A座");
            spaceVo1.setId("中台id1");
            spaceVo1.setJidianId("机电id1");
            spaceVo1.setCode("对象编码1");
            spaceVo1.setFloor("2楼");
            spaceVo1.setName("对象名称1");
            spaceVo1.setClassCode("StrongEleWell");
            spaceVo1.setClassName("强电井");
            SpaceVo spaceVo2 = new SpaceVo();
            spaceVo2.setBuilding("A座");
            spaceVo2.setId("中台id2");
            spaceVo1.setJidianId("机电id2");
            spaceVo2.setCode("对象编码2");
            spaceVo1.setFloor("2楼");
            spaceVo1.setName("对象名称2");
            spaceVo2.setClassCode("StrongEleWell");
            spaceVo1.setClassName("强电井");
            list.add(spaceVo1);
            list.add(spaceVo2);

            for (SpaceVo spaceVo : list) {
                List<SpaceVo.infopointVo> infopointVos = new ArrayList<>();
                SpaceVo.infopointVo infopointVo = new SpaceVo.infopointVo();
                Map<String, List<SpaceVo.infopointVo>> SpaceVoInfopointVo = new HashMap<>();
                infopointVo.setCode("switchStatusCtrl");
                infopointVo.setName("开闭状态控制");
                infopointVo.setValue("0");
                infopointVo.setDataSource("[{\"code\": \"0\", \"name\": \"关闭\"}, {\"code\": \"1\", \"name\": \"开启\"}]");
                infopointVos.add(infopointVo);
                SpaceVo.infopointVo infopointVo2 = new SpaceVo.infopointVo();
                infopointVo2.setCode("fanPressAlarm");
                infopointVo2.setName("风机送风欠压报警");
                infopointVo2.setValue("1");
                infopointVo2.setDataSource("[{\"code\": \"0\", \"name\": \"正常\"}, {\"code\": \"1\", \"name\": \"报警\"}]");
                infopointVos.add(infopointVo2);
                SpaceVoInfopointVo.put("static", infopointVos);
                List<SpaceVo.infopointVo> infopointVos2 = new ArrayList<>();
                SpaceVo.infopointVo infopointVo3 = new SpaceVo.infopointVo();
                infopointVo3.setCode("ctrlLoopErrorAlarm");
                infopointVo3.setName("控制回路异常报警");
                infopointVo3.setValue("0");
                infopointVo3.setDataSource("[{\"code\": \"0\", \"name\": \"正常\"}, {\"code\": \"1\", \"name\": \"报警\"}]");

                infopointVos2.add(infopointVo3);
                SpaceVo.infopointVo infopointVo4 = new SpaceVo.infopointVo();
                infopointVo4.setCode("in2TripSwitch");
                infopointVo4.setName("进线2跳位开入");
                infopointVo4.setValue("1");
                infopointVo4.setDataSource("[{\"code\": \"0\", \"name\": \"正常\"}, {\"code\": \"1\", \"name\": \"动作\"}]");
                infopointVos2.add(infopointVo4);
                SpaceVoInfopointVo.put("dynamic", infopointVos2);
                spaceVo.setInfopoint(SpaceVoInfopointVo);
            }
            page.setRecords(list);
            this.handlePage(page);
            jsonResult.setPageData(page);
            jsonResult.setAllCount(100);
            jsonResult.setMessage("查询成功");
            this.logger.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            this.logger.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
        return jsonResult;
    }

    /**
     * 查询
     *
     * @param jidianId
     * @return
     * @throws Exception
     */
    @GetMapping({"/queryByJidianId"})
    public JsonPageResultVo queryByJidianId(@RequestParam String jidianId) {
        JsonPageResultVo jsonResult = new JsonPageResultVo();
        try {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String url = request.getRequestURI();
            long start = System.currentTimeMillis();
            // todo 查询中台项目构建的对象数据,现在为mock
            SpaceVo spaceVo1 = new SpaceVo();
            spaceVo1.setBuilding("A座");
            spaceVo1.setId("中台id1");
            spaceVo1.setJidianId("机电id1");
            spaceVo1.setCode("对象编码1");
            spaceVo1.setFloor("2楼");
            spaceVo1.setName("对象名称1");
            spaceVo1.setClassCode("StrongEleWell");
            spaceVo1.setClassName("强电井");

            List<SpaceVo.infopointVo> infopointVos = new ArrayList<>();
            SpaceVo.infopointVo infopointVo = new SpaceVo.infopointVo();
            Map<String, List<SpaceVo.infopointVo>> SpaceVoInfopointVo = new HashMap<>();
            infopointVo.setCode("switchStatusCtrl");
            infopointVo.setName("开闭状态控制");
            infopointVo.setValue("0");
            infopointVo.setDataSource("[{\"code\": \"0\", \"name\": \"关闭\"}, {\"code\": \"1\", \"name\": \"开启\"}]");
            infopointVos.add(infopointVo);
            SpaceVo.infopointVo infopointVo2 = new SpaceVo.infopointVo();
            infopointVo2.setCode("fanPressAlarm");
            infopointVo2.setName("风机送风欠压报警");
            infopointVo2.setValue("1");
            infopointVo2.setDataSource("[{\"code\": \"0\", \"name\": \"正常\"}, {\"code\": \"1\", \"name\": \"报警\"}]");
            infopointVos.add(infopointVo2);
            SpaceVoInfopointVo.put("static", infopointVos);
            List<SpaceVo.infopointVo> infopointVos2 = new ArrayList<>();
            SpaceVo.infopointVo infopointVo3 = new SpaceVo.infopointVo();
            infopointVo3.setCode("ctrlLoopErrorAlarm");
            infopointVo3.setName("控制回路异常报警");
            infopointVo3.setValue("0");
            infopointVo3.setDataSource("[{\"code\": \"0\", \"name\": \"正常\"}, {\"code\": \"1\", \"name\": \"报警\"}]");

            infopointVos2.add(infopointVo3);
            SpaceVo.infopointVo infopointVo4 = new SpaceVo.infopointVo();
            infopointVo4.setCode("in2TripSwitch");
            infopointVo4.setName("进线2跳位开入");
            infopointVo4.setValue("1");
            infopointVo4.setDataSource("[{\"code\": \"0\", \"name\": \"正常\"}, {\"code\": \"1\", \"name\": \"动作\"}]");
            infopointVos2.add(infopointVo4);
            SpaceVoInfopointVo.put("dynamic", infopointVos2);
            spaceVo1.setInfopoint(SpaceVoInfopointVo);
            jsonResult.setData(spaceVo1);
            jsonResult.setMessage("查询成功");
            this.logger.info("url:" + url + ",escape time:" + (System.currentTimeMillis() - start) + "ms");
        } catch (Exception e) {
            jsonResult.setSuccess(Boolean.FALSE);
            this.logger.error(ExceptionUtil.getExceptionMessage(e));
            jsonResult.setMessage("查询失败");
        }
        return jsonResult;
    }

}

