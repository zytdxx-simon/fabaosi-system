package com.qinlan.module.fabaosi.controller.admin.fixedasset;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetImportVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetRespVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetcategory.FixedAssetCategoryDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetdept.FixedAssetDeptDO;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetcategory.FixedAssetCategoryMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetdept.FixedAssetDeptMapper;
import com.qinlan.module.fabaosi.service.fixedasset.FixedAssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Tag(name = "管理后台 - 固定资产")
@RestController
@RequestMapping("/fabaosi/fixed-asset")
@Validated
public class FixedAssetController {

    @Resource
    private FixedAssetService fixedAssetService;

    @Resource
    private FixedAssetDeptMapper fixedAssetDeptMapper;

    @Resource
    private FixedAssetCategoryMapper fixedAssetCategoryMapper;

    @PostMapping("/create")
    @Operation(summary = "新增固定资产")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:create')")
    public CommonResult<Long> createFixedAsset(@Valid @RequestBody FixedAssetSaveReqVO createReqVO) {
        return CommonResult.success(fixedAssetService.createFixedAsset(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "修改固定资产")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:update')")
    public CommonResult<Boolean> updateFixedAsset(@Valid @RequestBody FixedAssetSaveReqVO updateReqVO) {
        fixedAssetService.updateFixedAsset(updateReqVO);
        return CommonResult.success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除固定资产")
    @Parameter(name = "id", description = "资产编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:delete')")
    public CommonResult<Boolean> deleteFixedAsset(@RequestParam("id") Long id) {
        fixedAssetService.deleteFixedAsset(id);
        return CommonResult.success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得固定资产详情")
    @Parameter(name = "id", description = "资产编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:query')")
    public CommonResult<FixedAssetRespVO> getFixedAsset(@RequestParam("id") Long id) {
        FixedAssetDO asset = fixedAssetService.getFixedAsset(id);
        return CommonResult.success(BeanUtils.toBean(asset, FixedAssetRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得固定资产分页列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:query')")
    public CommonResult<PageResult<FixedAssetRespVO>> getFixedAssetPage(@Valid FixedAssetPageReqVO pageReqVO) {
        PageResult<FixedAssetDO> pageResult = fixedAssetService.getFixedAssetPage(pageReqVO);
        PageResult<FixedAssetRespVO> voPageResult = BeanUtils.toBean(pageResult, FixedAssetRespVO.class);
        // 批量填充部门名称
        List<FixedAssetRespVO> list = voPageResult.getList();
        if (!list.isEmpty()) {
            Set<Long> deptIds = list.stream()
                    .map(FixedAssetRespVO::getDeptId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            if (!deptIds.isEmpty()) {
                List<FixedAssetDeptDO> depts = fixedAssetDeptMapper.selectBatchIds(deptIds);
                Map<Long, String> deptNameMap = depts.stream()
                        .collect(Collectors.toMap(FixedAssetDeptDO::getId, FixedAssetDeptDO::getName, (a, b) -> a));
                list.forEach(vo -> vo.setDeptName(deptNameMap.get(vo.getDeptId())));
            }
            // 批量填充分类名称
            Set<Long> categoryIds = list.stream()
                    .map(FixedAssetRespVO::getCategoryId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            if (!categoryIds.isEmpty()) {
                List<FixedAssetCategoryDO> categories = fixedAssetCategoryMapper.selectBatchIds(categoryIds);
                Map<Long, String> categoryNameMap = categories.stream()
                        .collect(Collectors.toMap(FixedAssetCategoryDO::getId, FixedAssetCategoryDO::getName, (a, b) -> a));
                list.forEach(vo -> vo.setCategoryName(categoryNameMap.get(vo.getCategoryId())));
            }
        }
        return CommonResult.success(voPageResult);
    }

    @PutMapping("/change")
    @Operation(summary = "变更固定资产")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:change')")
    public CommonResult<Boolean> changeFixedAsset(@Valid @RequestBody FixedAssetChangeReqVO changeReqVO) {
        fixedAssetService.changeFixedAsset(changeReqVO);
        return CommonResult.success(true);
    }

    @GetMapping("/change-history")
    @Operation(summary = "获得固定资产变更历史")
    @Parameter(name = "assetId", description = "资产编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:change-history')")
    public CommonResult<List<ChangeHistoryRespVO>> getChangeHistory(@RequestParam("assetId") Long assetId) {
        List<FixedAssetChangeDO> list = fixedAssetService.getChangeHistory(assetId);
        return CommonResult.success(BeanUtils.toBean(list, ChangeHistoryRespVO.class));
    }

    @PostMapping("/import")
    @Operation(summary = "导入固定资产")
    @Parameters({
            @Parameter(name = "deptId", description = "部门ID", required = true),
            @Parameter(name = "file", description = "Excel文件", required = true)
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:import')")
    public CommonResult<Integer> importFixedAsset(@RequestParam("deptId") Long deptId, @RequestParam("file") MultipartFile file) throws IOException {
        List<FixedAssetImportVO> list = ExcelUtils.read(file, FixedAssetImportVO.class);
        return CommonResult.success(fixedAssetService.importFixedAsset(deptId, list));
    }

    @PostMapping("/import-multi")
    @Operation(summary = "多Sheet导入固定资产（每个Sheet对应一个部门）- 旧方法，暂不调用")
    @Parameter(name = "file", description = "Excel文件", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:import')")
    public CommonResult<String> importFixedAssetMultiSheet(@RequestParam("file") MultipartFile file) throws Exception {
        return CommonResult.success(fixedAssetService.importFixedAssetMultiSheet(file));
    }

    /**
     * 单Sheet导入固定资产（新格式：含分类列）
     * 现在调用的是单sheet页面的导入方法
     */
    @PostMapping("/import-single")
    @Operation(summary = "单Sheet导入固定资产（新格式：含分类列）")
    @Parameter(name = "file", description = "Excel文件", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:import')")
    public CommonResult<String> importFixedAssetSingleSheet(@RequestParam("file") MultipartFile file) throws Exception {
        return CommonResult.success(fixedAssetService.importFixedAssetSingleSheet(file));
    }

    @GetMapping("/export-template")
    @Operation(summary = "导出模板")
    public void exportTemplate(HttpServletResponse response) throws IOException {
        ExcelUtils.write(response, "固定资产导入模板.xlsx", "", FixedAssetImportVO.class, java.util.Collections.emptyList());
    }

    // ========== VO ==========

    @Data
    public static class ChangeHistoryRespVO {
        private Long id;
        private Long assetId;
        private String changeType;
        private String changeTypeName;
        private Long modifierId;
        private String modifierName;
        private String modifyTime;
        private String beforeData;
        private String afterData;
        private String remark;
    }

}
