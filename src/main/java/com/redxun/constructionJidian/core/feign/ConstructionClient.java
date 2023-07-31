package com.redxun.constructionJidian.core.feign;

import com.alibaba.fastjson.JSONObject;
import com.redxun.common.base.entity.JsonPageResult;
import com.redxun.common.base.entity.JsonResult;
import com.redxun.common.base.entity.QueryData;
import com.redxun.dto.bpm.BpmCheckHistoryDto;
import com.redxun.dto.bpm.BpmTaskDto;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 项目构建的客户端
 */
@FeignClient(name = "construction")
public interface ConstructionClient {
    /**
     * 查询我的所有已办
     *
     * @return
     * @throws Exception
     */
    @GetMapping("/bpm/core/bpmInst/getMyAllDraftBpmInst")
    JsonResult getMyAllDraftBpmInst();

    /**
     * 查询我的所有已办历史
     *
     * @return
     * @throws Exception
     */
    @GetMapping("/bpm/core/bpmCheckHistory/getMyAllApproved")
    JsonPageResult getMyAllApproved();

    /**
     * 查询我的已经办流程历史
     *
     * @param queryData
     * @return
     */
    @PostMapping("/constructionJidian/core/nestConfig/query")
    JsonPageResult getQueryData(@RequestBody QueryData queryData);


    /**
     * 查询我的已办流程实例数
     *
     * @return
     */
    @GetMapping("/bpm/core/bpmInst/getMyApprovedInstCount")
    JsonResult getMyApprovedInstCount();

    /**
     * 按条件查询所有的个人待办
     *
     * @return
     * @throws Exception
     */
    @PostMapping("/bpm/core/bpmTask/myTasks")
    JsonPageResult myTasks(@RequestBody QueryData queryData);

    /**
     * 查询我的待办数
     *
     * @return
     * @throws Exception
     */
    @GetMapping("/bpm/core/bpmTask/getMyTaskCount")
    JsonResult getMyTaskCount();

    @GetMapping("/bpm/core/bpmTask/myTasksToStartBetweenEnd")
    List<BpmTaskDto> myTasksToStartBetweenEnd(@RequestParam(value = "startTime") String startTime,
                                              @RequestParam(value = "endTime") String endTime);


    /**
     * 保存草稿。
     *
     * @param startCmd
     * @return
     */
    @PostMapping("/bpm/core/bpmInst/saveDraft")
    JsonResult saveDraft(@ApiParam @RequestBody JSONObject startCmd);


    /**
     * 启动流程。
     *
     * @param startCmd
     * @return
     */
    @PostMapping("/bpm/core/bpmInst/startProcess")
    JsonResult startProcess(@ApiParam @RequestBody JSONObject startCmd);

    /**
     * 让流程继续往下执行。
     *
     * @param executionId
     * @param jumpType
     * @param opinion
     */
    @GetMapping("/bpm/core/bpmInst/trigger")
    void trigger(@RequestParam(value = "executionId") String executionId,
                 @RequestParam(value = "jumpType") String jumpType,
                 @RequestParam(value = "opinion") String opinion);

    /**
     * 根据instId查询OpinionName不为空的审批意见
     *
     * @param instId
     * @return
     */
    @GetMapping("/bpm/core/bpmCheckHistory/getOpinionNameNotEmpty")
    List<BpmCheckHistoryDto> getOpinionNameNotEmpty(@RequestParam("instId") String instId);


    /**
     * 获取任务所有明细
     *
     * @param taskId 任务ID
     * @return
     */
    @GetMapping("/bpm/core/bpmTask/getTaskInfo")
    JsonResult getTaskInfo(@RequestParam(value = "taskId") String taskId,
                           @RequestParam(value = "checkType", required = false) String checkType,
                           @RequestParam(value = "isMobile", required = false) String isMobile);

    /**
     * 任务审批/回退
     *
     * @param cmd 任务ID
     * @return
     */
    @GetMapping("/bpm/core/bpmTask/completeTask")
    JsonResult completeTask(@ApiParam @RequestBody JSONObject cmd);


    /**
     * 根据流程实例ID获取流程相关任务
     *
     * @param instId 流程实例ID
     * @return
     */
    @PostMapping("/restApi/bpm/getTasksByInstId")
    JsonResult getTasksByInstId(@RequestParam(value = "instId") String instId);
}

