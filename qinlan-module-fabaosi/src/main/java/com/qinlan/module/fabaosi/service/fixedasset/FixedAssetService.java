package com.qinlan.module.fabaosi.service.fixedasset;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetImportVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetDO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FixedAssetService {

    Long createFixedAsset(FixedAssetSaveReqVO createReqVO);

    void updateFixedAsset(FixedAssetSaveReqVO updateReqVO);

    void deleteFixedAsset(Long id);

    FixedAssetDO getFixedAsset(Long id);

    PageResult<FixedAssetDO> getFixedAssetPage(FixedAssetPageReqVO pageReqVO);

    void changeFixedAsset(FixedAssetChangeReqVO changeReqVO);

    List<FixedAssetChangeDO> getChangeHistory(Long assetId);

    int importFixedAsset(Long deptId, List<FixedAssetImportVO> importList);

    /**
     * 多Sheet导入固定资产（每个Sheet对应一个部门）
     * @return 导入结果摘要字符串
     */
    String importFixedAssetMultiSheet(MultipartFile file) throws Exception;

    /**
     * 单Sheet导入固定资产（新格式：含分类列）
     * @return 导入结果摘要字符串
     */
    String importFixedAssetSingleSheet(MultipartFile file) throws Exception;

}
