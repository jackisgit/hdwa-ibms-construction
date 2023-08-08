package com.redxun.constructionJidian.core.feign;

import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.QueryData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 项目构建的客户端
 */
@FeignClient(name = "baseData")
public interface BaseDataClient {
    /**
     * 查询我的已经办流程历史
     *
     * @param queryData
     * @return
     */
    @PostMapping("/baseData/space/info/getProjectPage")
    JsonPageResult getQueryData(@RequestBody QueryData queryData);


}

