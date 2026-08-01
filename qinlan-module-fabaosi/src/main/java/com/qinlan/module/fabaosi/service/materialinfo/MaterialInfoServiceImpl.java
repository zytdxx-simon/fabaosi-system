package com.qinlan.module.fabaosi.service.materialinfo;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialinfo.vo.MaterialInfoPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinfo.MaterialInfoDO;
import com.qinlan.module.fabaosi.dal.mysql.materialinfo.MaterialInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

/**
 * 物资信息 Service 实现类
 *
 * @author 法宝寺
 */
@Service
@Validated
public class MaterialInfoServiceImpl implements MaterialInfoService {

    @Resource
    private MaterialInfoMapper materialInfoMapper;

    @Override
    public Long createMaterialInfo(MaterialInfoDO createReqVO) {
        materialInfoMapper.insert(createReqVO);
        return createReqVO.getId();
    }

    @Override
    public void updateMaterialInfo(MaterialInfoDO updateReqVO) {
        materialInfoMapper.updateById(updateReqVO);
    }

    @Override
    public void deleteMaterialInfo(Long id) {
        materialInfoMapper.deleteById(id);
    }

    @Override
    public MaterialInfoDO getMaterialInfo(Long id) {
        return materialInfoMapper.selectById(id);
    }

    @Override
    public PageResult<MaterialInfoDO> getMaterialInfoPage(MaterialInfoPageReqVO pageReqVO) {
        return materialInfoMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MaterialInfoDO> getMaterialInfoListByName(String materialName) {
        return materialInfoMapper.selectListByName(materialName);
    }

    @Override
    public MaterialInfoDO getMaterialInfoByCode(String materialCode) {
        return materialInfoMapper.selectByMaterialCode(materialCode);
    }

    @Override
    public void saveOrUpdateMaterialInfo(MaterialInfoDO materialInfo) {
        MaterialInfoDO existInfo = materialInfoMapper.selectByMaterialCode(materialInfo.getMaterialCode());
        if (existInfo == null) {
            materialInfoMapper.insert(materialInfo);
        } else {
            materialInfo.setId(existInfo.getId());
            materialInfoMapper.updateById(materialInfo);
        }
    }

}
