package com.qinlan.module.fabaosi.dal.dataobject.dict;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 字典数据 DO（只读，用于导出时转换字典value为label）
 */
@TableName("system_dict_data")
@KeySequence("system_dict_data_seq")
@Data
public class FabaosiDictDataDO {

    /** 字典数据编号 */
    @TableId
    private Long id;

    /** 字典标签 */
    private String label;

    /** 字典值 */
    private String value;

    /** 字典类型 */
    private String dictType;

    /** 状态 */
    private Integer status;

    /** 排序 */
    private Integer sort;
}
