package com.ramostear.comm;

import com.ramostear.util.DateUtil;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 开启定时任务
 */
@Component
@EnableScheduling
public class ScheduleTask {

    //每10秒执行一次
    @Scheduled(fixedRate = 60 * 60 * 1000)
    private void myTasks2() {

        System.out.println("我是一个定时任务 " + DateUtil.formatCurrentDate());
    }
}