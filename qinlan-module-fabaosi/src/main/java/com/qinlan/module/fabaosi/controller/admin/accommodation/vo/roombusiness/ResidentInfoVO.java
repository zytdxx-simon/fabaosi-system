package com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roombusiness;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 在住人员信息 Response VO")
@Data
public class ResidentInfoVO {

    @Schema(description = "人员ID")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "性别：MAN-男 WOMAN-女")
    private String gender;

    @Schema(description = "性别名称")
    private String genderName;

    @Schema(description = "人员类别：fashi-法师/僧众, jushi-居士, yigong-义工, fangke-访客, qita-其他")
    private String category;

    @Schema(description = "人员类别名称")
    private String categoryName;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "入住房间（完整路径）")
    private String roomPath;

    @Schema(description = "床位号")
    private String bedNo;

    @Schema(description = "铺位位置")
    private String positionName;

}
