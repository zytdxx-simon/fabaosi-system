package com.qinlan.module.fabaosi.service.warehouseasset;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetImportVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialcategory.MaterialCategoryDO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetDO;
import com.qinlan.module.fabaosi.dal.mysql.materialcategory.MaterialCategoryMapper;
import com.qinlan.module.fabaosi.dal.mysql.warehouseasset.WarehouseAssetChangeMapper;
import com.qinlan.module.fabaosi.dal.mysql.warehouseasset.WarehouseAssetMapper;
import com.qinlan.module.fabaosi.enums.AssetChangeTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 库房资产 Service 实现类
 *
 * @author 法宝寺
 */
@Slf4j
@Service
@Validated
public class WarehouseAssetServiceImpl implements WarehouseAssetService {

    /** “若干”等模糊数量词的默认数量 */
    private static final int DEFAULT_QUANTITY_FOR_FUZZY = 1000;

    @Resource
    private WarehouseAssetMapper warehouseAssetMapper;

    @Resource
    private WarehouseAssetChangeMapper warehouseAssetChangeMapper;

    @Resource
    private MaterialCategoryMapper materialCategoryMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public Long createWarehouseAsset(WarehouseAssetSaveReqVO createReqVO) {
        WarehouseAssetDO asset = new WarehouseAssetDO();
        asset.setWarehouseId(createReqVO.getWarehouseId());
        asset.setCategoryId(createReqVO.getCategoryId());
        asset.setCategoryName(createReqVO.getCategoryName());
        asset.setMaterialCode(createReqVO.getMaterialCode());
        asset.setMaterialName(createReqVO.getMaterialName());
        asset.setSpecification(createReqVO.getSpecification());
        asset.setUnitPrice(createReqVO.getUnitPrice());
        asset.setQuantity(createReqVO.getQuantity());
        asset.setPurchaseDate(createReqVO.getPurchaseDate());
        asset.setUserName(createReqVO.getUserName());
        asset.setRemark(createReqVO.getRemark());
        warehouseAssetMapper.insert(asset);

        // 保存入库变更记录
        Map<String, Object> afterMap = new HashMap<>();
        afterMap.put("categoryName", asset.getCategoryName());
        afterMap.put("materialCode", asset.getMaterialCode());
        afterMap.put("materialName", asset.getMaterialName());
        afterMap.put("specification", asset.getSpecification());
        afterMap.put("unitPrice", asset.getUnitPrice());
        afterMap.put("quantity", asset.getQuantity());
        afterMap.put("purchaseDate", asset.getPurchaseDate());
        afterMap.put("userName", asset.getUserName());
        saveChangeRecord(asset.getId(), AssetChangeTypeEnum.INBOUND, new HashMap<>(), afterMap, "新增入库");

        return asset.getId();
    }

    @Override
    public void updateWarehouseAsset(WarehouseAssetSaveReqVO updateReqVO) {
        // 校验存在
        validateWarehouseAssetExists(updateReqVO.getId());
        // 更新
        WarehouseAssetDO updateObj = new WarehouseAssetDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setCategoryId(updateReqVO.getCategoryId());
        updateObj.setCategoryName(updateReqVO.getCategoryName());
        updateObj.setMaterialCode(updateReqVO.getMaterialCode());
        updateObj.setMaterialName(updateReqVO.getMaterialName());
        updateObj.setSpecification(updateReqVO.getSpecification());
        updateObj.setUnitPrice(updateReqVO.getUnitPrice());
        updateObj.setQuantity(updateReqVO.getQuantity());
        updateObj.setPurchaseDate(updateReqVO.getPurchaseDate());
        updateObj.setUserName(updateReqVO.getUserName());
        updateObj.setRemark(updateReqVO.getRemark());
        warehouseAssetMapper.updateById(updateObj);
    }

    @Override
    public void deleteWarehouseAsset(Long id) {
        // 校验存在
        validateWarehouseAssetExists(id);
        // 删除
        warehouseAssetMapper.deleteById(id);
    }

    private void validateWarehouseAssetExists(Long id) {
        if (warehouseAssetMapper.selectById(id) == null) {
            throw exception(WAREHOUSE_ASSET_NOT_EXISTS);
        }
    }

    @Override
    public WarehouseAssetDO getWarehouseAsset(Long id) {
        return warehouseAssetMapper.selectById(id);
    }

    @Override
    public PageResult<WarehouseAssetDO> getWarehouseAssetPage(WarehouseAssetPageReqVO pageReqVO) {
        return warehouseAssetMapper.selectPage(pageReqVO);
    }

    @Override
    public void changeWarehouseAsset(WarehouseAssetChangeReqVO changeReqVO) {
        // 校验存在
        WarehouseAssetDO asset = warehouseAssetMapper.selectById(changeReqVO.getId());
        if (asset == null) {
            throw exception(WAREHOUSE_ASSET_NOT_EXISTS);
        }

        // 确定变更后的值
        Long newCategoryId = changeReqVO.getCategoryId() != null ? changeReqVO.getCategoryId() : asset.getCategoryId();
        String newCategoryName = StrUtil.isNotBlank(changeReqVO.getCategoryName()) ? changeReqVO.getCategoryName() : asset.getCategoryName();
        String newMaterialCode = StrUtil.isNotBlank(changeReqVO.getMaterialCode()) ? changeReqVO.getMaterialCode() : asset.getMaterialCode();
        String newMaterialName = StrUtil.isNotBlank(changeReqVO.getMaterialName()) ? changeReqVO.getMaterialName() : asset.getMaterialName();
        String newSpecification = StrUtil.isNotBlank(changeReqVO.getSpecification()) ? changeReqVO.getSpecification() : asset.getSpecification();
        Integer newQuantity = changeReqVO.getQuantity() != null ? changeReqVO.getQuantity() : asset.getQuantity();
        String newUserName = StrUtil.isNotBlank(changeReqVO.getUserName()) ? changeReqVO.getUserName() : asset.getUserName();

        // 执行变更
        WarehouseAssetDO updateObj = new WarehouseAssetDO();
        updateObj.setId(changeReqVO.getId());
        updateObj.setCategoryId(newCategoryId);
        updateObj.setCategoryName(newCategoryName);
        updateObj.setMaterialCode(newMaterialCode);
        updateObj.setMaterialName(newMaterialName);
        updateObj.setSpecification(newSpecification);
        updateObj.setQuantity(newQuantity);
        updateObj.setUserName(newUserName);
        warehouseAssetMapper.updateById(updateObj);

        // 构建变更前/后数据：只记录变更的字段，但quantity始终记录
        Map<String, Object> beforeMap = new HashMap<>();
        Map<String, Object> afterMap = new HashMap<>();

        // quantity 始终记录
        beforeMap.put("quantity", asset.getQuantity());
        afterMap.put("quantity", newQuantity);

        // 其他字段只有变更了才记录
        if (!java.util.Objects.equals(asset.getCategoryId(), newCategoryId)) {
            beforeMap.put("categoryName", asset.getCategoryName());
            afterMap.put("categoryName", newCategoryName);
        }
        if (!java.util.Objects.equals(asset.getMaterialCode(), newMaterialCode)) {
            beforeMap.put("materialCode", asset.getMaterialCode());
            afterMap.put("materialCode", newMaterialCode);
        }
        if (!java.util.Objects.equals(asset.getMaterialName(), newMaterialName)) {
            beforeMap.put("materialName", asset.getMaterialName());
            afterMap.put("materialName", newMaterialName);
        }
        if (!java.util.Objects.equals(asset.getSpecification(), newSpecification)) {
            beforeMap.put("specification", asset.getSpecification());
            afterMap.put("specification", newSpecification);
        }
        if (!java.util.Objects.equals(asset.getUserName(), newUserName)) {
            beforeMap.put("userName", asset.getUserName());
            afterMap.put("userName", newUserName);
        }

        // 保存变更记录
        saveChangeRecord(changeReqVO.getId(), changeReqVO.getChangeType(), beforeMap, afterMap, changeReqVO.getRemark());

        log.info("[changeWarehouseAsset] 资产变更成功, 资产ID={}", changeReqVO.getId());
    }

    @Override
    public List<WarehouseAssetChangeDO> getChangeHistory(Long assetId) {
        return warehouseAssetChangeMapper.selectByAssetId(assetId);
    }

    @Override
    public int importWarehouseAsset(Long warehouseId, List<WarehouseAssetImportVO> importList) {
        // 第一步：收集所有资产类别，确保类别存在
        Map<String, Long> categoryNameToIdMap = ensureCategoriesExist(warehouseId, importList);

        // 构建导入变更原因：日期 + 操作人 + 导入
        String importRemark = buildImportRemark();

        // 第二步：导入资产数据
        int count = 0;
        for (WarehouseAssetImportVO importVO : importList) {
            WarehouseAssetDO asset = new WarehouseAssetDO();
            asset.setWarehouseId(warehouseId);
            asset.setCategoryName(importVO.getCategoryName());
            // 设置类别ID
            String categoryName = importVO.getCategoryName();
            if (StrUtil.isNotBlank(categoryName) && categoryNameToIdMap.containsKey(categoryName)) {
                asset.setCategoryId(categoryNameToIdMap.get(categoryName));
            }
            asset.setMaterialCode(importVO.getMaterialCode());
            asset.setMaterialName(importVO.getMaterialName());
            asset.setSpecification(importVO.getSpecification());
            asset.setUnitPrice(importVO.getUnitPrice());
            asset.setQuantity(parseQuantity(importVO.getQuantity()));
            asset.setPurchaseDate(importVO.getPurchaseDate());
            asset.setUserName(importVO.getUserName());
            asset.setRemark(importVO.getRemark());
            warehouseAssetMapper.insert(asset);

            // 保存导入变更记录
            Map<String, Object> afterMap = buildImportAfterMap(asset);
            saveChangeRecord(asset.getId(), AssetChangeTypeEnum.IMPORT, new HashMap<>(), afterMap, importRemark);

            count++;
        }
        return count;
    }

    /**
     * 构建导入后的数据Map
     */
    private Map<String, Object> buildImportAfterMap(WarehouseAssetDO asset) {
        Map<String, Object> map = new HashMap<>();
        map.put("categoryName", asset.getCategoryName());
        map.put("materialCode", asset.getMaterialCode());
        map.put("materialName", asset.getMaterialName());
        map.put("specification", asset.getSpecification());
        map.put("unitPrice", asset.getUnitPrice());
        map.put("quantity", asset.getQuantity());
        map.put("purchaseDate", asset.getPurchaseDate());
        map.put("userName", asset.getUserName());
        return map;
    }

    /**
     * 构建导入变更原因：日期 + 操作人昵称 + 导入
     */
    private String buildImportRemark() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String userName = SecurityFrameworkUtils.getLoginUserNickname();
        if (StrUtil.isBlank(userName)) {
            userName = "系统管理员";
        }
        return dateStr + " " + userName + " 导入";
    }

    /**
     * 确保导入数据中的所有资产类别都存在，不存在则创建
     * @return 类别名称 -> 类别ID 的映射
     */
    private Map<String, Long> ensureCategoriesExist(Long warehouseId, List<WarehouseAssetImportVO> importList) {
        Map<String, Long> categoryNameToIdMap = new HashMap<>();
        // 收集所有不重复的类别名称
        Set<String> categoryNames = new HashSet<>();
        for (WarehouseAssetImportVO importVO : importList) {
            if (StrUtil.isNotBlank(importVO.getCategoryName())) {
                categoryNames.add(importVO.getCategoryName().trim());
            }
        }
        // 检查每个类别是否存在，不存在则创建
        for (String categoryName : categoryNames) {
            MaterialCategoryDO existingCategory = materialCategoryMapper.selectByWarehouseIdAndName(warehouseId, categoryName);
            if (existingCategory != null) {
                categoryNameToIdMap.put(categoryName, existingCategory.getId());
            } else {
                // 创建新类别（parentId设为null表示根节点）
                MaterialCategoryDO newCategory = new MaterialCategoryDO();
                newCategory.setWarehouseId(warehouseId);
                newCategory.setName(categoryName);
                newCategory.setParentId(null);
                newCategory.setSort(0);
                materialCategoryMapper.insert(newCategory);
                categoryNameToIdMap.put(categoryName, newCategory.getId());
                log.info("[导入] 自动创建资产类别: {}", categoryName);
            }
        }
        return categoryNameToIdMap;
    }

    /**
     * 解析数量字符串，提取数字部分
     * 支持格式："3个"、"7把"、"52台"、"2副"、"七层"、"若干"等
     */
    private Integer parseQuantity(String quantityStr) {
        if (StrUtil.isBlank(quantityStr)) {
            return 1;
        }
        String trimmed = quantityStr.trim();
    
        // 处理“若干”等模糊数量词
        if ("若干".equals(trimmed)) {
            return DEFAULT_QUANTITY_FOR_FUZZY;
        }
    
        // 尝试提取开头的阿拉伯数字
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("^(\\d+)").matcher(trimmed);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return 1;
            }
        }
    
        // 尝试解析中文数字（如“七层”、“三层”）
        Integer chineseNum = parseChineseNumber(trimmed);
        if (chineseNum != null) {
            return chineseNum;
        }
    
        // 无法解析时默认为1
        return 1;
    }
    
    /**
     * 解析字符串开头的中文数字
     * 支持：零、一、二、三、四、五、六、七、八、九、十、百
     */
    private Integer parseChineseNumber(String str) {
        if (StrUtil.isBlank(str)) {
            return null;
        }
        char firstChar = str.charAt(0);
        switch (firstChar) {
            case '零': return 0;
            case '一': return 1;
            case '二': case '两': return 2;
            case '三': return 3;
            case '四': return 4;
            case '五': return 5;
            case '六': return 6;
            case '七': return 7;
            case '八': return 8;
            case '九': return 9;
            case '十': return 10;
            case '百': return 100;
            default: return null;
        }
    }

    /**
     * 保存变更记录
     */
    private void saveChangeRecord(Long assetId, String changeType, Map<String, Object> beforeData, Map<String, Object> afterData, String remark) {
        Long modifierId = SecurityFrameworkUtils.getLoginUserId();
        String modifierName = SecurityFrameworkUtils.getLoginUserNickname();

        WarehouseAssetChangeDO changeRecord = new WarehouseAssetChangeDO();
        changeRecord.setAssetId(assetId);
        changeRecord.setChangeType(changeType);
        changeRecord.setModifierId(modifierId);
        changeRecord.setModifierName(modifierName);
        changeRecord.setModifyTime(LocalDateTime.now());
        try {
            changeRecord.setBeforeData(objectMapper.writeValueAsString(beforeData));
            changeRecord.setAfterData(objectMapper.writeValueAsString(afterData));
        } catch (Exception e) {
            log.error("[saveChangeRecord] JSON序列化失败", e);
            changeRecord.setBeforeData(beforeData.toString());
            changeRecord.setAfterData(afterData.toString());
        }
        changeRecord.setRemark(remark);
        warehouseAssetChangeMapper.insert(changeRecord);
    }

}
