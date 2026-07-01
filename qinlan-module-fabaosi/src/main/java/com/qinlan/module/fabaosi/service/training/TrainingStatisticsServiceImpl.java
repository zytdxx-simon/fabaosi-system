package com.qinlan.module.fabaosi.service.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingStatisticsSummaryRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.UserCourseCompletionRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.UserStudyNotesRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseStudyRecordDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseViewRecordDO;
import com.qinlan.module.fabaosi.dal.mysql.appuser.AppUserMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseStudyRecordMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseViewRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学修统计 Service 实现类
 *
 * @author fabaosi
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingStatisticsServiceImpl implements TrainingStatisticsService {

    private final AppUserMapper appUserMapper;
    private final CourseMapper courseMapper;
    private final CourseStudyRecordMapper courseStudyRecordMapper;
    private final CourseViewRecordMapper courseViewRecordMapper;

    @Override
    public PageResult<TrainingStatisticsRespVO> getTrainingStatisticsPage(TrainingStatisticsPageReqVO pageReqVO) {
        Long trainingId = pageReqVO.getTrainingId();
        Integer minCompletionPercent = pageReqVO.getMinCompletionPercent();
        
        // 1. 获取该学修班的所有课程ID
        List<CourseDO> courses = courseMapper.selectList(new LambdaQueryWrapper<CourseDO>()
                .eq(trainingId != null, CourseDO::getTrainingId, trainingId)
                .eq(CourseDO::getStatus, "ENABLE"));
        
        if (courses.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }
        
        List<Long> courseIds = courses.stream().map(CourseDO::getId).collect(Collectors.toList());
        
        // 2. 获取所有有学习记录的用户ID
        Set<Long> userIdsWithStudyRecords = new HashSet<>();
        
        List<CourseStudyRecordDO> studyRecords = courseStudyRecordMapper.selectList(
                new LambdaQueryWrapper<CourseStudyRecordDO>()
                        .in(CourseStudyRecordDO::getCourseId, courseIds)
                        .isNotNull(CourseStudyRecordDO::getUserId));
        studyRecords.forEach(r -> userIdsWithStudyRecords.add(r.getUserId()));
        
        List<CourseViewRecordDO> viewRecords = courseViewRecordMapper.selectList(
                new LambdaQueryWrapper<CourseViewRecordDO>()
                        .in(CourseViewRecordDO::getCourseId, courseIds)
                        .isNotNull(CourseViewRecordDO::getUserId));
        viewRecords.forEach(r -> userIdsWithStudyRecords.add(r.getUserId()));
        
        if (userIdsWithStudyRecords.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }
        
        // 3. 查询用户信息
        LambdaQueryWrapper<AppUserDO> userQuery = new LambdaQueryWrapper<AppUserDO>()
                .in(AppUserDO::getId, userIdsWithStudyRecords);
        if (StringUtils.hasText(pageReqVO.getName())) {
            userQuery.like(AppUserDO::getName, pageReqVO.getName());
        }
        if (StringUtils.hasText(pageReqVO.getMobile())) {
            userQuery.like(AppUserDO::getMobile, pageReqVO.getMobile());
        }
        
        // 如果有完成比率过滤，需要全量查询后内存分页
        if (minCompletionPercent != null && minCompletionPercent > 0) {
            List<AppUserDO> allUsers = appUserMapper.selectList(userQuery);
            
            // 计算每个用户的统计数据并过滤
            List<TrainingStatisticsRespVO> filtered = allUsers.stream()
                    .map(user -> buildStatisticsVO(user, courses))
                    .filter(vo -> {
                        int total = vo.getTotalCourseCount() != null ? vo.getTotalCourseCount() : 0;
                        int completed = vo.getCompletedCourseCount() != null ? vo.getCompletedCourseCount() : 0;
                        if (total == 0) return minCompletionPercent == 0;
                        int percent = Math.round((completed * 100.0f) / total);
                        return percent >= minCompletionPercent;
                    })
                    .collect(Collectors.toList());
            
            // 手动分页
            int totalCount = filtered.size();
            int fromIndex = (pageReqVO.getPageNo() - 1) * pageReqVO.getPageSize();
            int toIndex = Math.min(fromIndex + pageReqVO.getPageSize(), totalCount);
            List<TrainingStatisticsRespVO> pageData = fromIndex < totalCount
                    ? filtered.subList(fromIndex, toIndex)
                    : Collections.emptyList();
            
            return new PageResult<>(pageData, (long) totalCount);
        }
        
        // 无完成比率过滤，使用数据库分页
        Page<AppUserDO> page = new Page<>(pageReqVO.getPageNo(), pageReqVO.getPageSize());
        IPage<AppUserDO> userPage = appUserMapper.selectPage(page, userQuery);
        
        List<TrainingStatisticsRespVO> result = userPage.getRecords().stream()
                .map(user -> buildStatisticsVO(user, courses))
                .collect(Collectors.toList());
        
        return new PageResult<>(result, userPage.getTotal());
    }

    @Override
    public TrainingStatisticsSummaryRespVO getTrainingStatisticsSummary(Long trainingId) {
        TrainingStatisticsSummaryRespVO summary = new TrainingStatisticsSummaryRespVO();
        
        // 1. 获取该学修班的所有课程
        List<CourseDO> courses = courseMapper.selectList(new LambdaQueryWrapper<CourseDO>()
                .eq(trainingId != null, CourseDO::getTrainingId, trainingId)
                .eq(CourseDO::getStatus, "ENABLE"));
        
        if (courses.isEmpty()) {
            summary.setTotalCount(0);
            summary.setCompletedCount(0);
            summary.setUncompletedCount(0);
            summary.setCompletionPercent(0);
            return summary;
        }
        
        List<Long> courseIds = courses.stream().map(CourseDO::getId).collect(Collectors.toList());
        
        // 2. 获取所有有学习记录的用户ID
        Set<Long> userIdsWithRecords = new HashSet<>();
        
        List<CourseStudyRecordDO> studyRecords = courseStudyRecordMapper.selectList(
                new LambdaQueryWrapper<CourseStudyRecordDO>()
                        .in(CourseStudyRecordDO::getCourseId, courseIds)
                        .isNotNull(CourseStudyRecordDO::getUserId));
        studyRecords.forEach(r -> userIdsWithRecords.add(r.getUserId()));
        
        List<CourseViewRecordDO> viewRecords = courseViewRecordMapper.selectList(
                new LambdaQueryWrapper<CourseViewRecordDO>()
                        .in(CourseViewRecordDO::getCourseId, courseIds)
                        .isNotNull(CourseViewRecordDO::getUserId));
        viewRecords.forEach(r -> userIdsWithRecords.add(r.getUserId()));
        
        int totalCount = userIdsWithRecords.size();
        summary.setTotalCount(totalCount);
        
        if (totalCount == 0) {
            summary.setCompletedCount(0);
            summary.setUncompletedCount(0);
            summary.setCompletionPercent(0);
            return summary;
        }
        
        // 3. 统计每个用户的完成情况
        // 构建课程时长映射
        Map<Long, Integer> courseDurationMap = courses.stream()
                .collect(Collectors.toMap(CourseDO::getId, c -> c.getCourseDuration() != null ? c.getCourseDuration() : 0));
        
        // 获取所有浏览记录
        List<CourseViewRecordDO> allViewRecords = courseViewRecordMapper.selectList(
                new LambdaQueryWrapper<CourseViewRecordDO>()
                        .in(CourseViewRecordDO::getCourseId, courseIds)
                        .in(CourseViewRecordDO::getUserId, userIdsWithRecords));
        
        // 按用户+课程汇总学习时长
        Map<Long, Map<Long, Integer>> userCourseSecondsMap = new HashMap<>();
        for (CourseViewRecordDO record : allViewRecords) {
            if (record.getUserId() != null && record.getViewSeconds() != null) {
                userCourseSecondsMap
                        .computeIfAbsent(record.getUserId(), k -> new HashMap<>())
                        .merge(record.getCourseId(), record.getViewSeconds(), Integer::sum);
            }
        }
        
        // 统计完成人数
        int completedCount = 0;
        for (Long userId : userIdsWithRecords) {
            Map<Long, Integer> courseSeconds = userCourseSecondsMap.getOrDefault(userId, Collections.emptyMap());
            boolean allCompleted = courses.stream().allMatch(course -> {
                Integer duration = courseDurationMap.getOrDefault(course.getId(), 0);
                if (duration <= 0) return false;
                int seconds = courseSeconds.getOrDefault(course.getId(), 0);
                return seconds >= duration;
            });
            if (allCompleted) {
                completedCount++;
            }
        }
        
        summary.setCompletedCount(completedCount);
        summary.setUncompletedCount(totalCount - completedCount);
        summary.setCompletionPercent(totalCount > 0 ? (int) Math.round((completedCount * 100.0) / totalCount) : 0);
        
        return summary;
    }
    
    /**
     * 构建用户学修统计VO
     */
    private TrainingStatisticsRespVO buildStatisticsVO(AppUserDO user, List<CourseDO> courses) {
        List<Long> courseIds = courses.stream().map(CourseDO::getId).collect(Collectors.toList());
        int totalCourseCount = courses.size();
        
        TrainingStatisticsRespVO vo = new TrainingStatisticsRespVO();
        vo.setUserId(user.getId());
        vo.setName(user.getName());
        vo.setGender(user.getGender());
        vo.setMobile(user.getMobile());
        vo.setEducation(user.getEducation());
        vo.setAddress(user.getAddress());
        vo.setNickname(user.getNickname());
        vo.setTotalCourseCount(totalCourseCount);
        
        // 查询该用户的学习心得数
        Long studyNotesCount = courseStudyRecordMapper.selectCount(
                new LambdaQueryWrapper<CourseStudyRecordDO>()
                        .in(CourseStudyRecordDO::getCourseId, courseIds)
                        .eq(CourseStudyRecordDO::getUserId, user.getId())
                        .isNotNull(CourseStudyRecordDO::getStudyNotes));
        vo.setStudyNotesCount(studyNotesCount.intValue());
        
        // 查询该用户完成的不同课程数（基于打卡完成：累计学习时长 >= 课程时长）
        List<CourseViewRecordDO> userViewRecords = courseViewRecordMapper.selectList(
                new LambdaQueryWrapper<CourseViewRecordDO>()
                        .in(CourseViewRecordDO::getCourseId, courseIds)
                        .eq(CourseViewRecordDO::getUserId, user.getId()));
        
        // 按课程ID汇总学习时长
        Map<Long, Integer> courseStudySecondsMap = new HashMap<>();
        for (CourseViewRecordDO record : userViewRecords) {
            if (record.getViewSeconds() != null) {
                courseStudySecondsMap.merge(record.getCourseId(), record.getViewSeconds(), Integer::sum);
            }
        }
        
        // 统计完成的课程数（累计学习时长 >= 课程时长）
        long completedCourseCount = courses.stream()
                .filter(course -> {
                    Integer duration = course.getCourseDuration();
                    if (duration == null || duration <= 0) return false;
                    int totalSeconds = courseStudySecondsMap.getOrDefault(course.getId(), 0);
                    return totalSeconds >= duration;
                })
                .count();
        vo.setCompletedCourseCount((int) completedCourseCount);
        
        return vo;
    }

    @Override
    public List<UserStudyNotesRespVO> getUserStudyNotes(Long userId, Long trainingId) {
        // 1. 获取该学修班的所有课程
        List<CourseDO> courses = courseMapper.selectList(new LambdaQueryWrapper<CourseDO>()
                .eq(trainingId != null, CourseDO::getTrainingId, trainingId)
                .eq(CourseDO::getStatus, "ENABLE"));
        
        if (courses.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Long> courseIds = courses.stream().map(CourseDO::getId).collect(Collectors.toList());
        Map<Long, String> courseTitleMap = courses.stream()
                .collect(Collectors.toMap(CourseDO::getId, CourseDO::getTitle));
        
        // 2. 查询该用户的学习心得记录
        List<CourseStudyRecordDO> records = courseStudyRecordMapper.selectList(
                new LambdaQueryWrapper<CourseStudyRecordDO>()
                        .in(CourseStudyRecordDO::getCourseId, courseIds)
                        .eq(CourseStudyRecordDO::getUserId, userId)
                        .isNotNull(CourseStudyRecordDO::getStudyNotes)
                        .orderByDesc(CourseStudyRecordDO::getCreateTime));
        
        // 3. 转换为VO
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return records.stream().map(record -> {
            UserStudyNotesRespVO vo = new UserStudyNotesRespVO();
            vo.setId(record.getId());
            vo.setCourseId(record.getCourseId());
            vo.setCourseTitle(courseTitleMap.getOrDefault(record.getCourseId(), ""));
            vo.setStudyTime(record.getStudyTime() != null ? record.getStudyTime().format(formatter) : "");
            vo.setStudyNotes(record.getStudyNotes());
            vo.setCreateTime(record.getCreateTime() != null ? record.getCreateTime().format(formatter) : "");
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<UserCourseCompletionRespVO> getUserCourseCompletion(Long userId, Long trainingId) {
        // 1. 获取该学修班的所有课程
        List<CourseDO> courses = courseMapper.selectList(new LambdaQueryWrapper<CourseDO>()
                .eq(trainingId != null, CourseDO::getTrainingId, trainingId)
                .eq(CourseDO::getStatus, "ENABLE"));
        
        if (courses.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Long> courseIds = courses.stream().map(CourseDO::getId).collect(Collectors.toList());
        
        // 2. 查询该用户的所有浏览记录
        List<CourseViewRecordDO> viewRecords = courseViewRecordMapper.selectList(
                new LambdaQueryWrapper<CourseViewRecordDO>()
                        .in(CourseViewRecordDO::getCourseId, courseIds)
                        .eq(CourseViewRecordDO::getUserId, userId));
        
        // 3. 按课程ID汇总学习时长
        Map<Long, Integer> courseStudySecondsMap = new HashMap<>();
        for (CourseViewRecordDO record : viewRecords) {
            if (record.getViewSeconds() != null) {
                courseStudySecondsMap.merge(record.getCourseId(), record.getViewSeconds(), Integer::sum);
            }
        }
        
        // 4. 构建结果
        return courses.stream().map(course -> {
            UserCourseCompletionRespVO vo = new UserCourseCompletionRespVO();
            vo.setCourseId(course.getId());
            vo.setCourseTitle(course.getTitle());
            vo.setCourseDuration(course.getCourseDuration() != null ? course.getCourseDuration() : 0);
            
            int totalSeconds = courseStudySecondsMap.getOrDefault(course.getId(), 0);
            vo.setTotalStudySeconds(totalSeconds);
            
            int duration = course.getCourseDuration() != null ? course.getCourseDuration() : 0;
            if (duration > 0) {
                int percent = Math.min(100, (int) ((totalSeconds * 100.0) / duration));
                vo.setCompletionPercent(percent);
                vo.setCompleted(totalSeconds >= duration);
            } else {
                vo.setCompletionPercent(0);
                vo.setCompleted(false);
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

}
