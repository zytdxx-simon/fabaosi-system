package com.qinlan.module.fabaosi.controller.admin.accommodation.room;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDO;
import com.qinlan.module.fabaosi.service.accommodation.room.RoomService;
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
 * 管理后台 - 住宿房间
 */
@Tag(name = "管理后台 - 住宿房间")
@RestController
@RequestMapping("/fabaosi/accommodation/room")
@Validated
public class RoomController {

    @Resource
    private RoomService roomService;

    @PostMapping("/create")
    @Operation(summary = "创建房间")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room:manage')")
    public CommonResult<Long> createRoom(@Valid @RequestBody RoomSaveReqVO reqVO) {
        return success(roomService.createRoom(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新房间")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room:manage')")
    public CommonResult<Boolean> updateRoom(@Valid @RequestBody RoomSaveReqVO reqVO) {
        roomService.updateRoom(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除房间")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room:manage')")
    public CommonResult<Boolean> deleteRoom(@RequestParam("id") Long id) {
        roomService.deleteRoom(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除房间")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room:manage')")
    public CommonResult<Boolean> deleteRoomList(@RequestParam("ids") List<Long> ids) {
        roomService.deleteRoomList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得房间")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room:manage')")
    public CommonResult<RoomRespVO> getRoom(@RequestParam("id") Long id) {
        RoomDO room = roomService.getRoom(id);
        return success(BeanUtils.toBean(room, RoomRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得房间分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room:manage')")
    public CommonResult<PageResult<RoomRespVO>> getRoomPage(@Valid RoomPageReqVO reqVO) {
        PageResult<RoomDO> pageResult = roomService.getRoomPage(reqVO);
        return success(BeanUtils.toBean(pageResult, RoomRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出房间 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:room:manage')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid RoomPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<RoomDO> list = roomService.getRoomPage(reqVO).getList();
        ExcelUtils.write(response, "房间.xls", "数据", RoomRespVO.class,
                BeanUtils.toBean(list, RoomRespVO.class));
    }

}
