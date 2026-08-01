package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 房间业务详情 VO（某天某个房间的状态和床位详情）
 */
@Schema(description = "管理后台 - 房间业务详情 VO")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomBusinessDetailVO {

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "房号")
    private String roomNo;

    @Schema(description = "房间完整路径（楼栋/单元/房号）")
    private String fullPath;

    @Schema(description = "住房类型名称（女众居士寮房等）")
    private String roomTypeName;

    @Schema(description = "房间状态：OCCUPIED/DIRTY/VACANT/RESERVED")
    private String roomStatus;

    @Schema(description = "房间状态名称")
    private String roomStatusName;

    @Schema(description = "房间性别限制：MAN-男 WOMAN-女 NOLIMIT-不限")
    private String roomGender;

    @Schema(description = "房间性别限制名称")
    private String roomGenderName;

    @Schema(description = "总床位数")
    private Integer totalBeds;

    @Schema(description = "在住床位数")
    private Integer occupiedBeds;

    @Schema(description = "脏床位数")
    private Integer dirtyBeds;

    @Schema(description = "空闲床位数")
    private Integer vacantBeds;

    @Schema(description = "已预定床位数")
    private Integer reservedBeds;

    @Schema(description = "房间内总人数")
    private Integer residentCount;

    @Schema(description = "床位列表详情")
    private List<BedDetailVO> beds;

    /**
     * 床位详情
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BedDetailVO {

        @Schema(description = "床位ID")
        private Long bedId;

        @Schema(description = "床号")
        private String bedNo;

        @Schema(description = "铺位位置")
        private String position;

        @Schema(description = "铺位位置名称")
        private String positionName;

        @Schema(description = "床位状态")
        private String status;

        @Schema(description = "床位状态名称")
        private String statusName;

        @Schema(description = "当前住户ID")
        private Long residentId;

        @Schema(description = "当前住户姓名")
        private String residentName;

        @Schema(description = "当前住户分类")
        private String residentCategory;

        @Schema(description = "当前住户性别")
        private String residentGender;

        @Schema(description = "当前住户电话")
        private String residentPhone;

        @Schema(description = "入住时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime checkInTime;

        @Schema(description = "预计离开时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime expectedCheckOutTime;
    }

}
