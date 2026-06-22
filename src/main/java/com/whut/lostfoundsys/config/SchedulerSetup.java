package com.whut.lostfoundsys.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务调度配置
 * 启用 Spring 定时任务，用于文章自动过期扫描
 */
@Configuration
@EnableScheduling
public class SchedulerSetup {
}
