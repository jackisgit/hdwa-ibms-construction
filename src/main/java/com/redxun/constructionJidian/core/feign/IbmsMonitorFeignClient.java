package com.redxun.constructionJidian.core.feign;

import com.redxun.common.base.entity.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "hdwa-ibms-monitor")
public interface IbmsMonitorFeignClient {

    @GetMapping({"/openApi/queryDmpData"})
    JsonResult queryDmpData(@RequestParam String projectId);

}
