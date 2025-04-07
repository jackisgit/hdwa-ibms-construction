package com.hdwa.constructionJidian.core.feignHandlder;

import com.hdwa.constructionJidian.Exception.CustomException;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;

@Slf4j
public class ResultHandler {

    public static void jsonResult(JsonResult jsonResult) {
        if (!jsonResult.getSuccess()) {
            throw new CustomException("调用中台接口失败");
        }
        if (ObjectUtils.isEmpty(jsonResult.getData())) {
            throw new CustomException("调用中台接口结果为空");
        }
    }

    public static void jsonPageResult(JsonPageResult jsonPageResult) {
        if (!jsonPageResult.getSuccess()) {
            throw new CustomException("调用中台接口失败");
        }
    }
}
