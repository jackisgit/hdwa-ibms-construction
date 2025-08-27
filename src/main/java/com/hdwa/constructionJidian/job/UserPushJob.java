package com.hdwa.constructionJidian.job;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.hdwa.constructionJidian.core.dto.xinke.UserSendMessage;
import com.hdwa.constructionJidian.core.service.XinKeUserServiceImpl;
import com.xxl.job.core.handler.IJobHandler;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author szj
 * @createTime 2023/12/13
 * @description
 */
@Slf4j
@Component
public class UserPushJob extends IJobHandler {

    @Value("${spring.kafka.xkzxdmp.cloud.topics}")
    String topic;
    @Autowired
    XinKeUserServiceImpl xinKeUserService;
    @Resource(name = "xkzxdmpKafkaTemplate")
    private KafkaTemplate<String, String> xkzxdmpKafkaTemplate;
    @Resource(name = "xkzxdmpCloudKafkaTemplate")
    private KafkaTemplate<String, String> xkzxdmpCloudKafkaTemplate;

    @Override
    @XxlJob("userInfoJob")
    public void execute() {
        try {
            log.info("-------------------开始发送DMP信科用户数据数据-----------------");
            List<UserSendMessage> userLogList = xinKeUserService.queryUserLogList();
            log.info("查询出的DMP信科用户数据条数为【{}】", userLogList.size());
            if (CollectionUtil.isNotEmpty(userLogList)) {
                userLogList.forEach(userLogSendMessage -> {
                    log.info("推送DMP信科用户数据体：{}", JSONObject.toJSONString(userLogSendMessage));
                    //xkzxdmpKafkaTemplate.send(topic, JSONObject.toJSONString(userLogSendMessage));
                    xkzxdmpCloudKafkaTemplate.send(topic, JSONObject.toJSONString(userLogSendMessage));
                });
            }
        } catch (Exception e) {
            log.error("发送DMP信科用户数据异常：", e);
        }
    }
}
