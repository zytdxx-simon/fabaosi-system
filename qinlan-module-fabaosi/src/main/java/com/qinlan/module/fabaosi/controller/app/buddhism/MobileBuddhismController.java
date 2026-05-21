package com.qinlan.module.fabaosi.controller.app.buddhism;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoRespVO;
import com.qinlan.module.fabaosi.controller.app.buddhism.vo.MobileBuddhismRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhism.BuddhismDO;
import com.qinlan.module.fabaosi.dal.dataobject.finance.FinanceInfoDO;
import com.qinlan.module.fabaosi.service.buddhism.BuddhismService;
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

@Tag(name = "移动端 - 佛事（公开）")
@RestController
@RequestMapping("/fabaosi/mobile-buddhism")
@Validated
@PermitAll
public class MobileBuddhismController {

    @Resource
    private BuddhismService buddhismService;
    @Resource
    private FinanceInfoService financeInfoService;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开佛事列表")
    public CommonResult<List<MobileBuddhismRespVO>> getPublicBuddhismList() {
        List<BuddhismDO> list = buddhismService.getPublicBuddhismList();
        return success(BeanUtils.toBean(list, MobileBuddhismRespVO.class));
    }

    @GetMapping("/public/detail")
    @Operation(summary = "获取公开佛事详情")
    @Parameter(name = "id", description = "佛事编号", required = true, example = "1024")
    public CommonResult<MobileBuddhismRespVO> getPublicBuddhismDetail(@RequestParam("id") Long id) {
        BuddhismDO buddhism = buddhismService.getPublicBuddhism(id);
        MobileBuddhismRespVO respVO = BeanUtils.toBean(buddhism, MobileBuddhismRespVO.class);
        if (Boolean.TRUE.equals(buddhism.getShowFinance())) {
            FinanceInfoDO financeInfo = financeInfoService.getEnabledFinanceInfo();
            respVO.setFinanceInfo(BeanUtils.toBean(financeInfo, FinanceInfoRespVO.class));
        }
        return success(respVO);
    }

}
