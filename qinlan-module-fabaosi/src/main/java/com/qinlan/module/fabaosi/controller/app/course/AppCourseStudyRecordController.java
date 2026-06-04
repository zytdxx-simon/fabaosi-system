package com.qinlan.module.fabaosi.controller.app.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.qinlan.module.fabaosi.controller.app.course.vo.AppStudyRecordCreateReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseStudyRecordDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseStudyRecordMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端 - 课程学习记录
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 课程学习记录")
@RestController
@RequestMapping("/fabaosi/course")
@Validated
public class AppCourseStudyRecordController {

    @Resource
    private CourseStudyRecordMapper courseStudyRecordMapper;

    @PostMapping("/study-record/create")
    @Operation(summary = "创建学习记录（打卡）")
    public CommonResult<Long> createStudyRecord(@Valid @RequestBody AppStudyRecordCreateReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return error(401, "请先登录后再打卡");
        }
        CourseStudyRecordDO record = new CourseStudyRecordDO();
        record.setCourseId(reqVO.getCourseId());
        record.setUserId(userId);
        record.setStudyTime(LocalDateTime.now());
        record.setStudyNotes(reqVO.getStudyNotes());
        courseStudyRecordMapper.insert(record);
        return success(record.getId());
    }

}
