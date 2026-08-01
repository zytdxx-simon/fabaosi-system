package com.qinlan.module.fabaosi.controller.admin.accommodation.roomtype;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypeRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypeSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomTypeDO;
import com.qinlan.module.fabaosi.service.accommodation.roomtype.RoomTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 住宿住房类型
 */
@Tag(name = "管理后台 - 住宿住房类型")
@RestController
@RequestMapping("/fabaosi/accommodation/room-type")
@Validated
public class RoomTypeController {

    @Resource
    private RoomTypeService roomTypeService;

    @PostMapping("/create")
    @Operation(summary = "创建住房类型")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-type:manage')")
    public CommonResult<Long> createRoomType(@Valid @RequestBody RoomTypeSaveReqVO reqVO) {
        return success(roomTypeService.createRoomType(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新住房类型")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-type:manage')")
    public CommonResult<Boolean> updateRoomType(@Valid @RequestBody RoomTypeSaveReqVO reqVO) {
        roomTypeService.updateRoomType(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除住房类型")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-type:manage')")
    public CommonResult<Boolean> deleteRoomType(@RequestParam("id") Long id) {
        roomTypeService.deleteRoomType(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除住房类型")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-type:manage')")
    public CommonResult<Boolean> deleteRoomTypeList(@RequestParam("ids") List<Long> ids) {
        roomTypeService.deleteRoomTypeList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得住房类型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-type:manage')")
    public CommonResult<RoomTypeRespVO> getRoomType(@RequestParam("id") Long id) {
        RoomTypeDO roomType = roomTypeService.getRoomType(id);
        return success(BeanUtils.toBean(roomType, RoomTypeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得住房类型分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-type:manage')")
    public CommonResult<PageResult<RoomTypeRespVO>> getRoomTypePage(@Valid RoomTypePageReqVO reqVO) {
        PageResult<RoomTypeDO> pageResult = roomTypeService.getRoomTypePage(reqVO);
        return success(BeanUtils.toBean(pageResult, RoomTypeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出住房类型 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room-type:manage')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid RoomTypePageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RoomTypeDO> list = roomTypeService.getRoomTypePage(reqVO).getList();
        ExcelUtils.write(response, "住房类型.xls", "数据", RoomTypeRespVO.class,
                BeanUtils.toBean(list, RoomTypeRespVO.class));
    }

}
