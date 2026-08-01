package com.qinlan.module.fabaosi.service.course;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseTagRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseTagSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseTagMapper;
import com.qinlan.module.fabaosi.dal.mysql.training.TrainingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.exception.enums.GlobalErrorCodeConstants.BAD_REQUEST;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.COURSE_TAG_IN_USE;

/**
 * 课程标签 Service 实现类
 *
 * @author fabaosi
 */
@Slf4j
@Service
@Validated
public class CourseTagServiceImpl implements CourseTagService {

    private static final String ALL_TAGS_CACHE_KEY = "fabaosi:course-tag:all";
    private static final long CACHE_TTL_HOURS = 24;

    @Resource
    private CourseTagMapper courseTagMapper;

    @Resource
    private CourseMapper courseMapper;

    @Resource
    private TrainingMapper trainingMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Long createCourseTag(CourseTagSaveReqVO createReqVO) {
        // 校验
        validateCourseTag(createReqVO);
        // 插入
        CourseTagDO tag = CourseTagDO.builder()
                .trainingId(createReqVO.getTrainingId())
                .name(createReqVO.getName())
                .sort(createReqVO.getSort() != null ? createReqVO.getSort() : 0)
                .build();
        courseTagMapper.insert(tag);
        // 清除缓存
        evictAllTagsCache();
        return tag.getId();
    }

    @Override
    public void updateCourseTag(CourseTagSaveReqVO updateReqVO) {
        // 校验存在
        validateCourseTagExists(updateReqVO.getId());
        validateCourseTag(updateReqVO);
        // 更新
        CourseTagDO updateObj = CourseTagDO.builder()
                .id(updateReqVO.getId())
                .trainingId(updateReqVO.getTrainingId())
                .name(updateReqVO.getName())
                .sort(updateReqVO.getSort())
                .build();
        courseTagMapper.updateById(updateObj);
        // 清除缓存
        evictAllTagsCache();
    }

    @Override
    public void deleteCourseTag(Long id) {
        // 校验存在
        validateCourseTagExists(id);
        // 校验是否被课程引用
        Long count = courseMapper.selectCountByCourseTagId(id);
        if (count != null && count > 0) {
            throw exception(COURSE_TAG_IN_USE);
        }
        // 删除
        courseTagMapper.deleteById(id);
        // 清除缓存
        evictAllTagsCache();
    }

    @Override
    public CourseTagDO getCourseTag(Long id) {
        return courseTagMapper.selectById(id);
    }

    @Override
    public List<CourseTagDO> getCourseTagListByTrainingId(Long trainingId) {
        return courseTagMapper.selectListByTrainingId(trainingId);
    }

    @Override
    public List<CourseTagRespVO> getAllCourseTagsWithTrainingName() {
        // 1. 尝试从 Redis 缓存读取
        try {
            String cached = stringRedisTemplate.opsForValue().get(ALL_TAGS_CACHE_KEY);
            if (cached != null) {
                List<CourseTagRespVO> result = JsonUtils.parseArray(cached, CourseTagRespVO.class);
                if (result != null && !result.isEmpty()) {
                    return result;
                }
            }
        } catch (Exception e) {
            log.warn("[getAllCourseTagsWithTrainingName] Redis缓存读取失败，回退到数据库查询", e);
        }

        // 2. 从数据库查询
        List<CourseTagRespVO> result = loadAllTagsFromDb();

        // 3. 写入 Redis 缓存
        try {
            String json = JsonUtils.toJsonString(result);
            stringRedisTemplate.opsForValue().set(ALL_TAGS_CACHE_KEY, json, CACHE_TTL_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("[getAllCourseTagsWithTrainingName] Redis缓存写入失败", e);
        }

        return result;
    }

    private List<CourseTagRespVO> loadAllTagsFromDb() {
        // 查询所有标签
        List<CourseTagDO> allTags = courseTagMapper.selectAllOrdered();
        if (allTags.isEmpty()) {
            return Collections.emptyList();
        }
        // 查询所有学修班名称
        List<Long> trainingIds = allTags.stream()
                .map(CourseTagDO::getTrainingId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> trainingNameMap = Collections.emptyMap();
        if (!trainingIds.isEmpty()) {
            List<TrainingDO> trainings = trainingMapper.selectBatchIds(trainingIds);
            trainingNameMap = trainings.stream()
                    .collect(Collectors.toMap(TrainingDO::getId, TrainingDO::getTitle, (a, b) -> a));
        }
        // 组装结果
        final Map<Long, String> finalTrainingNameMap = trainingNameMap;
        return allTags.stream().map(tag -> {
            CourseTagRespVO vo = new CourseTagRespVO();
            vo.setId(tag.getId());
            vo.setTrainingId(tag.getTrainingId());
            vo.setName(tag.getName());
            vo.setSort(tag.getSort());
            vo.setCreateTime(tag.getCreateTime());
            vo.setTrainingName(finalTrainingNameMap.getOrDefault(tag.getTrainingId(), "未知学修班"));
            return vo;
        }).collect(Collectors.toList());
    }

    private void evictAllTagsCache() {
        try {
            stringRedisTemplate.delete(ALL_TAGS_CACHE_KEY);
        } catch (Exception e) {
            log.warn("[evictAllTagsCache] Redis缓存清除失败", e);
        }
    }

    private void validateCourseTag(CourseTagSaveReqVO vo) {
        if (vo.getName() == null || vo.getName().trim().isEmpty()) {
            throw exception(BAD_REQUEST, "标签名称不能为空");
        }
        if (vo.getName().length() > 50) {
            throw exception(BAD_REQUEST, "标签名称不能超过50个字符");
        }
    }

    private void validateCourseTagExists(Long id) {
        if (id == null) {
            throw exception(BAD_REQUEST, "标签ID不能为空");
        }
        CourseTagDO tag = courseTagMapper.selectById(id);
        if (tag == null) {
            throw exception(BAD_REQUEST, "标签不存在");
        }
    }

}
