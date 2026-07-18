package com.qinlan.module.fabaosi.service.fixedassetdept;

import com.qinlan.module.fabaosi.dal.dataobject.fixedassetdept.FixedAssetDeptDO;
import com.qinlan.module.fabaosi.dal.mysql.fixedasset.FixedAssetMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetdept.FixedAssetDeptMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.FIXED_ASSET_DEPT_HAS_ASSETS;

@Slf4j
@Service
@Validated
public class FixedAssetDeptServiceImpl implements FixedAssetDeptService {

    @Resource
    private FixedAssetDeptMapper fixedAssetDeptMapper;

    @Resource
    private FixedAssetMapper fixedAssetMapper;

    @Override
    public List<FixedAssetDeptDO> getDeptTree() {
        return fixedAssetDeptMapper.selectAll();
    }

    @Override
    public List<FixedAssetDeptDO> getDeptListByParentId(Long parentId) {
        return fixedAssetDeptMapper.selectListByParentId(parentId);
    }

    @Override
    public Long createDept(FixedAssetDeptDO dept) {
        fixedAssetDeptMapper.insert(dept);
        return dept.getId();
    }

    @Override
    public void updateDept(FixedAssetDeptDO dept) {
        fixedAssetDeptMapper.updateById(dept);
    }

    @Override
    public void deleteDept(Long id) {
        // 检查该部门下是否有固定资产
        Long count = fixedAssetMapper.selectCountByDeptId(id);
        if (count != null && count > 0) {
            throw exception(FIXED_ASSET_DEPT_HAS_ASSETS);
        }
        fixedAssetDeptMapper.deleteById(id);
    }

}
