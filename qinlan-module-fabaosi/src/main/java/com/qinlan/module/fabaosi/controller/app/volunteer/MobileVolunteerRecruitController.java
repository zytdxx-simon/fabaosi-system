package com.qinlan.module.fabaosi.controller.app.volunteer;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.dal.dataobject.volunteer.VolunteerRecruitDO;
import com.qinlan.module.fabaosi.dal.mysql.volunteer.VolunteerRecruitMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端志工招募 Controller（公开接口，无需登录）
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 志工招募（公开）")
@RestController
@RequestMapping("/fabaosi/mobile-volunteer-recruit")
@Validated
@PermitAll
public class MobileVolunteerRecruitController {

    @Resource
    private VolunteerRecruitMapper volunteerRecruitMapper;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开志工招募列表（无需登录）")
    public CommonResult<List<VolunteerRecruitDO>> getPublicVolunteerRecruitList() {
        List<VolunteerRecruitDO> list = volunteerRecruitMapper.selectList();
        return success(list);
    }

    @GetMapping("/get")
    @Operation(summary = "获取志工招募详情（无需登录）")
    public CommonResult<VolunteerRecruitDO> getVolunteerRecruit(@RequestParam("id") Long id) {
        VolunteerRecruitDO recruit = volunteerRecruitMapper.selectById(id);
        return success(recruit);
    }

}
