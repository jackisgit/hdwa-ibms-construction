package com.hdwa.constructionJidian.core.service;

import com.hdwa.constructionJidian.core.feignHandlder.SpaceClientFeignHandler;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service
public class BigDataServiceImpl {

    @Resource
    MpObjectServiceImpl mpObjectService;
    @Resource
    SpaceClientFeignHandler spaceClientFeignHandler;

    /**
     * 同步设备台账到大数据中心
     */
    public void syncLedger() {
        List<Map<String, Object>> data = spaceClientFeignHandler.getJdProjectList();
        for (Map<String, Object> map : data) {
            mpObjectService.toBigData(map);
        }
    }
}
