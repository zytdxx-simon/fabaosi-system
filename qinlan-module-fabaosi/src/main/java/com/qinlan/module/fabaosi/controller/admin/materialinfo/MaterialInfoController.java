package com.qinlan.module.fabaosi.controller.admin.materialinfo;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialinfo.vo.MaterialInfoPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialinfo.vo.MaterialInfoRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinfo.MaterialInfoDO;
import com.qinlan.module.fabaosi.service.materialinfo.MaterialInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;

/**
 * 物资信息 Controller
 *
 * @author 法宝寺
 */
@Tag(name = "管理后台 - 物资信息")
@RestController
@RequestMapping("/fabaosi/material-info")
@Validated
public class MaterialInfoController {

    @Resource
    private MaterialInfoService materialInfoService;

    @GetMapping("/page")
    @Operation(summary = "获得物资信息分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-info:query')")
    public CommonResult<PageResult<MaterialInfoRespVO>> getMaterialInfoPage(@Validated MaterialInfoPageReqVO pageReqVO) {
        PageResult<MaterialInfoDO> pageResult = materialInfoService.getMaterialInfoPage(pageReqVO);
        return success(toBean(pageResult, MaterialInfoRespVO.class));
    }

    @GetMapping("/list-by-name")
    @Operation(summary = "根据物资名称模糊查询物资信息列表")
    @Parameter(name = "materialName", description = "物资名称", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-info:query')")
    public CommonResult<List<MaterialInfoRespVO>> getMaterialInfoListByName(@RequestParam("materialName") String materialName) {
        List<MaterialInfoDO> list = materialInfoService.getMaterialInfoListByName(materialName);
        return success(toBean(list, MaterialInfoRespVO.class));
    }

    @GetMapping("/get-by-code")
    @Operation(summary = "根据物资编码查询物资信息")
    @Parameter(name = "materialCode", description = "物资编码", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-info:query')")
    public CommonResult<MaterialInfoRespVO> getMaterialInfoByCode(@RequestParam("materialCode") String materialCode) {
        MaterialInfoDO materialInfo = materialInfoService.getMaterialInfoByCode(materialCode);
        return success(toBean(materialInfo, MaterialInfoRespVO.class));
    }

}
