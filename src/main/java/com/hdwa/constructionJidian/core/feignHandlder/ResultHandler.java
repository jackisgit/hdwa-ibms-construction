package com.hdwa.constructionJidian.core.feignHandlder;

import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

@Slf4j
public class ResultHandler {

    public static void jsonResult(JsonResult jsonResult) {
        if (!jsonResult.getSuccess()) {
            log.error("调用中台接口失败：" + jsonResult);
        }
        if (ObjectUtils.isEmpty(jsonResult.getData())) {
            log.error("调用中台接口结果为空：" + jsonResult);
        }
    }

    public static void jsonPageResult(JsonPageResult jsonPageResult) {
        if (!jsonPageResult.getSuccess()) {
            log.error("调用中台接口失败：" + jsonPageResult);
        }
    }
}
