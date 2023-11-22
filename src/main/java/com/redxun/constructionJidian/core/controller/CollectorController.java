package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.Collector;
import com.redxun.constructionJidian.core.service.CollectorServiceImpl;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author 孙率众
 */
@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/collector")
@Api(tags = "采集器管理")
@ClassDefine(title = "采集器管理", alias = "CollectorController", path = "/constructionJidian/core/collector", packages = "core", packageName = "项目构建-机电")
public class CollectorController extends BaseController<Collector> {

    @Resource
    CollectorServiceImpl collectorService;

    @Override
    public BaseService getBaseService() {
        return collectorService;
    }

    @Override
    public String getComment() {
        return "采集器管理";
    }

    /**
     * 查询详情
     *
     * @param projectId
     * @return
     * @throws Exception
     */
    @RequestMapping({"/queryByProjectId"})
    public JsonResult queryByProjectId(@RequestParam @NotBlank(message = "请选择项目") String projectId) {
        JsonResult jsonResult = JsonPageResult.Success("成功");
        final List<Collector> list = collectorService.list(new LambdaQueryWrapper<Collector>().eq(Collector::getProjectId, projectId));
        jsonResult.setData(list);
        jsonResult.setShow(false);
        return jsonResult;
    }

}

