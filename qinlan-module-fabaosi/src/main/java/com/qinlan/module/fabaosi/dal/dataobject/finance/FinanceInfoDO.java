package com.qinlan.module.fabaosi.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("fabaosi_finance_info")
@KeySequence("fabaosi_finance_info_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinanceInfoDO extends BaseDO {

    @TableId
    private Long id;

    private String contactName;

    private String contactWechatQr;

    private String contactPhone;

    private String accountName;

    private String bankCardNo;

    private String bankName;

    private String bankAccountNo;

    private String corporateQr;

    private Integer status;

    private String remark;

}
