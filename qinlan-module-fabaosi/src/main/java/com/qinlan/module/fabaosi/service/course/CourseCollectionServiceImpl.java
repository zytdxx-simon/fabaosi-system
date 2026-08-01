package com.qinlan.module.fabaosi.service.course;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionSaveReqVO;
import com.qinlan.module.fabaosi.controller.app.course.vo.AppCourseRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseCollectionCourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseCollectionDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseCollectionCourseMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseCollectionMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseTagMapper;
import com.qinlan.module.fabaosi.dal.mysql.training.TrainingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.COURSE_COLLECTION_NOT_EXISTS;

/**
 * 课程合集 Service 实现类
 *
 * @author fabaosi
 */
@Slf4j
@Service
@Validated
public class CourseCollectionServiceImpl implements CourseCollectionService {

    @Resource
    private CourseCollectionMapper courseCollectionMapper;

    @Resource
    private CourseCollectionCourseMapper courseCollectionCourseMapper;

    @Resource
    private TrainingMapper trainingMapper;

    @Resource
    private CourseTagMapper courseTagMapper;

    @Resource
    private CourseMapper courseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCourseCollection(CourseCollectionSaveReqVO createReqVO) {
        log.info("[createCourseCollection] 创建课程合集: name={}", createReqVO.getName());
        // 1. 插入合集
        CourseCollectionDO collection = CourseCollectionDO.builder()
                .name(createReqVO.getName())
                .coverImage(createReqVO.getCoverImage())
                .description(createReqVO.getDescription())
                .trainingId(createReqVO.getTrainingId())
                .courseTagId(createReqVO.getCourseTagId())
                .build();
        courseCollectionMapper.insert(collection);
        // 2. 插入关联课程
        saveCourseRelations(collection.getId(), createReqVO.getCourseIds());
        log.info("[createCourseCollection] 课程合集创建成功: id={}, courseCount={}", 
                collection.getId(), createReqVO.getCourseIds() != null ? createReqVO.getCourseIds().size() : 0);
        return collection.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCourseCollection(CourseCollectionSaveReqVO updateReqVO) {
        log.info("[updateCourseCollection] 更新课程合集: id={}", updateReqVO.getId());
        validateCourseCollectionExists(updateReqVO.getId());
        // 1. 更新合集
        CourseCollectionDO updateObj = CourseCollectionDO.builder()
                .id(updateReqVO.getId())
                .name(updateReqVO.getName())
                .coverImage(updateReqVO.getCoverImage())
                .description(updateReqVO.getDescription())
                .trainingId(updateReqVO.getTrainingId())
                .courseTagId(updateReqVO.getCourseTagId())
                .build();
        courseCollectionMapper.updateById(updateObj);
        // 2. 删除旧关联，插入新关联
        courseCollectionCourseMapper.deleteByCollectionId(updateReqVO.getId());
        saveCourseRelations(updateReqVO.getId(), updateReqVO.getCourseIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCourseCollection(Long id) {
        validateCourseCollectionExists(id);
        // 1. 删除关联
        courseCollectionCourseMapper.deleteByCollectionId(id);
        // 2. 删除合集
        courseCollectionMapper.deleteById(id);
    }

    @Override
    public CourseCollectionRespVO getCourseCollectionDetail(Long id) {
        CourseCollectionDO collection = courseCollectionMapper.selectById(id);
        if (collection == null) {
            throw exception(COURSE_COLLECTION_NOT_EXISTS);
        }
        CourseCollectionRespVO respVO = convertToRespVO(collection);
        // 查询学修班名称
        if (collection.getTrainingId() != null) {
            TrainingDO training = trainingMapper.selectById(collection.getTrainingId());
            if (training != null) {
                respVO.setTrainingName(training.getTitle());
            }
        }
        // 查询关联课程ID列表
        List<CourseCollectionCourseDO> relations = courseCollectionCourseMapper.selectListByCollectionId(id);
        respVO.setCourseIds(relations.stream()
                .map(CourseCollectionCourseDO::getCourseId)
                .collect(Collectors.toList()));
        respVO.setCourseCount(relations.size());
        return respVO;
    }

    @Override
    public CourseCollectionDO getCourseCollection(Long id) {
        return courseCollectionMapper.selectById(id);
    }

    @Override
    public PageResult<CourseCollectionRespVO> getCourseCollectionPage(CourseCollectionPageReqVO pageReqVO) {
        // 1. 查分页
        PageResult<CourseCollectionDO> pageResult = courseCollectionMapper.selectPage(pageReqVO);
        if (pageResult.getList().isEmpty()) {
            return new PageResult<>(Collections.emptyList(), pageResult.getTotal());
        }
        // 2. 批量查每个合集的课程关联
        List<Long> collectionIds = pageResult.getList().stream()
                .map(CourseCollectionDO::getId)
                .collect(Collectors.toList());
        List<CourseCollectionCourseDO> allRelations = courseCollectionCourseMapper.selectListByCollectionIds(collectionIds);
        Map<Long, Long> countMap = allRelations.stream()
                .collect(Collectors.groupingBy(CourseCollectionCourseDO::getCollectionId, Collectors.counting()));
        // 按合集分组课程ID列表（保持排序）
        Map<Long, List<Long>> courseIdsMap = allRelations.stream()
                .sorted((a, b) -> {
                    int sa = a.getSortOrder() != null ? a.getSortOrder() : 0;
                    int sb = b.getSortOrder() != null ? b.getSortOrder() : 0;
                    return Integer.compare(sa, sb);
                })
                .collect(Collectors.groupingBy(
                        CourseCollectionCourseDO::getCollectionId,
                        Collectors.mapping(CourseCollectionCourseDO::getCourseId, Collectors.toList())
                ));
        // 3. 批量查学修班名称
        List<Long> trainingIds = pageResult.getList().stream()
                .map(CourseCollectionDO::getTrainingId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> trainingNameMap = Collections.emptyMap();
        if (!trainingIds.isEmpty()) {
            List<TrainingDO> trainingList = trainingMapper.selectBatchIds(trainingIds);
            trainingNameMap = trainingList.stream()
                    .collect(Collectors.toMap(TrainingDO::getId, TrainingDO::getTitle, (a, b) -> a));
        }
        // 3.1 批量查标签名称
        List<Long> tagIds = pageResult.getList().stream()
                .map(CourseCollectionDO::getCourseTagId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> tagNameMap = Collections.emptyMap();
        if (!tagIds.isEmpty()) {
            List<CourseTagDO> tagList = courseTagMapper.selectBatchIds(tagIds);
            tagNameMap = tagList.stream()
                    .collect(Collectors.toMap(CourseTagDO::getId, CourseTagDO::getName, (a, b) -> a));
        }
        // 4. 组装结果
        Map<Long, String> finalTrainingNameMap = trainingNameMap;
        Map<Long, String> finalTagNameMap = tagNameMap;
        Map<Long, List<Long>> finalCourseIdsMap = courseIdsMap;
        List<CourseCollectionRespVO> voList = pageResult.getList().stream()
                .map(c -> {
                    CourseCollectionRespVO vo = convertToRespVO(c);
                    vo.setCourseCount(countMap.getOrDefault(c.getId(), 0L).intValue());
                    vo.setCourseIds(finalCourseIdsMap.getOrDefault(c.getId(), Collections.emptyList()));
                    if (c.getTrainingId() != null) {
                        vo.setTrainingName(finalTrainingNameMap.getOrDefault(c.getTrainingId(), ""));
                    }
                    if (c.getCourseTagId() != null) {
                        vo.setCourseTagName(finalTagNameMap.getOrDefault(c.getCourseTagId(), ""));
                    }
                    return vo;
                })
                .collect(Collectors.toList());
        return new PageResult<>(voList, pageResult.getTotal());
    }

    @Override
    public List<Long> getCourseIdsByCollectionId(Long collectionId) {
        List<CourseCollectionCourseDO> relations = courseCollectionCourseMapper.selectListByCollectionId(collectionId);
        return relations.stream()
                .map(CourseCollectionCourseDO::getCourseId)
                .collect(Collectors.toList());
    }

    @Override
    public List<AppCourseRespVO> getCollectionCoursesPage(Long collectionId, int pageNo, int pageSize) {
        // 1. 获取合集内有序课程ID
        List<Long> allCourseIds = getCourseIdsByCollectionId(collectionId);
        if (allCourseIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 2. 手动分页：按合集内排序截取当前页的ID
        int fromIndex = (pageNo - 1) * pageSize;
        if (fromIndex >= allCourseIds.size()) {
            return Collections.emptyList();
        }
        int toIndex = Math.min(fromIndex + pageSize, allCourseIds.size());
        List<Long> pageCourseIds = allCourseIds.subList(fromIndex, toIndex);
        // 3. 查询课程详情
        List<CourseDO> courses = courseMapper.selectBatchIds(pageCourseIds);
        // 按合集内排序保持顺序
        Map<Long, CourseDO> courseMap = courses.stream()
                .collect(Collectors.toMap(CourseDO::getId, c -> c, (a, b) -> a));
        List<CourseDO> orderedCourses = pageCourseIds.stream()
                .map(courseMap::get)
                .filter(c -> c != null)
                .collect(Collectors.toList());
        // 4. 批量查学修班名称 + 标签名称，组装VO
        return convertToAppCourseRespVOList(orderedCourses);
    }

    /**
     * 将课程DO列表转换为 AppCourseRespVO 列表（批量查学修班、标签名称）
     */
    private List<AppCourseRespVO> convertToAppCourseRespVOList(List<CourseDO> courses) {
        if (courses == null || courses.isEmpty()) {
            return Collections.emptyList();
        }
        // 批量查学修班名称
        Set<Long> trainingIds = courses.stream()
                .map(CourseDO::getTrainingId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, String> trainingNameMap = Collections.emptyMap();
        if (!trainingIds.isEmpty()) {
            List<TrainingDO> trainings = trainingMapper.selectBatchIds(trainingIds);
            trainingNameMap = trainings.stream()
                    .collect(Collectors.toMap(TrainingDO::getId, TrainingDO::getTitle, (a, b) -> a));
        }
        // 批量查标签名称
        Set<Long> tagIds = courses.stream()
                .map(CourseDO::getCourseTagId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, String> tagNameMap = Collections.emptyMap();
        if (!tagIds.isEmpty()) {
            List<CourseTagDO> tags = courseTagMapper.selectBatchIds(tagIds);
            tagNameMap = tags.stream()
                    .collect(Collectors.toMap(CourseTagDO::getId, CourseTagDO::getName, (a, b) -> a));
        }
        Map<Long, String> finalTrainingNameMap = trainingNameMap;
        Map<Long, String> finalTagNameMap = tagNameMap;
        return courses.stream().map(course -> {
            AppCourseRespVO vo = new AppCourseRespVO();
            vo.setId(course.getId());
            vo.setTitle(course.getTitle());
            vo.setAuthor(course.getAuthor());
            vo.setTrainingId(course.getTrainingId());
            vo.setCourseType(course.getCourseType());
            vo.setPublishTime(course.getPublishTime());
            vo.setCoverImage(course.getCoverImage());
            vo.setAudioFile(course.getAudioFile());
            vo.setCourseDuration(course.getCourseDuration());
            vo.setClickCount(course.getClickCount());
            vo.setViewCount(course.getViewCount());
            vo.setStatus(course.getStatus());
            vo.setSortOrder(course.getSortOrder());
            vo.setCreateTime(course.getCreateTime());
            vo.setCourseTagId(course.getCourseTagId());
            vo.setLectureContentType(course.getLectureContentType());
            vo.setAttachmentFile(course.getAttachmentFile());
            vo.setAttachmentName(course.getAttachmentName());
            if (course.getTrainingId() != null) {
                vo.setTrainingName(finalTrainingNameMap.getOrDefault(course.getTrainingId(), ""));
            }
            if (course.getCourseTagId() != null) {
                vo.setCourseTagName(finalTagNameMap.getOrDefault(course.getCourseTagId(), ""));
            }
            return vo;
        }).collect(Collectors.toList());
    }

    // ========== 内部方法 ==========

    private void saveCourseRelations(Long collectionId, List<Long> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return;
        }
        List<CourseCollectionCourseDO> relations = new ArrayList<>();
        for (int i = 0; i < courseIds.size(); i++) {
            relations.add(CourseCollectionCourseDO.builder()
                    .collectionId(collectionId)
                    .courseId(courseIds.get(i))
                    .sortOrder(i)
                    .build());
        }
        courseCollectionCourseMapper.insertBatch(relations);
    }

    private void validateCourseCollectionExists(Long id) {
        if (courseCollectionMapper.selectById(id) == null) {
            throw exception(COURSE_COLLECTION_NOT_EXISTS);
        }
    }

    private CourseCollectionRespVO convertToRespVO(CourseCollectionDO collection) {
        CourseCollectionRespVO respVO = new CourseCollectionRespVO();
        respVO.setId(collection.getId());
        respVO.setName(collection.getName());
        respVO.setCoverImage(collection.getCoverImage());
        respVO.setDescription(collection.getDescription());
        respVO.setTrainingId(collection.getTrainingId());
        respVO.setCourseTagId(collection.getCourseTagId());
        respVO.setCreator(collection.getCreator());
        respVO.setCreateTime(collection.getCreateTime());
        respVO.setUpdateTime(collection.getUpdateTime());
        return respVO;
    }

}
