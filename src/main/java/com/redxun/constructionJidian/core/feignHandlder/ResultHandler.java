package com.redxun.constructionJidian.core.feignHandlder;

import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.constructionJidian.Exception.CustomException;
import org.apache.commons.lang3.ObjectUtils;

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
        if (ObjectUtils.isEmpty(jsonPageResult.getResult()) || ObjectUtils.isEmpty(jsonPageResult.getResult().getData())) {
            throw new CustomException("调用中台接口结果为空");
        }
    }
}
