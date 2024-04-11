package com.hdwa.constructionJidian.job;

import com.hdwa.constructionJidian.core.service.BigDataServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.UUID;

/**
 * @author 孙率众
 */
@Slf4j
@Component
public class EquipmentPushJobSync extends IJobHandler {

    @Resource
    private BigDataServiceImpl bigDataService;

    @XxlJob("syncEquipment")
    @Override
    public void execute() {
        final String uuid = UUID.randomUUID().toString();
        log.info("定时任务执行开始：设备台账数据" + uuid);
        try {
            bigDataService.syncLedger();
        } catch (Exception e) {
            log.error("定时任务执行异常", e);
        }
        log.info("定时任务执行结束：设备台账数据" + uuid);
    }
}
