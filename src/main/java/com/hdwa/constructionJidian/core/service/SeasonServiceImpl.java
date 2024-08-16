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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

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

    @Resource
    private RedisTemplate<String, Object> redisTemplate;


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
        Map<String, Object> redisData = (Map<String, Object>) redisTemplate.opsForValue().get(projectId + "_" + Constant.CLIMATE_ZONE);
        if (redisData == null) {
            Map<String, String> params = new HashMap<>(16);
            params.put(Constant.JD_PROJECT_ID, projectId);
            try {
                redisData = spaceClientFeignHandler.getSpaceByJdId(params);
                if (redisData != null && redisData.get(Constant.INFOS) != null) {
                    redisTemplate.opsForValue().set(projectId + "_" + Constant.CLIMATE_ZONE, redisData, 12, TimeUnit.HOURS);
                }
            } catch (CustomException e) {
                log.error("查询中台数据异常", e);
                return null;
            }
        }
        Map<String, Object> infos = (Map<String, Object>) redisData.get(Constant.INFOS);
        if (infos.isEmpty()) {
            log.error("info属性数据为空");
            return null;
        }
        String climateZone = String.valueOf(infos.get(Constant.CLIMATE_ZONE));

        //查询气候带数据
        List<Season> redisSeason = (List<Season>) redisTemplate.opsForValue().get(projectId + "_" + Constant.SEASON);
        if (redisSeason == null) {
            redisSeason = list(new LambdaQueryWrapper<Season>().eq(Season::getValue, climateZone));
            redisTemplate.opsForValue().set(projectId + "_" + Constant.SEASON, redisSeason, 12, TimeUnit.HOURS);
        }
        return redisSeason;
    }

}
