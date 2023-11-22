package com.redxun.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.redxun.api.feign.SpaceClient;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.service.impl.SuperServiceImpl;
import com.redxun.constructionJidian.core.entity.Season;
import com.redxun.constructionJidian.core.mapper.SeasonMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [季节设定]业务服务类
 *
 * @author 孙率众
 */
@Service
@Slf4j
public class SeasonServiceImpl extends SuperServiceImpl<SeasonMapper, Season> implements BaseService<Season> {

    @Resource
    private SeasonMapper seasonMapper;

    @Resource
    private SpaceClient spaceClient;

    @Override
    public BaseDao<Season> getRepository() {
        return seasonMapper;
    }


    /**
     * 获取气候带
     *
     * @param projectId
     * @return
     */
    public List<Season> getByProjectId(String projectId) {
        Map<String, String> mapFrom = new HashMap<>();
        mapFrom.put("jdProjectId", projectId);
        log.info("调用中台接口:{},参数:{}", "spaceClient.getSpaceByJdId", JSONObject.toJSONString(mapFrom));
        final JsonResult jsonResult = spaceClient.getSpaceByJdId(mapFrom);
        log.info("调用中台接口:{},返回:{}", "spaceClient.getSpaceByJdId", JSONObject.toJSONString(jsonResult));
        if (!jsonResult.getSuccess()) {
            log.info("调用中台接口失败");
            return null;
        }
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(jsonResult.getData()));
        if (ObjectUtils.isEmpty(jsonObject)) {
            log.error("调用中台接口结果为空");
            return null;
        }
        final JSONObject info = jsonObject.getJSONObject("infos");
        if (info.isEmpty()) {
            log.error("info为空");
            return null;
        }
        String climateZone = info.getString("climateZone");
        final List<Season> list = list(new LambdaQueryWrapper<Season>().eq(Season::getValue, climateZone));
        return list;
    }

}
