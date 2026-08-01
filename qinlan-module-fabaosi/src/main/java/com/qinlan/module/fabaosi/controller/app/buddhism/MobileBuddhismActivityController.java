package com.qinlan.module.fabaosi.controller.app.buddhism;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoRespVO;
import com.qinlan.module.fabaosi.controller.app.buddhism.vo.MobileBuddhismActivityDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.buddhism.vo.MobileBuddhismActivityRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhismactivity.BuddhismActivityDO;
import com.qinlan.module.fabaosi.dal.dataobject.finance.FinanceInfoDO;
import com.qinlan.module.fabaosi.service.buddhismactivity.BuddhismActivityService;
import com.qinlan.module.fabaosi.service.finance.FinanceInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

@Tag(name = "移动端 - 佛事活动（公开）")
@RestController
@RequestMapping("/fabaosi/mobile-buddhism-activity")
@Validated
@PermitAll
public class MobileBuddhismActivityController {

    @Resource
    private BuddhismActivityService buddhismActivityService;

    @Resource
    private FinanceInfoService financeInfoService;

    @GetMapping("/public/list")
    @Operation(summary = "获取佛事活动列表")
    public CommonResult<List<MobileBuddhismActivityRespVO>> getBuddhismActivityList() {
        List<BuddhismActivityDO> list = buddhismActivityService.getBuddhismActivityList();
        return success(BeanUtils.toBean(list, MobileBuddhismActivityRespVO.class));
    }

    @GetMapping("/public/detail")
    @Operation(summary = "获取佛事活动详情")
    @Parameter(name = "id", description = "佛事活动编号", required = true, example = "1024")
    public CommonResult<MobileBuddhismActivityDetailRespVO> getBuddhismActivityDetail(@RequestParam("id") Long id) {
        BuddhismActivityDO activity = buddhismActivityService.getBuddhismActivity(id);
        MobileBuddhismActivityDetailRespVO respVO = BeanUtils.toBean(activity, MobileBuddhismActivityDetailRespVO.class);
        if (Boolean.TRUE.equals(activity.getShowFinance())) {
            FinanceInfoDO financeInfo = financeInfoService.getEnabledFinanceInfo();
            respVO.setFinanceInfo(BeanUtils.toBean(financeInfo, FinanceInfoRespVO.class));
        }
        return success(respVO);
    }

}
