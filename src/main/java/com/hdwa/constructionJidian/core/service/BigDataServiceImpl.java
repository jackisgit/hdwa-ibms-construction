package com.hdwa.constructionJidian.core.service;

import com.alibaba.fastjson.JSONObject;
import com.hdwa.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

@Service
@Slf4j
public class BigDataServiceImpl {

    @Resource
    MpObjectServiceImpl mpObjectService;
    @Resource
    SpaceClientFeignHandler spaceClientFeignHandler;

    /**
     * 同步设备台账到大数据中心
     */
    public void syncLedger() throws Exception {
        List<Map<String, Object>> data = spaceClientFeignHandler.getJdProjectList();
        List<String> result = new ArrayList<>();
        for (Map<String, Object> map : data) {
            Future<String> integerFuture = mpObjectService.toBigData(map);
            String integer = integerFuture.get();
            result.add(integer);
        }
        log.info("同步台账到大数据完成,项目id列表为:{}", JSONObject.toJSONString(result));
    }
}
