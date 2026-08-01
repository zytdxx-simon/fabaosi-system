package com.qinlan.module.fabaosi.service.fixedasset;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetImportVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetcategory.FixedAssetCategoryDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetdept.FixedAssetDeptDO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetlocation.FixedAssetLocationDO;
import com.qinlan.module.fabaosi.dal.mysql.fixedasset.FixedAssetChangeMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedasset.FixedAssetMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetcategory.FixedAssetCategoryMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetdept.FixedAssetDeptMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetlocation.FixedAssetLocationMapper;
import com.qinlan.module.fabaosi.enums.AssetChangeTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

@Slf4j
@Service
@Validated
public class FixedAssetServiceImpl implements FixedAssetService {

    /** 模糊数量默认值 */
    private static final int DEFAULT_QUANTITY_FOR_FUZZY = 1000;

    /** 需跳过的Sheet名称 */
    private static final Set<String> SKIP_SHEET_NAMES = new HashSet<>(Arrays.asList("已盘点清单", "Sheet1"));

    @Resource
    private FixedAssetMapper fixedAssetMapper;

    @Resource
    private FixedAssetChangeMapper fixedAssetChangeMapper;

    @Resource
    private FixedAssetDeptMapper fixedAssetDeptMapper;

    @Resource
    private FixedAssetLocationMapper fixedAssetLocationMapper;

    @Resource
    private FixedAssetCategoryMapper fixedAssetCategoryMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public Long createFixedAsset(FixedAssetSaveReqVO createReqVO) {
        FixedAssetDO asset = new FixedAssetDO();
        asset.setDeptId(createReqVO.getDeptId());
        asset.setAssetCode(createReqVO.getAssetCode());
        asset.setAssetName(createReqVO.getAssetName());
        asset.setSpecification(createReqVO.getSpecification());
        asset.setUnitPrice(createReqVO.getUnitPrice());
        asset.setQuantity(createReqVO.getQuantity());
        asset.setPurchaseDate(createReqVO.getPurchaseDate());
        asset.setLocation(createReqVO.getLocation());
        asset.setUserName(createReqVO.getUserName());
        asset.setHandoverDate(createReqVO.getHandoverDate());
        asset.setSupervisor(createReqVO.getSupervisor());
        asset.setRemark(createReqVO.getRemark());
        asset.setLocationId(createReqVO.getLocationId());
        asset.setCategoryId(createReqVO.getCategoryId());
        fixedAssetMapper.insert(asset);

        // 保存入库变更记录
        Map<String, Object> afterMap = buildAfterMap(asset);
        saveChangeRecord(asset.getId(), AssetChangeTypeEnum.INBOUND, new HashMap<>(), afterMap, "新增入库");

        return asset.getId();
    }

    @Override
    public void updateFixedAsset(FixedAssetSaveReqVO updateReqVO) {
        validateFixedAssetExists(updateReqVO.getId());
        FixedAssetDO updateObj = new FixedAssetDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setDeptId(updateReqVO.getDeptId());
        updateObj.setAssetCode(updateReqVO.getAssetCode());
        updateObj.setAssetName(updateReqVO.getAssetName());
        updateObj.setSpecification(updateReqVO.getSpecification());
        updateObj.setUnitPrice(updateReqVO.getUnitPrice());
        updateObj.setQuantity(updateReqVO.getQuantity());
        updateObj.setPurchaseDate(updateReqVO.getPurchaseDate());
        updateObj.setLocation(updateReqVO.getLocation());
        updateObj.setUserName(updateReqVO.getUserName());
        updateObj.setHandoverDate(updateReqVO.getHandoverDate());
        updateObj.setSupervisor(updateReqVO.getSupervisor());
        updateObj.setRemark(updateReqVO.getRemark());
        updateObj.setLocationId(updateReqVO.getLocationId());
        updateObj.setCategoryId(updateReqVO.getCategoryId());
        fixedAssetMapper.updateById(updateObj);
    }

    @Override
    public void deleteFixedAsset(Long id) {
        validateFixedAssetExists(id);
        fixedAssetMapper.deleteById(id);
    }

    private void validateFixedAssetExists(Long id) {
        if (fixedAssetMapper.selectById(id) == null) {
            throw exception(FIXED_ASSET_NOT_EXISTS);
        }
    }

    @Override
    public FixedAssetDO getFixedAsset(Long id) {
        return fixedAssetMapper.selectById(id);
    }

    @Override
    public PageResult<FixedAssetDO> getFixedAssetPage(FixedAssetPageReqVO pageReqVO) {
        return fixedAssetMapper.selectPage(pageReqVO);
    }

    @Override
    public void changeFixedAsset(FixedAssetChangeReqVO changeReqVO) {
        FixedAssetDO asset = fixedAssetMapper.selectById(changeReqVO.getId());
        if (asset == null) {
            throw exception(FIXED_ASSET_NOT_EXISTS);
        }

        // 构建变更前/后数据（只记录变更的字段，数量始终记录）
        Map<String, Object> beforeMap = new HashMap<>();
        Map<String, Object> afterMap = new HashMap<>();

        // 数量始终记录
        beforeMap.put("quantity", asset.getQuantity());
        afterMap.put("quantity", changeReqVO.getQuantity());

        // 其他字段只有变更了才记录
        String newAssetCode = changeReqVO.getAssetCode();
        if (!java.util.Objects.equals(asset.getAssetCode(), newAssetCode)) {
            beforeMap.put("assetCode", asset.getAssetCode());
            afterMap.put("assetCode", newAssetCode);
        }
        String newLocation = changeReqVO.getLocation();
        if (!java.util.Objects.equals(asset.getLocation(), newLocation)) {
            beforeMap.put("location", asset.getLocation());
            afterMap.put("location", newLocation);
        }
        String newUserName = changeReqVO.getUserName();
        if (!java.util.Objects.equals(asset.getUserName(), newUserName)) {
            beforeMap.put("userName", asset.getUserName());
            afterMap.put("userName", newUserName);
        }
        String newSupervisor = changeReqVO.getSupervisor();
        if (!java.util.Objects.equals(asset.getSupervisor(), newSupervisor)) {
            beforeMap.put("supervisor", asset.getSupervisor());
            afterMap.put("supervisor", newSupervisor);
        }
        Long newCategoryId = changeReqVO.getCategoryId();
        if (!java.util.Objects.equals(asset.getCategoryId(), newCategoryId)) {
            beforeMap.put("categoryId", asset.getCategoryId());
            afterMap.put("categoryId", newCategoryId);
        }

        // 执行变更
        FixedAssetDO updateObj = new FixedAssetDO();
        updateObj.setId(changeReqVO.getId());
        if (StrUtil.isNotBlank(newAssetCode)) {
            updateObj.setAssetCode(newAssetCode);
        }
        if (changeReqVO.getQuantity() != null) {
            updateObj.setQuantity(changeReqVO.getQuantity());
        }
        if (StrUtil.isNotBlank(newLocation)) {
            updateObj.setLocation(newLocation);
        }
        if (StrUtil.isNotBlank(newUserName)) {
            updateObj.setUserName(newUserName);
        }
        if (StrUtil.isNotBlank(newSupervisor)) {
            updateObj.setSupervisor(newSupervisor);
        }
        if (newCategoryId != null) {
            updateObj.setCategoryId(newCategoryId);
        }
        fixedAssetMapper.updateById(updateObj);

        saveChangeRecord(changeReqVO.getId(), changeReqVO.getChangeType(), beforeMap, afterMap, changeReqVO.getRemark());
        log.info("[changeFixedAsset] 固定资产变更成功, 资产ID={}", changeReqVO.getId());
    }

    @Override
    public List<FixedAssetChangeDO> getChangeHistory(Long assetId) {
        return fixedAssetChangeMapper.selectByAssetId(assetId);
    }

    @Override
    public int importFixedAsset(Long deptId, List<FixedAssetImportVO> importList) {
        int count = 0;
        for (FixedAssetImportVO importVO : importList) {
            FixedAssetDO asset = new FixedAssetDO();
            asset.setDeptId(deptId);
            asset.setAssetCode(importVO.getAssetCode());
            asset.setAssetName(importVO.getAssetName());
            asset.setSpecification(importVO.getSpecification());
            asset.setUnitPrice(importVO.getUnitPrice());
            asset.setQuantity(importVO.getQuantity() != null ? importVO.getQuantity() : 1);
            asset.setPurchaseDate(importVO.getPurchaseDate());
            asset.setLocation(importVO.getLocation());
            asset.setUserName(importVO.getUserName());
            asset.setHandoverDate(importVO.getHandoverDate());
            asset.setSupervisor(importVO.getSupervisor());
            asset.setRemark(importVO.getRemark());
            fixedAssetMapper.insert(asset);

            // 保存入库变更记录
            Map<String, Object> afterMap = buildAfterMap(asset);
            saveChangeRecord(asset.getId(), AssetChangeTypeEnum.INBOUND, new HashMap<>(), afterMap, "导入入库");
            count++;
        }
        return count;
    }

    private Map<String, Object> buildAfterMap(FixedAssetDO asset) {
        Map<String, Object> map = new HashMap<>();
        map.put("assetCode", asset.getAssetCode());
        map.put("assetName", asset.getAssetName());
        map.put("specification", asset.getSpecification());
        map.put("unitPrice", asset.getUnitPrice());
        map.put("quantity", asset.getQuantity());
        map.put("purchaseDate", asset.getPurchaseDate());
        map.put("location", asset.getLocation());
        map.put("userName", asset.getUserName());
        map.put("handoverDate", asset.getHandoverDate());
        map.put("supervisor", asset.getSupervisor());
        return map;
    }

    private void saveChangeRecord(Long assetId, String changeType, Map<String, Object> beforeData, Map<String, Object> afterData, String remark) {
        Long modifierId = SecurityFrameworkUtils.getLoginUserId();
        String modifierName = SecurityFrameworkUtils.getLoginUserNickname();

        FixedAssetChangeDO changeRecord = new FixedAssetChangeDO();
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
        fixedAssetChangeMapper.insert(changeRecord);
    }

    // ========== 多Sheet导入 ==========

    @Override
    public String importFixedAssetMultiSheet(MultipartFile file) throws Exception {
        int totalCount = 0;
        int skippedSheetCount = 0;
        StringBuilder result = new StringBuilder();
        // 缓存已查找/创建的部门，避免重复查询
        Map<String, Long> deptNameToIdMap = new HashMap<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            int totalSheets = workbook.getNumberOfSheets();
            result.append("共").append(totalSheets).append("个Sheet\n");

            for (int s = 0; s < totalSheets; s++) {
                Sheet sheet = workbook.getSheetAt(s);
                String sheetName = sheet.getSheetName();

                // 跳过无效Sheet
                if (SKIP_SHEET_NAMES.contains(sheetName)) {
                    log.info("[importFixedAssetMultiSheet] 跳过Sheet[{}]: '{}' 在跳过列表中", s, sheetName);
                    result.append("  跳过: '").append(sheetName).append("' (在跳过列表中)\n");
                    skippedSheetCount++;
                    continue;
                }

                // Sheet名称即为部门名称，去除开头可能的英文字母前缀（如"Q流通处"→"流通处"）
                String deptName = sheetName.trim().replaceAll("^[A-Za-z]+", "");
                if (StrUtil.isBlank(deptName)) {
                    deptName = sheetName.trim();
                }

                // 动态查找表头行（包含"序号"或"资产名称"的行），数据从表头行的下一行开始
                int headerRowIndex = -1;
                for (int r = 0; r <= Math.min(9, sheet.getLastRowNum()); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    String colA = getCellStringValue(row.getCell(0));
                    String colC = getCellStringValue(row.getCell(2));
                    if ((StrUtil.isNotBlank(colA) && colA.contains("序号"))
                            || (StrUtil.isNotBlank(colC) && colC.contains("资产名称"))) {
                        headerRowIndex = r;
                        break;
                    }
                }

                if (headerRowIndex < 0) {
                    log.warn("[importFixedAssetMultiSheet] 跳过Sheet[{}]: '{}' - 前10行未找到表头行（含'序号'或'资产名称'）", s, sheetName);
                    result.append("  跳过: '").append(sheetName).append("' → 部门='").append(deptName).append("' (未找到表头行)\n");
                    skippedSheetCount++;
                    continue;
                }
                int dataStartRow = headerRowIndex + 1;
                log.info("[importFixedAssetMultiSheet] Sheet[{}] '{}' -> 部门='{}', 表头行={}, 数据起始行={}", s, sheetName, deptName, headerRowIndex + 1, dataStartRow + 1);

                // 查找或创建部门
                Long deptId = deptNameToIdMap.computeIfAbsent(deptName, name -> {
                    FixedAssetDeptDO existing = fixedAssetDeptMapper.selectByName(name);
                    if (existing != null) return existing.getId();
                    FixedAssetDeptDO newDept = new FixedAssetDeptDO();
                    newDept.setName(name);
                    newDept.setParentId(null);
                    newDept.setSort(0);
                    fixedAssetDeptMapper.insert(newDept);
                    return newDept.getId();
                });

                // ====== 第一遍：收集当前Sheet所有不重复的地点名称 ======
                Set<String> uniqueLocations = new LinkedHashSet<>();
                for (int r = dataStartRow; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    String assetName = getCellStringValue(row.getCell(2));
                    if (StrUtil.isBlank(assetName)) continue;
                    String loc = getCellStringValue(row.getCell(7));
                    if (StrUtil.isNotBlank(loc)) {
                        uniqueLocations.add(loc.trim());
                    }
                }

                // ====== 地点去重写入：查找或创建地点记录，建立 name → id 映射 ======
                Map<String, Long> locationNameToIdMap = new HashMap<>();
                for (String locName : uniqueLocations) {
                    FixedAssetLocationDO existLoc = fixedAssetLocationMapper.selectByNameAndDeptId(locName, deptId);
                    if (existLoc != null) {
                        locationNameToIdMap.put(locName, existLoc.getId());
                    } else {
                        FixedAssetLocationDO newLoc = new FixedAssetLocationDO();
                        newLoc.setDeptId(deptId);
                        newLoc.setParentId(null);
                        newLoc.setName(locName);
                        newLoc.setSort(0);
                        fixedAssetLocationMapper.insert(newLoc);
                        locationNameToIdMap.put(locName, newLoc.getId());
                    }
                }

                // ====== 第二遍：读取数据行并导入 ======
                int sheetCount = 0;
                int skippedRowCount = 0;
                for (int r = dataStartRow; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        skippedRowCount++;
                        continue;
                    }

                    // 读取资产名称（第C列，index=2）
                    String assetName = getCellStringValue(row.getCell(2));
                    if (StrUtil.isBlank(assetName)) {
                        // 检查该行是否整行为空（判断是否为有效数据行）
                        boolean hasAnyData = false;
                        for (int c = 0; c <= 11; c++) {
                            if (StrUtil.isNotBlank(getCellStringValue(row.getCell(c)))) {
                                hasAnyData = true;
                                break;
                            }
                        }
                        if (hasAnyData) {
                            log.debug("[importFixedAssetMultiSheet] Sheet '{}' 第{}行: 资产名称为空，跳过该行", sheetName, r + 1);
                        }
                        skippedRowCount++;
                        continue;
                    }

                    // 构建资产对象
                    FixedAssetDO asset = new FixedAssetDO();
                    asset.setDeptId(deptId);
                    asset.setAssetCode(getCellStringValue(row.getCell(1)));       // B列：资产编号
                    asset.setAssetName(assetName);                                  // C列：资产名称
                    asset.setSpecification(getCellStringValue(row.getCell(3)));     // D列：规格/型号
                    asset.setUnitPrice(parsePrice(getCellStringValue(row.getCell(4)))); // E列：单价
                    asset.setQuantity(parseQuantity(getCellStringValue(row.getCell(5)))); // F列：数量
                    asset.setPurchaseDate(parseDate(getCellStringValue(row.getCell(6)))); // G列：购入日期
                    String location = getCellStringValue(row.getCell(7));           // H列：使用/保管地点
                    if (StrUtil.isNotBlank(location)) {
                        location = location.trim();
                        asset.setLocation(location);
                        asset.setLocationId(locationNameToIdMap.get(location));
                    } else {
                        asset.setLocation("未填写地点");
                    }
                    asset.setUserName(getCellStringValue(row.getCell(8)));          // I列：使用人/保管人
                    asset.setHandoverDate(parseDate(getCellStringValue(row.getCell(9)))); // J列：交接日期
                    asset.setSupervisor(getCellStringValue(row.getCell(10)));       // K列：监管人
                    asset.setRemark(getCellStringValue(row.getCell(11)));           // L列：备注

                    fixedAssetMapper.insert(asset);

                    // 保存入库变更记录
                    Map<String, Object> afterMap = buildAfterMap(asset);
                    String importRemark = buildImportRemark();
                    saveChangeRecord(asset.getId(), AssetChangeTypeEnum.INBOUND, new HashMap<>(), afterMap, importRemark);
                    totalCount++;
                    sheetCount++;
                }
                log.info("[importFixedAssetMultiSheet] Sheet[{}] '{}' 导入完成，导入{}条，跳过{}行", s, sheetName, sheetCount, skippedRowCount);
                result.append("  '").append(sheetName).append("' → 部门='").append(deptName).append("': 导入").append(sheetCount).append("条");
                if (skippedRowCount > 0) {
                    result.append("，跳过").append(skippedRowCount).append("行");
                }
                result.append("\n");
            }
        }
        result.append("总计导入: ").append(totalCount).append("条，跳过Sheet: ").append(skippedSheetCount).append("个");
        log.info("[importFixedAssetMultiSheet] 固定资产多Sheet导入完成\n{}", result);
        return result.toString();
    }

    /**
     * 获取单元格的字符串值
     */
    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                double numVal = cell.getNumericCellValue();
                if (numVal == Math.floor(numVal) && !Double.isInfinite(numVal)) {
                    return String.valueOf((long) numVal);
                }
                return String.valueOf(numVal);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue().trim();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception e2) {
                        return null;
                    }
                }
            default:
                return null;
        }
    }

    /**
     * 清洗单价：去除¥、元、千等字符，提取数字
     */
    private BigDecimal parsePrice(String str) {
        if (StrUtil.isBlank(str)) return null;
        // 去除常见干扰字符
        String cleaned = str.replace("¥", "").replace("￥", "")
                .replace("元", "").replace("千", "000")
                .replace(",", "").replace("，", "")
                .trim();
        // 提取数字部分
        Matcher matcher = Pattern.compile("(\\d+\\.?\\d*)").matcher(cleaned);
        if (matcher.find()) {
            try {
                return new BigDecimal(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 解析数量：支持数字和"若干"→DEFAULT_QUANTITY_FOR_FUZZY
     */
    private Integer parseQuantity(String str) {
        if (StrUtil.isBlank(str)) return 1;
        str = str.trim();
        if ("若干".equals(str)) return DEFAULT_QUANTITY_FOR_FUZZY;
        // 提取数字
        Matcher matcher = Pattern.compile("(\\d+)").matcher(str);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 1;
    }

    /**
     * 解析日期：支持多种格式
     */
    private LocalDate parseDate(String str) {
        if (StrUtil.isBlank(str)) return null;
        str = str.trim();
        // 去除Y前缀
        if (str.startsWith("Y") || str.startsWith("y")) {
            str = str.substring(1);
        }
        // 尝试多种日期格式
        String[] patterns = {"yyyy.MM.dd", "yyyy.M.d", "yyyy-MM-dd", "yyyy-M-d", "yyyy/MM/dd", "yyyy/M/d"};
        for (String pattern : patterns) {
            try {
                return LocalDate.parse(str, DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
            }
        }
        // 尝试ISO格式
        try {
            return LocalDate.parse(str);
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * 构建导入变更原因：日期 + 操作人 + 导入
     */
    private String buildImportRemark() {
        String dateStr = LocalDate.now().toString();
        String modifierName = SecurityFrameworkUtils.getLoginUserNickname();
        return dateStr + " " + (StrUtil.isNotBlank(modifierName) ? modifierName : "系统") + " 导入";
    }

    // ========== 单Sheet导入（新格式：含分类列） ==========

    @Override
    public String importFixedAssetSingleSheet(MultipartFile file) throws Exception {
        int totalCount = 0;
        int skippedRowCount = 0;
        StringBuilder result = new StringBuilder();

        // 缓存已查找/创建的分类，避免重复查询
        Map<String, Long> categoryNameToIdMap = new HashMap<>();
        // 缓存已查找/创建的地点，避免重复查询
        Map<String, Long> locationNameToIdMap = new HashMap<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            String sheetName = sheet.getSheetName();
            log.info("[importFixedAssetSingleSheet] Sheet名称: '{}'", sheetName);

            // 动态查找表头行（包含"序号"和"资产名称"的行）
            int headerRowIndex = -1;
            for (int r = 0; r <= Math.min(9, sheet.getLastRowNum()); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                String colA = getCellStringValue(row.getCell(0));
                String colD = getCellStringValue(row.getCell(3));
                if ((StrUtil.isNotBlank(colA) && colA.contains("序号"))
                        && (StrUtil.isNotBlank(colD) && colD.contains("资产名称"))) {
                    headerRowIndex = r;
                    break;
                }
            }

            if (headerRowIndex < 0) {
                log.warn("[importFixedAssetSingleSheet] 未找到表头行（前10行未找到同时含'序号'和'资产名称'的行）");
                return "导入失败：未找到表头行（请确保表头包含'序号'和'资产名称'列）";
            }

            int dataStartRow = headerRowIndex + 1;
            log.info("[importFixedAssetSingleSheet] 表头行={}, 数据起始行={}", headerRowIndex + 1, dataStartRow + 1);

            // ====== 第一遍：收集所有不重复的分类名称和地点名称 ======
            Set<String> uniqueCategories = new LinkedHashSet<>();
            Set<String> uniqueLocations = new LinkedHashSet<>();
            for (int r = dataStartRow; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                String assetName = getCellStringValue(row.getCell(3)); // D列：资产名称
                if (StrUtil.isBlank(assetName)) continue;

                String categoryName = getCellStringValue(row.getCell(1)); // B列：分类
                if (StrUtil.isNotBlank(categoryName)) {
                    uniqueCategories.add(categoryName.trim());
                }

                String location = getCellStringValue(row.getCell(9)); // J列：使用/保管地点
                if (StrUtil.isNotBlank(location)) {
                    uniqueLocations.add(location.trim());
                }
            }

            // ====== 分类去重写入 ======
            for (String catName : uniqueCategories) {
                FixedAssetCategoryDO existCat = fixedAssetCategoryMapper.selectByName(catName);
                if (existCat != null) {
                    categoryNameToIdMap.put(catName, existCat.getId());
                } else {
                    FixedAssetCategoryDO newCat = new FixedAssetCategoryDO();
                    newCat.setName(catName);
                    newCat.setParentId(null);
                    newCat.setSort(0);
                    newCat.setStatus(0);
                    fixedAssetCategoryMapper.insert(newCat);
                    categoryNameToIdMap.put(catName, newCat.getId());
                }
            }

            // ====== 地点去重写入 ======
            for (String locName : uniqueLocations) {
                FixedAssetLocationDO existLoc = fixedAssetLocationMapper.selectByName(locName);
                if (existLoc != null) {
                    locationNameToIdMap.put(locName, existLoc.getId());
                } else {
                    FixedAssetLocationDO newLoc = new FixedAssetLocationDO();
                    newLoc.setName(locName);
                    newLoc.setParentId(null);
                    newLoc.setSort(0);
                    fixedAssetLocationMapper.insert(newLoc);
                    locationNameToIdMap.put(locName, newLoc.getId());
                }
            }

            // ====== 第二遍：读取数据行并导入 ======
            for (int r = dataStartRow; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    skippedRowCount++;
                    continue;
                }

                // 读取资产名称（D列，index=3）
                String assetName = getCellStringValue(row.getCell(3));
                if (StrUtil.isBlank(assetName)) {
                    // 检查该行是否整行为空
                    boolean hasAnyData = false;
                    for (int c = 0; c <= 13; c++) {
                        if (StrUtil.isNotBlank(getCellStringValue(row.getCell(c)))) {
                            hasAnyData = true;
                            break;
                        }
                    }
                    if (hasAnyData) {
                        log.debug("[importFixedAssetSingleSheet] 第{}行: 资产名称为空，跳过该行", r + 1);
                    }
                    skippedRowCount++;
                    continue;
                }

                // 构建资产对象
                FixedAssetDO asset = new FixedAssetDO();
                // A列(0): 序号 - 不存储
                String categoryName = getCellStringValue(row.getCell(1)); // B列：分类
                if (StrUtil.isNotBlank(categoryName)) {
                    asset.setCategoryId(categoryNameToIdMap.get(categoryName.trim()));
                }
                asset.setAssetCode(getCellStringValue(row.getCell(2)));       // C列：资产编号
                asset.setAssetName(assetName);                                  // D列：资产名称
                asset.setSpecification(getCellStringValue(row.getCell(4)));     // E列：规格/型号
                asset.setUnitPrice(parsePrice(getCellStringValue(row.getCell(5)))); // F列：单价
                asset.setQuantity(parseQuantity(getCellStringValue(row.getCell(6)))); // G列：数量
                asset.setPurchaseDate(parseDate(getCellStringValue(row.getCell(7)))); // H列：购入日期
                // I列(8): 存放地点 - 暂不存储
                String location = getCellStringValue(row.getCell(9));           // J列：使用/保管地点
                if (StrUtil.isNotBlank(location)) {
                    location = location.trim();
                    asset.setLocation(location);
                    asset.setLocationId(locationNameToIdMap.get(location));
                } else {
                    asset.setLocation("未填写地点");
                }
                asset.setUserName(getCellStringValue(row.getCell(10)));         // K列：使用人/保管人
                asset.setHandoverDate(parseDate(getCellStringValue(row.getCell(11)))); // L列：交接日期
                asset.setSupervisor(getCellStringValue(row.getCell(12)));       // M列：监管人
                asset.setRemark(getCellStringValue(row.getCell(13)));           // N列：备注

                fixedAssetMapper.insert(asset);

                // 保存入库变更记录
                Map<String, Object> afterMap = buildAfterMap(asset);
                String importRemark = buildImportRemark();
                saveChangeRecord(asset.getId(), AssetChangeTypeEnum.INBOUND, new HashMap<>(), afterMap, importRemark);
                totalCount++;
            }
        }

        result.append("导入完成：共导入").append(totalCount).append("条");
        if (skippedRowCount > 0) {
            result.append("，跳过").append(skippedRowCount).append("行");
        }
        log.info("[importFixedAssetSingleSheet] 固定资产单Sheet导入完成：{}", result);
        return result.toString();
    }

}
