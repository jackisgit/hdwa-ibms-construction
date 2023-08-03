package com.redxun.constructionJidian.core.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.annotation.ClassDefine;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.service.BasicObjectParamServiceImpl;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import com.redxun.constructionJidian.core.vo.RelationDetailVo;
import com.redxun.web.controller.BaseController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/constructionJidian/core/basicObjectParam")
@Api(tags = "对象点位（系统、空间、设备）")
@ClassDefine(title = "对象点位（系统、空间、设备）", alias = "BasicObjectParamController", path = "/constructionJidian/core/basicObjectParam", packages = "core", packageName = "子系统名称")
public class BasicObjectParamController extends BaseController<BasicObjectParam> {

    @Autowired
    BasicObjectParamServiceImpl basicObjectParamService;


    @Override
    public BaseService getBaseService() {
        return basicObjectParamService;
    }

    @Override
    public String getComment() {
        return "对象点位（系统、空间、设备）";
    }

    /**
     * mock中台数据
     * @return
     */
    private List<Map<String, Object>> mockMd() {
        List<Map<String, Object>> objectList = new ArrayList<>();
        //模拟中台数据
        Map<String, Object> map = new HashMap<>();
        map.put("jidianId", "123");
        map.put("name", "测试1");
        objectList.add(map);
        Map<String, Object> map2 = new HashMap<>();
        map2.put("jidianId", "234");
        map2.put("name", "测试2");
        objectList.add(map2);
        return objectList;
    }


    @RequestMapping({"/exportExcelByParam"})
    public void exportExcelByParam(HttpServletResponse res) {
        List<BasicObjectParamVo> data = new ArrayList<>();
        // todo 根据传入条件获取中台列表
        List<Map<String, Object>> objectList = mockMd();
        if (CollectionUtils.isEmpty(objectList)) {
            return;
        }
        for (Map<String, Object> object : objectList) {
            List<BasicObjectParam> basicObjectParamList = basicObjectParamService.list(
                    new LambdaQueryWrapper<BasicObjectParam>().eq(BasicObjectParam::getObjectId, object.get("jidianId")));
            if (CollectionUtils.isEmpty(basicObjectParamList)) {
                continue;
            }
            for (BasicObjectParam basicObjectParam : basicObjectParamList) {
                BasicObjectParamVo basicObjectParamVo = new BasicObjectParamVo();
                BeanUtils.copyProperties(basicObjectParam, basicObjectParamVo);
                basicObjectParamVo.setObjectName(object.get("name").toString());
                data.add(basicObjectParamVo);
            }
        }
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
        //导出的excel的名称
        String fileName = "设备点位";
        FileUtil.exportExcel(data, fileName, fileName, BasicObjectParamVo.class, fileName + System.currentTimeMillis() + ".xlsx", res);
    }

    @RequestMapping({"/importExcel"})
    public JsonResult<RelationDetailVo> importExcel(@RequestParam(value = "file") @RequestPart MultipartFile file) throws Exception {
        // 参数过滤
        if (file == null || file.getBytes() == null) {
            return JsonResult.Fail("文件不能为空！");
        }
        return basicObjectParamService.importExcel(file);
    }

}

