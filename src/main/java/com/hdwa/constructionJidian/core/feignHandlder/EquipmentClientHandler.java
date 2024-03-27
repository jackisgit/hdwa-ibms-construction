package com.hdwa.constructionJidian.core.feignHandlder;

import com.alibaba.fastjson.JSONObject;
import com.redxun.api.feign.EquipmentClient;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
@Slf4j
public class EquipmentClientHandler {

    @Resource
    EquipmentClient equipmentClient;


    public void addEquipmentBelongSystem(JSONObject jsonObject) {
        log.info("调用中台接口:{},参数:{}", "equipmentClient.addEquipmentBelongSystem", JSONObject.toJSONString(jsonObject));
        JsonResult<?> jsonResult = equipmentClient.addEquipmentBelongSystem(jsonObject);
        ResultHandler.jsonResult(jsonResult);
        log.info("调用中台接口:{},返回:{}", "equipmentClient.addEquipmentBelongSystem", JSONObject.toJSONString(jsonResult));
    }
}
