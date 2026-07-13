package com.qinlan.module.fabaosi.dal.mysql.materialinfo;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.materialinfo.vo.MaterialInfoPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinfo.MaterialInfoDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 物资信息 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface MaterialInfoMapper extends BaseMapperX<MaterialInfoDO> {

    default PageResult<MaterialInfoDO> selectPage(MaterialInfoPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MaterialInfoDO>()
                .likeIfPresent(MaterialInfoDO::getMaterialCode, reqVO.getMaterialCode())
                .likeIfPresent(MaterialInfoDO::getMaterialName, reqVO.getMaterialName())
                .eqIfPresent(MaterialInfoDO::getCategoryId, reqVO.getCategoryId())
                .orderByDesc(MaterialInfoDO::getId));
    }

    default List<MaterialInfoDO> selectListByName(String materialName) {
        return selectList(new LambdaQueryWrapperX<MaterialInfoDO>()
                .likeIfPresent(MaterialInfoDO::getMaterialName, materialName)
                .orderByDesc(MaterialInfoDO::getId)
                .last("LIMIT 200"));
    }

    default MaterialInfoDO selectByMaterialCode(String materialCode) {
        return selectOne(MaterialInfoDO::getMaterialCode, materialCode);
    }

}
