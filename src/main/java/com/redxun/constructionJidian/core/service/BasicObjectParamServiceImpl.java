package com.redxun.constructionJidian.core.service;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.BasicObjectParam;
import com.redxun.constructionJidian.core.mapper.BasicObjectParamMapper;
import com.redxun.constructionJidian.core.util.FileUtil;
import com.redxun.constructionJidian.core.vo.BasicObjectParamVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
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
        List<BasicObjectParamVo> list = FileUtil.importExcel(file, 1, 1, BasicObjectParamVo.class);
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
        for (BasicObjectParamVo basicObjectParamVo : list) {
            BeanUtils.copyProperties(basicObjectParamVo, basicObjectParam);
            if (StringUtils.isEmpty(basicObjectParam.getId())) {
                Snowflake snowflake = IdUtil.getSnowflake(1, 1);
                basicObjectParam.setId(snowflake.nextIdStr());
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
    public void exportExcelByParam(HttpServletResponse res) {
        List<BasicObjectParamVo> data = new ArrayList<>();
        // todo 根据传入条件获取中台列表
        List<Map<String, Object>> objectList = mockMd();
        if (CollectionUtils.isEmpty(objectList)) {
            return;
        }
        for (Map<String, Object> object : objectList) {
            List<BasicObjectParam> basicObjectParamList = list(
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

    /**
     * mock中台数据
     * // todo替换为中台接口
     *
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

}
