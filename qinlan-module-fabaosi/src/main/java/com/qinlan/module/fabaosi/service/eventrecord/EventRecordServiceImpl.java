package com.qinlan.module.fabaosi.service.eventrecord;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.common.util.date.DateUtils;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordRespVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordSaveReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordStatisticsReqVO;
import com.qinlan.module.fabaosi.controller.admin.eventrecord.vo.EventRecordStatisticsRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.eventrecord.EventRecordDO;
import com.qinlan.module.fabaosi.dal.mysql.eventrecord.EventRecordMapper;
import com.qinlan.module.fabaosi.enums.ErrorCodeConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 大事记录 Service 实现类
 *
 * @author 法宝寺
 */
@Slf4j
@Service
@Validated
public class EventRecordServiceImpl implements EventRecordService {

    @Resource
    private EventRecordMapper eventRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createEventRecord(EventRecordSaveReqVO reqVO) {
        // 插入
        EventRecordDO eventRecord = BeanUtils.toBean(reqVO, EventRecordDO.class);
        
        // 自动计算星期和周数
        if (reqVO.getEventDate() != null) {
            eventRecord.setWeekday(getWeekday(reqVO.getEventDate()));
            eventRecord.setWeekNumber(getWeekNumber(reqVO.getEventDate()));
        }
        
        // 默认状态为正常
        if (eventRecord.getStatus() == null) {
            eventRecord.setStatus(0);
        }
        
        eventRecordMapper.insert(eventRecord);
        return eventRecord.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEventRecord(EventRecordSaveReqVO reqVO) {
        // 校验存在
        validateEventRecordExists(reqVO.getId());

        // 更新
        EventRecordDO updateObj = BeanUtils.toBean(reqVO, EventRecordDO.class);
        
        // 自动计算星期和周数
        if (reqVO.getEventDate() != null) {
            updateObj.setWeekday(getWeekday(reqVO.getEventDate()));
            updateObj.setWeekNumber(getWeekNumber(reqVO.getEventDate()));
        }
        
        eventRecordMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEventRecord(Long id) {
        // 校验存在
        validateEventRecordExists(id);

        // 删除
        eventRecordMapper.deleteById(id);
    }

    @Override
    public EventRecordDO getEventRecord(Long id) {
        return eventRecordMapper.selectById(id);
    }

    @Override
    public PageResult<EventRecordDO> getEventRecordPage(EventRecordPageReqVO reqVO) {
        return eventRecordMapper.selectPage(reqVO);
    }

    private void validateEventRecordExists(Long id) {
        EventRecordDO eventRecord = eventRecordMapper.selectById(id);
        if (eventRecord == null) {
            throw exception(ErrorCodeConstants.EVENT_RECORD_NOT_EXISTS);
        }
    }

    /**
     * 根据日期获取星期几
     */
    private String getWeekday(LocalDate date) {
        String[] weekdays = {"星期一", "星期二", "星期三", "星期四", "星期五", "星期六", "星期日"};
        int dayOfWeek = date.getDayOfWeek().getValue(); // 1=Monday, 7=Sunday
        return weekdays[dayOfWeek - 1];
    }

    /**
     * 根据日期获取是一年中的第几周
     */
    private Integer getWeekNumber(LocalDate date) {
        // 使用ISO 8601标准，周一为一周的第一天
        WeekFields weekFields = WeekFields.of(Locale.CHINA);
        return date.get(weekFields.weekOfWeekBasedYear());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importEventRecordList(List<EventRecordRespVO> list, Boolean updateSupport) {
        if (list == null || list.isEmpty()) {
            log.warn("[importEventRecordList] 导入列表为空");
            return 0;
        }
        
        log.info("[importEventRecordList] 开始导入，共 {} 条数据，updateSupport={}", list.size(), updateSupport);
        
        // 打印前3条数据的原始内容用于调试
        for (int i = 0; i < Math.min(3, list.size()); i++) {
            EventRecordRespVO vo = list.get(i);
            log.info("[importEventRecordList] 第{}条数据: eventDate={}, weekday={}, weekNumber={}, eventType={}, content={}", 
                    i + 1, vo.getEventDate(), vo.getWeekday(), vo.getWeekNumber(), vo.getEventType(), vo.getContent());
        }
        
        int count = 0;
        int skipCount = 0;
        int errorCount = 0;
        for (EventRecordRespVO respVO : list) {
            try {
                // 解析日期字符串为 LocalDate
                LocalDate eventDate = parseDate(respVO.getEventDate());
                if (eventDate == null) {
                    errorCount++;
                    log.warn("[importEventRecordList] 日期解析失败: '{}'", respVO.getEventDate());
                    continue;
                }
                
                // 检查是否已存在（根据日期和事务类型判断）
                EventRecordDO existingRecord = null;
                if (respVO.getEventType() != null) {
                    List<EventRecordDO> existingList = eventRecordMapper.selectList(
                            EventRecordDO::getEventDate, eventDate,
                            EventRecordDO::getEventType, respVO.getEventType()
                    );
                    if (!existingList.isEmpty()) {
                        existingRecord = existingList.get(0);
                    }
                }
                
                if (existingRecord != null) {
                    // 已存在，根据 updateSupport 决定是否更新
                    if (updateSupport) {
                        EventRecordDO updateObj = new EventRecordDO();
                        updateObj.setId(existingRecord.getId());
                        updateObj.setContent(respVO.getContent());
                        if (respVO.getTags() != null && !respVO.getTags().isEmpty()) {
                            updateObj.setTags(JSON.toJSONString(respVO.getTags()));
                        }
                        updateObj.setRemark(respVO.getRemark());
                        eventRecordMapper.updateById(updateObj);
                        count++;
                    } else {
                        skipCount++;
                    }
                } else {
                    // 不存在，新增
                    EventRecordSaveReqVO saveReqVO = new EventRecordSaveReqVO();
                    saveReqVO.setEventDate(eventDate);
                    saveReqVO.setWeekday(respVO.getWeekday());
                    // weekNumber 从 String 转换为 Integer
                    if (respVO.getWeekNumber() != null && !respVO.getWeekNumber().trim().isEmpty()) {
                        try {
                            saveReqVO.setWeekNumber(Integer.parseInt(respVO.getWeekNumber().trim()));
                        } catch (NumberFormatException e) {
                            log.warn("[importEventRecordList] weekNumber 转换失败: {}", respVO.getWeekNumber());
                        }
                    }
                    saveReqVO.setEventType(respVO.getEventType());
                    saveReqVO.setContent(respVO.getContent());
                    saveReqVO.setTags(respVO.getTags());
                    saveReqVO.setRemark(respVO.getRemark());
                    saveReqVO.setStatus(0);
                    
                    createEventRecord(saveReqVO);
                    count++;
                }
            } catch (Exception e) {
                errorCount++;
                log.warn("[importEventRecordList] 导入失败，数据: {}, 错误: {}", respVO, e.getMessage(), e);
            }
        }
        
        log.info("[importEventRecordList] 导入完成，新增 {} 条，跳过 {} 条，失败 {} 条", count, skipCount, errorCount);
        return count;
    }
    
    /**
     * 解析日期字符串为 LocalDate
     * 支持多种格式：yyyy-MM-dd, yyyy/MM/dd, yyyy年MM月dd日, Excel日期数字等
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        dateStr = dateStr.trim();
        
        // 尝试判断是否为数字（Excel日期数字）
        try {
            double numValue = Double.parseDouble(dateStr);
            // Excel 日期数字转换为 LocalDate（从 1899-12-30 开始计算）
            return LocalDate.ofEpochDay((long) (numValue - 25569));
        } catch (NumberFormatException e) {
            // 不是数字，继续尝试日期格式
        }
        
        // 尝试多种日期格式
        java.time.format.DateTimeFormatter[] formatters = {
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd"),
                java.time.format.DateTimeFormatter.ofPattern("yyyy年MM月dd日"),
                java.time.format.DateTimeFormatter.ofPattern("yyyy-M-d"),
                java.time.format.DateTimeFormatter.ofPattern("yyyy/M/d"),
                java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
        };
        
        for (java.time.format.DateTimeFormatter formatter : formatters) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }
        
        // 尝试解析为 LocalDateTime 然后取日期部分
        try {
            return java.time.LocalDateTime.parse(dateStr).toLocalDate();
        } catch (Exception e) {
            // 忽略
        }
        
        return null;
    }

    @Override
    public List<EventRecordStatisticsRespVO> getEventRecordStatistics(EventRecordStatisticsReqVO reqVO) {
        // 构建查询条件
        LambdaQueryWrapper<EventRecordDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(reqVO.getStartDate() != null, EventRecordDO::getEventDate, reqVO.getStartDate())
                   .ge(reqVO.getStartDate() != null, EventRecordDO::getEventDate, reqVO.getStartDate())
                   .le(reqVO.getEndDate() != null, EventRecordDO::getEventDate, reqVO.getEndDate())
                   .eq(reqVO.getEventType() != null, EventRecordDO::getEventType, reqVO.getEventType())
                   .like(reqVO.getTag() != null, EventRecordDO::getTags, reqVO.getTag())
                   .eq(EventRecordDO::getStatus, 0);
        
        // 查询所有符合条件的数据
        List<EventRecordDO> list = eventRecordMapper.selectList(queryWrapper);
        
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        
        Map<String, Long> countMap;
        
        // 根据统计维度分组统计
        if ("tag".equals(reqVO.getDimension())) {
            // 按标签统计
            countMap = list.stream()
                    .filter(record -> record.getTags() != null && !record.getTags().isEmpty())
                    .flatMap(record -> {
                        try {
                            List<String> tags = JSON.parseArray(record.getTags(), String.class);
                            return tags != null ? tags.stream() : null;
                        } catch (Exception e) {
                            return null;
                        }
                    })
                    .filter(tag -> tag != null && !tag.isEmpty())
                    .collect(Collectors.groupingBy(tag -> tag, Collectors.counting()));
        } else {
            // 按事务类型统计（默认）
            countMap = list.stream()
                    .filter(record -> record.getEventType() != null)
                    .collect(Collectors.groupingBy(EventRecordDO::getEventType, Collectors.counting()));
        }
        
        // 计算总数
        long totalCount = countMap.values().stream().mapToLong(Long::longValue).sum();
        
        // 转换为统计结果
        List<EventRecordStatisticsRespVO> result = countMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(entry -> {
                    EventRecordStatisticsRespVO vo = new EventRecordStatisticsRespVO();
                    vo.setName(entry.getKey());
                    vo.setCount(entry.getValue());
                    vo.setPercentage(totalCount > 0 ? (entry.getValue() * 100.0 / totalCount) : 0.0);
                    return vo;
                })
                .collect(Collectors.toList());
        
        return result;
    }

    @Override
    public List<String> getDistinctEventTypes() {
        return eventRecordMapper.selectDistinctEventTypes();
    }

}
