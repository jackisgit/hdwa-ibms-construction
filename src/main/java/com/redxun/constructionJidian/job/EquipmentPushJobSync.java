package com.redxun.constructionJidian.job;

import com.redxun.constructionJidian.core.service.MpObjectServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author 孙率众
 */
@Slf4j
@Component
public class EquipmentPushJobSync extends IJobHandler {

    @Resource
    private MpObjectServiceImpl basicObjectService;

    @XxlJob("syncEquipment")
    @Override
    public void execute() {
        log.info("定时任务执行：设备台账数据");
        basicObjectService.syncEquipmentLedger("projectId");
    }
}
