package com.qinlan.module.fabaosi.service.fixedassetdept;

import com.qinlan.module.fabaosi.dal.dataobject.fixedassetdept.FixedAssetDeptDO;

import java.util.List;

public interface FixedAssetDeptService {

    List<FixedAssetDeptDO> getDeptTree();

    List<FixedAssetDeptDO> getDeptListByParentId(Long parentId);

    Long createDept(FixedAssetDeptDO dept);

    void updateDept(FixedAssetDeptDO dept);

    void deleteDept(Long id);

}
