package com.qinlan.module.fabaosi.job;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import com.qinlan.module.fabaosi.service.accommodation.roombusiness.RoomBusinessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;

/**
 * 房间每日快照定时任务
 * 每天凌晨生成前一天的房间快照数据
 *
 * 配置建议：cron = 0 5 0 * * ?（每天 00:05 执行）
 */
@Slf4j
@Component
public class RoomDailySnapshotJob implements JobHandler {

    @Resource
    private RoomBusinessService roomBusinessService;

    @Override
    public String execute(String param) throws Exception {
        // 默认生成昨天的快照；如果传参指定日期则使用指定日期
        LocalDate targetDate;
        if (param != null && !param.trim().isEmpty()) {
            targetDate = LocalDate.parse(param.trim());
        } else {
            targetDate = LocalDate.now().minusDays(1);
        }

        log.info("[RoomDailySnapshotJob] 开始生成房间每日快照，日期：{}", targetDate);
        roomBusinessService.generateDailySnapshot(targetDate);
        log.info("[RoomDailySnapshotJob] 房间每日快照生成完成，日期：{}", targetDate);

        return "快照生成完成: " + targetDate;
    }

}
