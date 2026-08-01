package com.qinlan.module.fabaosi.controller.app.recruitment;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qinlan.module.fabaosi.dal.dataobject.recruitment.RecruitmentDO;
import com.qinlan.module.fabaosi.dal.mysql.recruitment.RecruitmentMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端招聘 Controller（公开接口，无需登录）
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 招聘（公开）")
@RestController
@RequestMapping("/fabaosi/mobile-recruitment")
@Validated
@PermitAll
public class MobileRecruitmentController {

    @Resource
    private RecruitmentMapper recruitmentMapper;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开招聘列表（无需登录，仅返回已启用的）")
    public CommonResult<List<RecruitmentDO>> getPublicRecruitmentList() {
        LambdaQueryWrapper<RecruitmentDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecruitmentDO::getStatus, "ENABLE");
        List<RecruitmentDO> list = recruitmentMapper.selectList(wrapper);
        return success(list);
    }

}
