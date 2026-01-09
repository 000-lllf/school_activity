package com.example.activity.component;

import com.example.activity.mapper.ActivityMapper;
import com.example.activity.mapper.SignUpMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;

@Component
public class HideCancelPageScheduler {

    private static final Logger logger = LoggerFactory.getLogger(HideCancelPageScheduler.class);

    @Autowired
    private SignUpMapper signupMapper;  // MyBatis-Plus Mapper

    @Autowired
    private ActivityMapper activityMapper;  // 活动表的Mapper

    @Scheduled(cron = "0 * * * * ?")  // 每分钟第零秒执行一次
    @Transactional
    public void hideCancelForEndedActivities() {
        try {

            int updated = signupMapper.updateCancelStatusForExpiredActivities();

            if (updated > 0) {
                logger.info("隐藏了 {} 条已结束活动的取消页面", updated);
            }

        } catch (Exception e) {
            logger.error("隐藏取消页面失败", e);
        }
    }
}
