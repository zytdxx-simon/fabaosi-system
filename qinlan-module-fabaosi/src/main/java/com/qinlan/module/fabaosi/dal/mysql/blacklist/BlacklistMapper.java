package com.qinlan.module.fabaosi.dal.mysql.blacklist;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 黑名单 Mapper.
 */
@Mapper
public interface BlacklistMapper extends BaseMapperX<BlacklistDO> {

}
