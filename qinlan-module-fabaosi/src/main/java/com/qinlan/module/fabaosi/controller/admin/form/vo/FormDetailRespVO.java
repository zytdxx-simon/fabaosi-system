package com.qinlan.module.fabaosi.controller.admin.form.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 表单详情 Response VO（含字段定义合并）")
@Data
public class FormDetailRespVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "表单名称")
    private String name;

    @Schema(description = "表单类型")
    private String formType;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态：0-启用 1-停用")
    private Integer status;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "字段列表（已合并字段定义）")
    private List<FieldDetailVO> fields;

    @Schema(description = "字段详情（合并字段定义和表单局部配置）")
    @Data
    public static class FieldDetailVO {

        @Schema(description = "form_field 关联编号")
        private Long id;

        @Schema(description = "字段定义编号")
        private Long fieldDefId;

        @Schema(description = "字段编码")
        private String fieldCode;

        @Schema(description = "显示名称（已经过 override 合并）")
        private String label;

        @Schema(description = "控件类型")
        private String widgetType;

        @Schema(description = "数据类型")
        private String dataType;

        @Schema(description = "选项来源 MANUAL/DICT")
        private String optionSource;

        @Schema(description = "字典 type")
        private String optionDictType;

        @Schema(description = "手填选项 JSON")
        private String optionItems;

        @Schema(description = "占位提示")
        private String placeholder;

        @Schema(description = "默认值（已经过 override 合并）")
        private String defaultValue;

        @Schema(description = "最大长度")
        private Integer maxLength;

        @Schema(description = "最小值")
        private BigDecimal minValue;

        @Schema(description = "最大值")
        private BigDecimal maxValue;

        @Schema(description = "是否必填")
        private Boolean required;

        @Schema(description = "栅格列宽 12/24")
        private Integer colSpan;

        @Schema(description = "排序")
        private Integer sort;

    }

}
