package com.hdwa.constructionJidian.core.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hdwa.constructionJidian.Exception.CustomException;
import com.hdwa.constructionJidian.constants.Constant;
import com.hdwa.constructionJidian.core.entity.Season;
import com.hdwa.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import com.hdwa.constructionJidian.core.mapper.SeasonMapper;
import com.redxun.common.base.db.BaseDao;
import com.redxun.common.base.db.BaseService;
import com.redxun.common.service.impl.SuperServiceImpl;
import lombok.extern.slf4j.Slf4j;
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
    private SpaceClientFeignHandler spaceClientFeignHandler;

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
        Map<String, String> params = new HashMap<>();
        params.put(Constant.JD_PROJECT_ID, projectId);
        Map<String, Object> map;
        try {
            map = spaceClientFeignHandler.getSpaceByJdId(params);
        } catch (CustomException e) {
            log.error("数据异常", e);
            return null;
        }
        final Map<String, Object> infos = (Map<String, Object>) map.get(Constant.INFOS);
        if (infos.isEmpty()) {
            log.error("info为空");
            return null;
        }
        String climateZone = String.valueOf(infos.get(Constant.CLIMATE_ZONE));
        final List<Season> list = list(new LambdaQueryWrapper<Season>().eq(Season::getValue, climateZone));
        return list;
    }

}
