package com.qinlan.module.fabaosi.service.formsubmission;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.idev.excel.FastExcel;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionAdminSubmitReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionRespVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionSubmitReqVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyAccommodationDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyAccommodationRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyFeedbackDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyFeedbackRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMySubmissionDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMySubmissionRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyZhunianDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyZhunianRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppSubmissionStatusRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormFieldDO;
import com.qinlan.module.fabaosi.dal.dataobject.formfield.FormFieldDefDO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionValueDO;
import com.qinlan.module.fabaosi.dal.dataobject.dict.FabaosiDictDataDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.UnitDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BuildingDO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomTypeDO;
import com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionMapper;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionValueMapper;
import com.qinlan.module.fabaosi.dal.mysql.dict.FabaosiDictDataMapper;
import com.qinlan.module.fabaosi.dal.mysql.formfield.FormFieldDefMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedOccupancyMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.ResidentMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.UnitMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BuildingMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomTypeMapper;
import com.qinlan.module.fabaosi.enums.formfield.FormFieldEnums;
import com.qinlan.module.fabaosi.enums.SubmissionStatusEnum;
import com.qinlan.module.fabaosi.service.form.FormService;
import com.qinlan.module.fabaosi.service.formfield.FormFieldDefService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

@Slf4j
@Service
@Validated
public class FormSubmissionServiceImpl implements FormSubmissionService {

    @Resource
    private FormSubmissionMapper submissionMapper;

    @Resource
    private FormSubmissionValueMapper valueMapper;

    @Resource
    private FormService formService;

    @Resource
    private FormFieldDefService fieldDefService;

    @Resource
    private FabaosiDictDataMapper fabaosiDictDataMapper;

    @Resource
    private FormFieldDefMapper fieldDefMapper;

    @Resource
    private com.qinlan.module.fabaosi.service.blacklist.BlacklistService blacklistService;

    @Resource
    private com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper activityMapper;

    @Resource
    private com.qinlan.module.fabaosi.dal.mysql.appuser.AppUserMapper appUserMapper;

    @Resource
    private com.qinlan.module.fabaosi.dal.mysql.training.TrainingMapper trainingMapper;

    @Resource
    private BedMapper bedMapper;

    @Resource
    private BedOccupancyMapper bedOccupancyMapper;

    @Resource
    private ResidentMapper residentMapper;

    @Resource
    private RoomMapper roomMapper;

    @Resource
    private UnitMapper unitMapper;

    @Resource
    private BuildingMapper buildingMapper;

    @Resource
    private RoomTypeMapper roomTypeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(FormSubmissionSubmitReqVO reqVO) {
        // 检查登录状态
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw new RuntimeException("请先登录后再报名");
        }
        
        FormDO form = formService.validateUsableForm(reqVO.getFormId());
        List<FormFieldDO> fields = formService.listFieldsByFormId(form.getId());
        if (CollUtil.isEmpty(fields)) {
            throw exception(FORM_FIELD_EMPTY);
        }
        Map<Long, FormFieldDefDO> defMap = fieldDefService.getMap(
                CollectionUtils.convertSet(fields, FormFieldDO::getFieldDefId));
        // 索引提交值：fieldCode -> raw string
        Map<String, String> incoming = new HashMap<>();
        if (reqVO.getValues() != null) {
            for (FormSubmissionSubmitReqVO.FieldValueVO v : reqVO.getValues()) {
                incoming.put(v.getFieldCode(), v.getValue());
            }
        }

        // 检查是否已经报名（根据姓名字段）
        checkDuplicateSubmission(reqVO, defMap, incoming);

        // 检查黑名单
        checkBlacklist(incoming, reqVO.getBizId(), reqVO.getBizType());

        // 检查活动人数限制
        checkActivityParticipantLimit(reqVO);

        // 检查活动是否过期
        checkActivityExpired(reqVO);

        // 写主表
        FormSubmissionDO submission = FormSubmissionDO.builder()
                .formId(form.getId())
                .bizType(reqVO.getBizType())
                .bizId(reqVO.getBizId())
                .submitterUserId(userId)
                .submitTime(LocalDateTime.now())
                .status(SubmissionStatusEnum.PENDING) // 默认状态：待审核
                .build();
        submissionMapper.insert(submission);

        // 逐字段校验 + 转换 + 落 EAV 行
        List<FormSubmissionValueDO> rows = new ArrayList<>(fields.size());
        for (FormFieldDO ff : fields) {
            FormFieldDefDO def = defMap.get(ff.getFieldDefId());
            if (def == null) {
                continue;
            }
            String raw = incoming.get(def.getFieldCode());
            String displayLabel = StrUtil.blankToDefault(ff.getLabelOverride(), def.getLabel());
            if (StrUtil.isBlank(raw)) {
                if (Boolean.TRUE.equals(ff.getRequired())) {
                    throw exception(FORM_SUBMISSION_FIELD_REQUIRED, displayLabel);
                }
                continue;
            }
            FormSubmissionValueDO row = buildValueRow(submission.getId(), form.getId(), def, displayLabel, raw);
            rows.add(row);
        }
        if (!rows.isEmpty()) {
            valueMapper.insertBatch(rows);
        }
        return submission.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long adminSubmit(FormSubmissionAdminSubmitReqVO reqVO) {
        // 管理后台手动添加，使用当前登录管理员ID，无则使用默认
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            userId = 1L; // 默认管理员
        }

        FormDO form = formService.validateUsableForm(reqVO.getFormId());
        List<FormFieldDO> fields = formService.listFieldsByFormId(form.getId());
        if (CollUtil.isEmpty(fields)) {
            throw exception(FORM_FIELD_EMPTY);
        }
        Map<Long, FormFieldDefDO> defMap = fieldDefService.getMap(
                CollectionUtils.convertSet(fields, FormFieldDO::getFieldDefId));
        // 索引提交值：fieldCode -> raw string
        Map<String, String> incoming = new HashMap<>();
        if (reqVO.getValues() != null) {
            for (FormSubmissionAdminSubmitReqVO.FieldValueVO v : reqVO.getValues()) {
                incoming.put(v.getFieldCode(), v.getValue());
            }
        }

        // 管理员手动添加：跳过登录校验、去重校验、黑名单校验、人数限制校验
        Integer status = reqVO.getStatus() != null ? reqVO.getStatus() : SubmissionStatusEnum.APPROVED;

        // 写主表
        FormSubmissionDO submission = FormSubmissionDO.builder()
                .formId(form.getId())
                .bizType(reqVO.getBizType())
                .bizId(reqVO.getBizId())
                .submitterUserId(userId)
                .submitTime(LocalDateTime.now())
                .status(status)
                .build();
        submissionMapper.insert(submission);

        // 逐字段校验 + 转换 + 落 EAV 行
        List<FormSubmissionValueDO> rows = new ArrayList<>(fields.size());
        for (FormFieldDO ff : fields) {
            FormFieldDefDO def = defMap.get(ff.getFieldDefId());
            if (def == null) {
                continue;
            }
            String raw = incoming.get(def.getFieldCode());
            String displayLabel = StrUtil.blankToDefault(ff.getLabelOverride(), def.getLabel());
            if (StrUtil.isBlank(raw)) {
                if (Boolean.TRUE.equals(ff.getRequired())) {
                    throw exception(FORM_SUBMISSION_FIELD_REQUIRED, displayLabel);
                }
                continue;
            }
            FormSubmissionValueDO row = buildValueRow(submission.getId(), form.getId(), def, displayLabel, raw);
            rows.add(row);
        }
        if (!rows.isEmpty()) {
            valueMapper.insertBatch(rows);
        }

        log.info("管理员手动添加报名: formId={}, bizType={}, bizId={}, submissionId={}, status={}",
                form.getId(), reqVO.getBizType(), reqVO.getBizId(), submission.getId(), status);
        return submission.getId();
    }

    @Override
    public void downloadImportTemplate(Long formId, HttpServletResponse response) throws IOException {
        // 获取表单详情
        FormDetailRespVO detail = formService.getFormDetail(formId);
        List<FormDetailRespVO.FieldDetailVO> fields = detail.getFields();

        if (CollUtil.isEmpty(fields)) {
            throw exception(FORM_FIELD_EMPTY);
        }

        // 使用 Apache POI 创建 Excel（支持隐藏 sheet）
        org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();

        // 1. 创建隐藏映射 sheet
        org.apache.poi.xssf.usermodel.XSSFSheet mappingSheet = workbook.createSheet("_mapping");
        // 表头：中文标签、英文code
        org.apache.poi.xssf.usermodel.XSSFRow mappingHeader = mappingSheet.createRow(0);
        mappingHeader.createCell(0).setCellValue("字段标签");
        mappingHeader.createCell(1).setCellValue("字段编码");
        for (int i = 0; i < fields.size(); i++) {
            org.apache.poi.xssf.usermodel.XSSFRow row = mappingSheet.createRow(i + 1);
            row.createCell(0).setCellValue(fields.get(i).getLabel());
            row.createCell(1).setCellValue(fields.get(i).getFieldCode());
        }
        // 隐藏映射 sheet
        workbook.setSheetHidden(workbook.getSheetIndex(mappingSheet), true);

        // 2. 创建数据填写 sheet
        org.apache.poi.xssf.usermodel.XSSFSheet dataSheet = workbook.createSheet("填报数据");
        org.apache.poi.xssf.usermodel.XSSFRow headerRow = dataSheet.createRow(0);
        // 样式：加粗
        org.apache.poi.xssf.usermodel.XSSFCellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.xssf.usermodel.XSSFFont headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        for (int i = 0; i < fields.size(); i++) {
            org.apache.poi.xssf.usermodel.XSSFCell cell = headerRow.createCell(i);
            String label = fields.get(i).getLabel();
            // 标注必填
            if (Boolean.TRUE.equals(fields.get(i).getRequired())) {
                label = label + "*";
            }
            cell.setCellValue(label);
            cell.setCellStyle(headerStyle);
        }
        // 设置列宽
        for (int i = 0; i < fields.size(); i++) {
            dataSheet.setColumnWidth(i, 15 * 256);
        }

        // 输出
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String fileName = URLEncoder.encode(
                (detail.getName() == null ? "报名导入模板" : detail.getName() + "_导入模板") + ".xlsx",
                StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        try (OutputStream os = response.getOutputStream()) {
            workbook.write(os);
        } finally {
            workbook.close();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importExcel(MultipartFile file, Long formId, String bizType, Long bizId) throws IOException {
        FormDO form = formService.validateUsableForm(formId);
        List<FormFieldDO> fields = formService.listFieldsByFormId(form.getId());
        if (CollUtil.isEmpty(fields)) {
            throw exception(FORM_FIELD_EMPTY);
        }
        Map<Long, FormFieldDefDO> defMap = fieldDefService.getMap(
                CollectionUtils.convertSet(fields, FormFieldDO::getFieldDefId));

        // 使用 Apache POI 读取 Excel
        try (InputStream is = file.getInputStream();
             org.apache.poi.ss.usermodel.Workbook workbook = org.apache.poi.ss.usermodel.WorkbookFactory.create(is)) {

            // 1. 先读取隐藏映射 sheet，建立 中文label -> fieldCode 映射
            Map<String, String> labelToCode = new HashMap<>();
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(i);
                if ("_mapping".equals(sheet.getSheetName())) {
                    for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                        org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                        if (row == null) continue;
                        String label = getCellStringValue(row.getCell(0));
                        String code = getCellStringValue(row.getCell(1));
                        if (StrUtil.isNotBlank(label) && StrUtil.isNotBlank(code)) {
                            labelToCode.put(label, code);
                        }
                    }
                    break;
                }
            }

            // 2. 读取数据 sheet（跳过隐藏的 _mapping sheet）
            org.apache.poi.ss.usermodel.Sheet dataSheet = null;
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                org.apache.poi.ss.usermodel.Sheet s = workbook.getSheetAt(i);
                if (!"_mapping".equals(s.getSheetName()) && !workbook.isSheetHidden(i)) {
                    dataSheet = s;
                    break;
                }
            }
            // 如果没找到可见的非映射 sheet，尝试第一个非 _mapping 的 sheet
            if (dataSheet == null) {
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    org.apache.poi.ss.usermodel.Sheet s = workbook.getSheetAt(i);
                    if (!"_mapping".equals(s.getSheetName())) {
                        dataSheet = s;
                        break;
                    }
                }
            }
            if (dataSheet == null) {
                throw new RuntimeException("Excel 中未找到数据 sheet");
            }

            // 读取表头，建立列索引 -> fieldCode 映射
            org.apache.poi.ss.usermodel.Row headerRow = dataSheet.getRow(0);
            if (headerRow == null) {
                throw new RuntimeException("Excel 表头为空");
            }
            Map<Integer, String> colToFieldCode = new HashMap<>();
            for (int c = 0; c < headerRow.getLastCellNum(); c++) {
                String headerLabel = getCellStringValue(headerRow.getCell(c));
                if (StrUtil.isBlank(headerLabel)) continue;
                // 去掉必填标记 *
                headerLabel = headerLabel.replace("*", "").trim();
                // 先尝试从映射 sheet 查找，找不到则直接从字段定义查找
                String fieldCode = labelToCode.get(headerLabel);
                if (fieldCode == null) {
                    // 从字段定义中根据 label 查找
                    for (FormFieldDO ff : fields) {
                        FormFieldDefDO def = defMap.get(ff.getFieldDefId());
                        if (def != null) {
                            String ffLabel = StrUtil.blankToDefault(ff.getLabelOverride(), def.getLabel());
                            if (headerLabel.equals(ffLabel)) {
                                fieldCode = def.getFieldCode();
                                break;
                            }
                        }
                    }
                }
                if (fieldCode != null) {
                    colToFieldCode.put(c, fieldCode);
                }
            }

            // 管理后台导入，使用当前管理员ID
            Long userId = SecurityFrameworkUtils.getLoginUserId();
            if (userId == null) {
                userId = 1L;
            }

            int successCount = 0;
            // 遍历数据行
            for (int r = 1; r <= dataSheet.getLastRowNum(); r++) {
                org.apache.poi.ss.usermodel.Row dataRow = dataSheet.getRow(r);
                if (dataRow == null) continue;

                // 收集该行的字段值
                Map<String, String> incoming = new HashMap<>();
                boolean hasValue = false;
                for (Map.Entry<Integer, String> entry : colToFieldCode.entrySet()) {
                    int col = entry.getKey();
                    String code = entry.getValue();
                    String value = getCellStringValue(dataRow.getCell(col));
                    if (StrUtil.isNotBlank(value)) {
                        incoming.put(code, value);
                        hasValue = true;
                    }
                }
                if (!hasValue) continue; // 空行跳过

                // 写入主表
                FormSubmissionDO submission = FormSubmissionDO.builder()
                        .formId(form.getId())
                        .bizType(bizType)
                        .bizId(bizId)
                        .submitterUserId(userId)
                        .submitTime(LocalDateTime.now())
                        .status(SubmissionStatusEnum.APPROVED)
                        .build();
                submissionMapper.insert(submission);

                // 逐字段校验 + 转换 + 落 EAV 行
                List<FormSubmissionValueDO> rows = new ArrayList<>(fields.size());
                for (FormFieldDO ff : fields) {
                    FormFieldDefDO def = defMap.get(ff.getFieldDefId());
                    if (def == null) continue;
                    String raw = incoming.get(def.getFieldCode());
                    String displayLabel = StrUtil.blankToDefault(ff.getLabelOverride(), def.getLabel());
                    if (StrUtil.isBlank(raw)) {
                        if (Boolean.TRUE.equals(ff.getRequired())) {
                            // 导入时必填字段缺失，跳过该行并记录日志
                            log.warn("导入跳过必填字段缺失: field={}, row={}", displayLabel, r + 1);
                            continue;
                        }
                        continue;
                    }
                    try {
                        FormSubmissionValueDO valueRow = buildValueRow(submission.getId(), form.getId(), def, displayLabel, raw);
                        rows.add(valueRow);
                    } catch (Exception e) {
                        log.warn("导入字段值异常: field={}, row={}, error={}", displayLabel, r + 1, e.getMessage());
                    }
                }
                if (!rows.isEmpty()) {
                    valueMapper.insertBatch(rows);
                }
                successCount++;
            }

            log.info("Excel导入完成: formId={}, bizType={}, bizId={}, successCount={}",
                    form.getId(), bizType, bizId, successCount);
            return successCount;
        }
    }

    /**
     * 获取单元格的字符串值
     */
    private String getCellStringValue(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return null;
        }
    }

    /**
     * 检查重复报名/申请
     * 活动报名: 根据姓名字段检查
     * 住宿申请: 根据姓名(zhusuname)+手机号检查
     */
    private void checkDuplicateSubmission(FormSubmissionSubmitReqVO reqVO,
                                          Map<Long, FormFieldDefDO> defMap, 
                                          Map<String, String> incoming) {
        // 只在活动报名和住宿申请时检查
        if (StrUtil.isBlank(reqVO.getBizType()) || reqVO.getBizId() == null) {
            return;
        }
    
        // 判断是否是住宿申请
        boolean isAccommodation = "accommodation".equals(reqVO.getBizType());
    
        if (isAccommodation) {
            // 住宿申请: 检查姓名+手机号
            checkDuplicateAccommodation(reqVO, incoming);
        } else {
            // 活动报名: 检查姓名
            checkDuplicateActivity(reqVO, defMap, incoming);
        }
    }
    
    /**
     * 检查活动报名重复
     */
    private void checkDuplicateActivity(FormSubmissionSubmitReqVO reqVO,
                                       Map<Long, FormFieldDefDO> defMap,
                                       Map<String, String> incoming) {
        // 查找姓名字段 - 尝试多种可能的字段code
        String nameValue = null;
        String nameFieldCode = null;
            
        // 尝试常见的姓名字段code
        for (String possibleCode : Arrays.asList("name", "Name", "NAME", "xingming", "姓名")) {
            if (incoming.containsKey(possibleCode)) {
                nameValue = incoming.get(possibleCode);
                nameFieldCode = possibleCode;
                break;
            }
        }
            
        if (StrUtil.isBlank(nameValue)) {
            return;
        }
    
        // 查询同一活动、同一表单的所有报名记录
        List<FormSubmissionDO> existingSubmissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .eq(FormSubmissionDO::getFormId, reqVO.getFormId())
                        .eq(FormSubmissionDO::getBizType, reqVO.getBizType())
                        .eq(FormSubmissionDO::getBizId, reqVO.getBizId())
        );
            
        if (CollUtil.isEmpty(existingSubmissions)) {
            return;
        }
    
        // 检查这些报名记录中是否有相同的姓名
        Set<Long> submissionIds = CollectionUtils.convertSet(existingSubmissions, FormSubmissionDO::getId);
        List<FormSubmissionValueDO> existingValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .in(FormSubmissionValueDO::getSubmissionId, new ArrayList<>(submissionIds))
                        .eq(FormSubmissionValueDO::getFieldCode, nameFieldCode)
                        .eq(FormSubmissionValueDO::getValueString, nameValue)
        );
    
        if (CollUtil.isNotEmpty(existingValues)) {
            log.info("检测到重复报名: formId={}, bizType={}, bizId={}, name={}", 
                    reqVO.getFormId(), reqVO.getBizType(), reqVO.getBizId(), nameValue);
            ServiceException exception = (ServiceException) exception(FORM_SUBMISSION_DUPLICATE_NAME, nameValue);
            exception.setErrorCode(FORM_SUBMISSION_DUPLICATE);
            throw exception;
        }
    }
    
    /**
     * 检查住宿申请重复
     * 根据姓名(zhusuname)或手机号任一匹配即判定为重复
     */
    private void checkDuplicateAccommodation(FormSubmissionSubmitReqVO reqVO,
                                            Map<String, String> incoming) {
        // 提取姓名和手机号
        String nameValue = incoming.get("zhusuname");
        String mobileValue = null;
            
        // 尝试找到手机号字段
        for (String key : incoming.keySet()) {
            String lowerKey = key.toLowerCase();
            if (lowerKey.contains("phone") || lowerKey.contains("mobile") || lowerKey.contains("手机")) {
                mobileValue = incoming.get(key);
                break;
            }
        }
            
        // 如果没有姓名或手机号，不检查
        if (StrUtil.isBlank(nameValue) && StrUtil.isBlank(mobileValue)) {
            return;
        }
    
        // 查询同一活动的所有住宿申请记录
        List<FormSubmissionDO> existingSubmissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .eq(FormSubmissionDO::getBizType, reqVO.getBizType())
                        .eq(FormSubmissionDO::getBizId, reqVO.getBizId())
        );
            
        if (CollUtil.isEmpty(existingSubmissions)) {
            return;
        }
    
        Set<Long> submissionIds = CollectionUtils.convertSet(existingSubmissions, FormSubmissionDO::getId);
            
        // 检查姓名是否重复
        boolean nameDuplicate = false;
        if (StrUtil.isNotBlank(nameValue)) {
            List<FormSubmissionValueDO> nameMatches = valueMapper.selectList(
                    Wrappers.<FormSubmissionValueDO>lambdaQuery()
                            .in(FormSubmissionValueDO::getSubmissionId, new ArrayList<>(submissionIds))
                            .eq(FormSubmissionValueDO::getFieldCode, "zhusuname")
                            .eq(FormSubmissionValueDO::getValueString, nameValue)
            );
            nameDuplicate = CollUtil.isNotEmpty(nameMatches);
        }
        
        // 检查手机号是否重复
        boolean mobileDuplicate = false;
        if (StrUtil.isNotBlank(mobileValue)) {
            // 查找所有手机号字段
            List<FormSubmissionValueDO> mobileFieldMatches = valueMapper.selectList(
                    Wrappers.<FormSubmissionValueDO>lambdaQuery()
                            .in(FormSubmissionValueDO::getSubmissionId, new ArrayList<>(submissionIds))
                            .eq(FormSubmissionValueDO::getValueString, mobileValue)
            );
            
            // 过滤出手机号字段
            mobileDuplicate = mobileFieldMatches.stream().anyMatch(v -> {
                String fieldCode = v.getFieldCode().toLowerCase();
                return fieldCode.contains("phone") || fieldCode.contains("mobile") || fieldCode.contains("手机");
            });
        }
    
        // 姓名或手机号任一匹配即判定为重复
        if (nameDuplicate || mobileDuplicate) {
            String displayName = StrUtil.isNotBlank(nameValue) ? nameValue : "您";
            log.info("检测到重复住宿申请: bizType={}, bizId={}, name={}, mobile={}, nameDuplicate={}, mobileDuplicate={}", 
                    reqVO.getBizType(), reqVO.getBizId(), nameValue, mobileValue, nameDuplicate, mobileDuplicate);
            ServiceException exception = (ServiceException) exception(FORM_SUBMISSION_DUPLICATE_NAME, displayName);
            exception.setErrorCode(FORM_SUBMISSION_DUPLICATE);
            throw exception;
        }
    }

    /**
     * 检查黑名单
     */
    private void checkBlacklist(Map<String, String> incoming, Long activityId, String bizType) {
        String name = null;
        String phone = null;
        
        // 查找姓名和手机号
        for (String code : Arrays.asList("name", "Name", "NAME", "xingming", "姓名")) {
            if (incoming.containsKey(code)) {
                name = incoming.get(code);
                break;
            }
        }
        
        for (String code : Arrays.asList("phone", "Phone", "PHONE", "shouji", "手机号", "mobile", "Mobile")) {
            if (incoming.containsKey(code)) {
                phone = incoming.get(code);
                break;
            }
        }
        
        // 如果姓名或手机号都不为空，才检查黑名单
        if (name == null && phone == null) {
            return;
        }
        
        com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO blacklist = 
                blacklistService.checkBlacklist(name, phone, activityId != null ? activityId.toString() : null, bizType);
        
        if (blacklist != null) {
            String bizLabel = "accommodation".equals(bizType) ? "住宿" : "活动";
            log.warn("检测到{}黑名单用户: name={}, phone={}, bizType={}, reason={}", 
                    bizLabel, name, phone, blacklist.getBlacklistType(), blacklist.getReason());
            ServiceException exception = (ServiceException) exception(FORM_SUBMISSION_IN_BLACKLIST, 
                    name != null ? name : phone, blacklist.getReason());
            exception.setErrorCode(FORM_SUBMISSION_BLACKLIST);
            throw exception;
        }
    }

    /**
     * 检查活动人数限制
     */
    private void checkActivityParticipantLimit(FormSubmissionSubmitReqVO reqVO) {
        // 只在活动或学修班报名时检查
        if (StrUtil.isBlank(reqVO.getBizType()) || reqVO.getBizId() == null) {
            return;
        }

        // 检查活动人数限制
        if ("activity".equals(reqVO.getBizType())) {
            com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO activity = activityMapper.selectById(reqVO.getBizId());
            if (activity == null) {
                return;
            }

            // 如果participantCount为0或null，表示无限制
            if (activity.getParticipantCount() == null || activity.getParticipantCount() == 0) {
                return;
            }

            // 查询当前活动的报名人数（排除已拒绝的状态）
            Long currentCount = submissionMapper.selectCount(
                    Wrappers.<FormSubmissionDO>lambdaQuery()
                            .eq(FormSubmissionDO::getBizType, reqVO.getBizType())
                            .eq(FormSubmissionDO::getBizId, reqVO.getBizId())
                            .ne(FormSubmissionDO::getStatus, SubmissionStatusEnum.REJECTED) // 排除已拒绝
            );

            // 检查是否超过人数限制
            if (currentCount != null && currentCount >= activity.getParticipantCount()) {
                log.info("活动人数已满: activityId={}, limit={}, current={}", 
                        reqVO.getBizId(), activity.getParticipantCount(), currentCount);
                throw exception(FORM_SUBMISSION_ACTIVITY_FULL);
            }
        }

        // 检查学修班人数限制
        if ("training".equals(reqVO.getBizType())) {
            com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO training = trainingMapper.selectById(reqVO.getBizId());
            if (training == null) {
                return;
            }

            // 如果maxParticipants为null或0，表示无限制
            if (training.getMaxParticipants() == null || training.getMaxParticipants() == 0) {
                return;
            }

            // 查询当前学修班的报名人数（排除已拒绝的状态）
            Long currentCount = submissionMapper.selectCount(
                    Wrappers.<FormSubmissionDO>lambdaQuery()
                            .eq(FormSubmissionDO::getBizType, reqVO.getBizType())
                            .eq(FormSubmissionDO::getBizId, reqVO.getBizId())
                            .ne(FormSubmissionDO::getStatus, SubmissionStatusEnum.REJECTED) // 排除已拒绝
            );

            // 检查是否超过人数限制
            if (currentCount != null && currentCount >= training.getMaxParticipants()) {
                log.info("学修班人数已满: trainingId={}, limit={}, current={}", 
                        reqVO.getBizId(), training.getMaxParticipants(), currentCount);
                throw exception(FORM_SUBMISSION_TRAINING_FULL);
            }
        }
    }

    /**
     * 检查活动是否过期（超过结束时间不允许报名）
     */
    private void checkActivityExpired(FormSubmissionSubmitReqVO reqVO) {
        // 只在活动报名时检查
        if (StrUtil.isBlank(reqVO.getBizType()) || reqVO.getBizId() == null) {
            return;
        }

        if ("activity".equals(reqVO.getBizType())) {
            com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO activity = activityMapper.selectById(reqVO.getBizId());
            if (activity == null) {
                return;
            }

            // 检查是否有结束时间
            if (activity.getEndTime() == null) {
                return;
            }

            // 检查当前时间是否超过结束时间
            LocalDateTime now = LocalDateTime.now();
            if (now.isAfter(activity.getEndTime())) {
                log.info("活动已过期，不允许报名: activityId={}, endTime={}, now={}",
                        reqVO.getBizId(), activity.getEndTime(), now);
                throw exception(FORM_SUBMISSION_ACTIVITY_EXPIRED);
            }
        }
    }

    @Override
    public boolean checkDuplicateName(Long formId, String bizType, Long bizId, String name) {
        // 检查登录状态
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            throw new RuntimeException("请先登录后再检查");
        }
        
        if (StrUtil.isBlank(bizType) || bizId == null || StrUtil.isBlank(name)) {
            return false;
        }

        // 查询同一活动、同一表单的所有报名记录
        List<FormSubmissionDO> existingSubmissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .eq(FormSubmissionDO::getFormId, formId)
                        .eq(FormSubmissionDO::getBizType, bizType)
                        .eq(FormSubmissionDO::getBizId, bizId)
        );

        if (CollUtil.isEmpty(existingSubmissions)) {
            return false;
        }

        // 尝试常见的姓名字段code
        for (String nameFieldCode : Arrays.asList("name", "Name", "NAME", "xingming", "姓名")) {
            Set<Long> submissionIds = CollectionUtils.convertSet(existingSubmissions, FormSubmissionDO::getId);
            List<FormSubmissionValueDO> existingValues = valueMapper.selectList(
                    Wrappers.<FormSubmissionValueDO>lambdaQuery()
                            .in(FormSubmissionValueDO::getSubmissionId, new ArrayList<>(submissionIds))
                            .eq(FormSubmissionValueDO::getFieldCode, nameFieldCode)
                            .eq(FormSubmissionValueDO::getValueString, name)
            );

            if (CollUtil.isNotEmpty(existingValues)) {
                log.info("检测到重复姓名: formId={}, bizType={}, bizId={}, name={}, fieldCode={}",
                        formId, bizType, bizId, name, nameFieldCode);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean checkSubmitted(Long formId, String bizType, Long bizId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return false;
        }
        Long count = submissionMapper.selectCount(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .eq(FormSubmissionDO::getFormId, formId)
                        .eq(FormSubmissionDO::getBizType, bizType)
                        .eq(FormSubmissionDO::getBizId, bizId)
                        .eq(FormSubmissionDO::getSubmitterUserId, userId)
        );
        return count != null && count > 0;
    }

    @Override
    public void updateSubmissionStatus(Long id, Integer status) {
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw exception(FORM_SUBMISSION_NOT_EXISTS);
        }
        
        submission.setStatus(status);
        submissionMapper.updateById(submission);
        
        log.info("更新报名状态: id={}, status={}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubmissionStatus(Long id, Integer status, String reason, Boolean addToBlacklist, Long activityId) {
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw exception(FORM_SUBMISSION_NOT_EXISTS);
        }
        
        submission.setStatus(status);
        submission.setRemark(reason);
        submissionMapper.updateById(submission);
        
        log.info("更新报名状态: id={}, status={}, reason={}", id, status, reason);
        
        // 如果拒绝且需要加入黑名单
        if (SubmissionStatusEnum.REJECTED.equals(status) && Boolean.TRUE.equals(addToBlacklist)) {
            // 获取姓名和手机号
            String name = null;
            String phone = null;
            
            List<FormSubmissionValueDO> values = valueMapper.selectList(
                    Wrappers.<FormSubmissionValueDO>lambdaQuery()
                            .eq(FormSubmissionValueDO::getSubmissionId, id)
            );
            
            for (FormSubmissionValueDO value : values) {
                String fieldCode = value.getFieldCode();
                // 尝试常见的姓名和手机号字段code
                if (Arrays.asList("name", "Name", "NAME", "xingming", "姓名").contains(fieldCode)) {
                    name = value.getValueString();
                } else if (Arrays.asList("phone", "Phone", "PHONE", "shouji", "手机号", "mobile", "Mobile").contains(fieldCode)) {
                    phone = value.getValueString();
                }
            }
            
            // 如果姓名或手机号不为空，则加入黑名单
            if (name != null || phone != null) {
                // 根据activityId决定黑名单类型
                String blacklistActivityId;
                String blacklistType;
                
                if (activityId == null) {
                    // 全局黑名单
                    blacklistActivityId = com.qinlan.module.fabaosi.service.blacklist.BlacklistService.GLOBAL_BLACKLIST_ACTIVITY_ID;
                    blacklistType = com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_ALL_ACTIVITY;
                } else {
                    // 当前活动黑名单
                    blacklistActivityId = activityId.toString();
                    blacklistType = com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_THIS_ACTIVITY;
                }
                
                com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO blacklist = 
                        com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO.builder()
                                .name(name)
                                .phone(phone)
                                .reason(reason)
                                .submissionId(id)
                                .activityId(blacklistActivityId)
                                .blacklistType(blacklistType)
                                .bizType(submission.getBizType())
                                .build();
                
                // 添加到黑名单
                blacklistService.batchAddBlacklist(java.util.Collections.singletonList(blacklist));
                String typeDesc = activityId == null ? "所有活动" : "当前活动";
                log.info("加入黑名单: name={}, phone={}, type={}, bizType={}, reason={}", name, phone, typeDesc, submission.getBizType(), reason);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateSubmissionStatus(List<Long> ids, Integer status, String reason, 
                                            Boolean addToBlacklist, Long activityId) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }

        // 批量更新状态
        for (Long id : ids) {
            FormSubmissionDO submission = submissionMapper.selectById(id);
            if (submission != null) {
                submission.setStatus(status);
                submission.setRemark(reason);
                submissionMapper.updateById(submission);
            }
        }
        log.info("批量更新报名状态: count={}, status={}, reason={}", ids.size(), status, reason);

        // 如果拒绝且需要加入黑名单
        if (SubmissionStatusEnum.REJECTED.equals(status) && Boolean.TRUE.equals(addToBlacklist)) {
            List<com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO> blacklistList = new ArrayList<>();
            
            for (Long id : ids) {
                // 获取报名信息
                FormSubmissionDO submission = submissionMapper.selectById(id);
                if (submission == null) {
                    continue;
                }

                // 获取姓名和手机号
                String name = null;
                String phone = null;
                
                List<FormSubmissionValueDO> values = valueMapper.selectList(
                        Wrappers.<FormSubmissionValueDO>lambdaQuery()
                                .eq(FormSubmissionValueDO::getSubmissionId, id)
                );
                
                for (FormSubmissionValueDO value : values) {
                    String fieldCode = value.getFieldCode();
                    // 尝试常见的姓名和手机号字段code
                    if (Arrays.asList("name", "Name", "NAME", "xingming", "姓名").contains(fieldCode)) {
                        name = value.getValueString();
                    } else if (Arrays.asList("phone", "Phone", "PHONE", "shouji", "手机号", "mobile", "Mobile").contains(fieldCode)) {
                        phone = value.getValueString();
                    }
                }
                
                // 如果姓名或手机号不为空，则加入黑名单
                if (name != null || phone != null) {
                    // 根据activityId决定黑名单类型
                    String blacklistActivityId;
                    String blacklistType;
                    
                    if (activityId == null) {
                        // 全局黑名单
                        blacklistActivityId = com.qinlan.module.fabaosi.service.blacklist.BlacklistService.GLOBAL_BLACKLIST_ACTIVITY_ID;
                        blacklistType = com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_ALL_ACTIVITY;
                    } else {
                        // 当前活动黑名单
                        blacklistActivityId = activityId.toString();
                        blacklistType = com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_THIS_ACTIVITY;
                    }
                    
                    com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO blacklist = 
                            com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO.builder()
                                    .name(name)
                                    .phone(phone)
                                    .reason(reason)
                                    .submissionId(id)
                                    .activityId(blacklistActivityId)
                                    .blacklistType(blacklistType)
                                    .bizType(submission.getBizType())
                                    .build();
                    blacklistList.add(blacklist);
                }
            }
            
            // 批量添加到黑名单
            if (CollUtil.isNotEmpty(blacklistList)) {
                blacklistService.batchAddBlacklist(blacklistList);
                String typeDesc = activityId == null ? "所有活动" : "当前活动";
                log.info("批量加入黑名单: count={}, type={}", blacklistList.size(), typeDesc);
            }
        }
    }

    private FormSubmissionValueDO buildValueRow(Long submissionId, Long formId,
                                                FormFieldDefDO def, String label, String raw) {
        String dataType = def.getDataType() == null
                ? FormFieldEnums.defaultDataType(def.getWidgetType())
                : def.getDataType();
        FormSubmissionValueDO row = FormSubmissionValueDO.builder()
                .submissionId(submissionId)
                .formId(formId)
                .fieldDefId(def.getId())
                .fieldCode(def.getFieldCode())
                .dataType(dataType)
                .build();
        try {
            if (FormFieldEnums.DATA_NUMBER.equals(dataType)) {
                BigDecimal num = new BigDecimal(raw);
                if (def.getMinValue() != null && num.compareTo(def.getMinValue()) < 0) {
                    throw exception(FORM_SUBMISSION_FIELD_INVALID, label, "小于最小值");
                }
                if (def.getMaxValue() != null && num.compareTo(def.getMaxValue()) > 0) {
                    throw exception(FORM_SUBMISSION_FIELD_INVALID, label, "大于最大值");
                }
                row.setValueNumber(num);
            } else if (FormFieldEnums.DATA_DATE.equals(dataType)) {
                row.setValueDate(parseDateTime(raw));
            } else if (FormFieldEnums.DATA_TEXT.equals(dataType)) {
                row.setValueText(raw);
            } else {
                if (def.getMaxLength() != null && raw.length() > def.getMaxLength()) {
                    throw exception(FORM_SUBMISSION_FIELD_INVALID, label, "超过最大长度");
                }
                row.setValueString(raw);
            }
        } catch (NumberFormatException ex) {
            throw exception(FORM_SUBMISSION_FIELD_INVALID, label, "数值格式错误");
        } catch (java.time.format.DateTimeParseException ex) {
            throw exception(FORM_SUBMISSION_FIELD_INVALID, label, "日期格式错误");
        }
        return row;
    }

    private static LocalDateTime parseDateTime(String s) {
        // 支持 "yyyy-MM-dd"、"yyyy-MM-dd HH:mm:ss"、ISO
        s = s.trim();
        if (s.length() <= 10) {
            return LocalDate.parse(s).atTime(LocalTime.MIN);
        }
        s = s.replace('T', ' ');
        return LocalDateTime.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public FormSubmissionRespVO getSubmissionDetail(Long id) {
        FormSubmissionDO sub = submissionMapper.selectById(id);
        if (sub == null) {
            throw exception(FORM_SUBMISSION_NOT_EXISTS);
        }
        FormSubmissionRespVO resp = toResp(sub, valueMapper.selectListBySubmissionIds(Collections.singletonList(id)), sub.getBizId());
        return resp;
    }

    private FormSubmissionRespVO toResp(FormSubmissionDO sub, List<FormSubmissionValueDO> values, Long activityId) {
        FormSubmissionRespVO r = new FormSubmissionRespVO();
        r.setId(sub.getId());
        r.setFormId(sub.getFormId());
        r.setBizType(sub.getBizType());
        r.setBizId(sub.getBizId());
        r.setSubmitterUserId(sub.getSubmitterUserId());
        r.setSubmitTime(sub.getSubmitTime());
        r.setStatus(sub.getStatus());
        r.setStatusText(SubmissionStatusEnum.getStatusName(sub.getStatus()));
        r.setRemark(sub.getRemark());
        
        // 查询提交人信息（姓名、手机号）
        if (sub.getSubmitterUserId() != null) {
            com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO submitter = appUserMapper.selectById(sub.getSubmitterUserId());
            if (submitter != null) {
                r.setSubmitterName(submitter.getName());
                r.setSubmitterMobile(submitter.getMobile());
            }
        }
        
        // 检查是否在黑名单中
        String name = null;
        String phone = null;
        if (values != null) {
            for (FormSubmissionValueDO v : values) {
                String fieldCode = v.getFieldCode();
                if (Arrays.asList("name", "Name", "NAME", "xingming", "姓名").contains(fieldCode)) {
                    name = v.getValueString();
                } else if (Arrays.asList("phone", "Phone", "PHONE", "shouji", "手机号", "mobile", "Mobile").contains(fieldCode)) {
                    phone = v.getValueString();
                }
            }
        }
        
        // 优先从 remark 字段获取拒绝原因（管理员拒绝时填写的原因）
        if (SubmissionStatusEnum.isRejected(sub.getStatus()) && StrUtil.isNotBlank(sub.getRemark())) {
            r.setRejectReason(sub.getRemark());
        }
        
        // 如果没有remark，再检查是否在黑名单中
        if (name != null || phone != null) {
            com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO blacklist = 
                    blacklistService.checkBlacklist(name, phone, activityId != null ? activityId.toString() : null, sub.getBizType());
            r.setIsBlacklisted(blacklist != null);
            if (blacklist != null && r.getRejectReason() == null) {
                // 只有当没有remark时，才使用黑名单的原因
                r.setRejectReason(blacklist.getReason());
            }
        } else {
            r.setIsBlacklisted(false);
        }
        
        List<FormSubmissionRespVO.ValueVO> vs = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        
        // 批量查询字段定义，获取选项配置（用于MANUAL字段的label转换）
        Map<String, FormFieldDefDO> fieldDefMap = new HashMap<>();
        if (values != null && !values.isEmpty()) {
            Set<String> fieldCodes = values.stream()
                    .filter(v -> Objects.equals(v.getSubmissionId(), sub.getId()))
                    .map(FormSubmissionValueDO::getFieldCode)
                    .collect(Collectors.toSet());
            if (!fieldCodes.isEmpty()) {
                List<FormFieldDefDO> fieldDefs = fieldDefMapper.selectList(
                        Wrappers.<FormFieldDefDO>lambdaQuery()
                                .in(FormFieldDefDO::getFieldCode, fieldCodes)
                );
                for (FormFieldDefDO def : fieldDefs) {
                    fieldDefMap.put(def.getFieldCode(), def);
                }
            }
        }
        
        if (values != null) {
            for (FormSubmissionValueDO v : values) {
                if (!Objects.equals(v.getSubmissionId(), sub.getId())) {
                    continue;
                }
                FormSubmissionRespVO.ValueVO vv = new FormSubmissionRespVO.ValueVO();
                vv.setFieldDefId(v.getFieldDefId());
                vv.setFieldCode(v.getFieldCode());
                vv.setDataType(v.getDataType());
                vv.setValueString(v.getValueString());
                vv.setValueNumber(v.getValueNumber());
                vv.setValueDate(v.getValueDate());
                vv.setValueText(v.getValueText());
                vs.add(vv);
                
                Object displayValue = pickDisplayValue(v);
                // 对MANUAL选项字段，将value转换为label显示
                if (displayValue != null) {
                    FormFieldDefDO fieldDef = fieldDefMap.get(v.getFieldCode());
                    if (fieldDef != null && "MANUAL".equals(fieldDef.getOptionSource())
                            && fieldDef.getOptionItems() != null) {
                        String label = resolveManualOptionLabel(fieldDef.getOptionItems(), String.valueOf(displayValue));
                        if (label != null) {
                            displayValue = label;
                        }
                    }
                }
                map.put(v.getFieldCode(), displayValue);
            }
        }
        r.setValues(vs);
        r.setValueMap(map);
        return r;
    }

    /**
     * 从MANUAL选项JSON中解析value对应的label
     */
    private String resolveManualOptionLabel(String optionItemsJson, String value) {
        try {
            com.fasterxml.jackson.databind.JsonNode arr =
                    cn.iocoder.yudao.framework.common.util.json.JsonUtils.parseTree(optionItemsJson);
            if (arr != null && arr.isArray()) {
                for (int i = 0; i < arr.size(); i++) {
                    com.fasterxml.jackson.databind.JsonNode item = arr.get(i);
                    if (value != null && value.equals(item.path("value").asText())) {
                        String label = item.path("label").asText(null);
                        if (label != null) {
                            return label;
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析MANUAL选项JSON失败: {}", optionItemsJson, e);
        }
        return null;
    }

    private static Object pickDisplayValue(FormSubmissionValueDO v) {
        if (v.getValueString() != null) return v.getValueString();
        if (v.getValueNumber() != null) return v.getValueNumber();
        if (v.getValueDate() != null) {
            // 日期字段格式化为 yyyy-MM-dd 字符串，避免 Jackson 序列化为时间戳
            return v.getValueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return v.getValueText();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSubmission(Long id) {
        if (submissionMapper.selectById(id) == null) {
            throw exception(FORM_SUBMISSION_NOT_EXISTS);
        }
        submissionMapper.deleteById(id);
        valueMapper.deleteBySubmissionId(id);
    }

    @Override
    public PageResult<FormSubmissionRespVO> getSubmissionPage(FormSubmissionPageReqVO reqVO) {
        // 当 formId 和 bizType 都为空时返回空结果
        if (reqVO.getFormId() == null && reqVO.getBizType() == null) {
            PageResult<FormSubmissionRespVO> empty = new PageResult<>();
            empty.setList(Collections.emptyList());
            empty.setTotal(0L);
            return empty;
        }
        // 字段过滤：先求出满足所有过滤项的 submission_id 集合
        Set<Long> filteredIds = resolveFilteredSubmissionIds(reqVO);
        PageResult<FormSubmissionDO> page = submissionMapper.selectPage(reqVO, filteredIds);
        if (CollUtil.isEmpty(page.getList())) {
            PageResult<FormSubmissionRespVO> empty = new PageResult<>();
            empty.setList(Collections.emptyList());
            empty.setTotal(page.getTotal());
            return empty;
        }
        List<Long> ids = CollectionUtils.convertList(page.getList(), FormSubmissionDO::getId);
        List<FormSubmissionValueDO> values = valueMapper.selectListBySubmissionIds(ids);
        Map<Long, List<FormSubmissionValueDO>> valuesBySubId = values.stream()
                .collect(Collectors.groupingBy(FormSubmissionValueDO::getSubmissionId));
        
        // 获取活动ID用于黑名单检查
        final Long activityId = CollUtil.isNotEmpty(page.getList()) ? page.getList().get(0).getBizId() : null;
        
        List<FormSubmissionRespVO> list = page.getList().stream()
                .map(sub -> toResp(sub, valuesBySubId.getOrDefault(sub.getId(), Collections.emptyList()), activityId))
                .collect(Collectors.toList());
        PageResult<FormSubmissionRespVO> result = new PageResult<>();
        result.setList(list);
        result.setTotal(page.getTotal());
        return result;
    }

    /** 返回 null 表示无过滤，全集；返回空集表示无匹配；非空集合表示候选 id 集合. */
    private Set<Long> resolveFilteredSubmissionIds(FormSubmissionPageReqVO reqVO) {
        if (CollUtil.isEmpty(reqVO.getFieldFilters())) {
            return null;
        }
        Set<Long> intersect = null;
        for (FormSubmissionPageReqVO.FieldFilterVO f : reqVO.getFieldFilters()) {
            if (StrUtil.isBlank(f.getFieldCode()) || StrUtil.isBlank(f.getValue())) {
                continue;
            }
            LambdaQueryWrapperX<FormSubmissionValueDO> w = new LambdaQueryWrapperX<FormSubmissionValueDO>()
                    .eq(FormSubmissionValueDO::getFormId, reqVO.getFormId())
                    .eq(FormSubmissionValueDO::getFieldCode, f.getFieldCode());
            applyFilter(w, f);
            List<FormSubmissionValueDO> hits = valueMapper.selectList(w.select(FormSubmissionValueDO::getSubmissionId));
            Set<Long> ids = hits.stream().map(FormSubmissionValueDO::getSubmissionId).collect(Collectors.toSet());
            if (intersect == null) {
                intersect = ids;
            } else {
                intersect.retainAll(ids);
            }
            if (intersect.isEmpty()) {
                return intersect;
            }
        }
        return intersect;
    }

    private void applyFilter(LambdaQueryWrapperX<FormSubmissionValueDO> w,
                             FormSubmissionPageReqVO.FieldFilterVO f) {
        String op = StrUtil.blankToDefault(f.getOp(), "EQ").toUpperCase();
        String v = f.getValue();
        // 尝试数值/日期解析；解析成功则按 value_number/value_date 过滤；否则 value_string LIKE
        BigDecimal num = tryNumber(v);
        LocalDateTime date = tryDate(v);
        if (num != null) {
            switch (op) {
                case "GE": w.ge(FormSubmissionValueDO::getValueNumber, num); return;
                case "LE": w.le(FormSubmissionValueDO::getValueNumber, num); return;
                case "BETWEEN":
                    BigDecimal num2 = tryNumber(f.getValue2());
                    if (num2 != null) {
                        w.between(FormSubmissionValueDO::getValueNumber, num, num2);
                    } else {
                        w.ge(FormSubmissionValueDO::getValueNumber, num);
                    }
                    return;
                default: w.eq(FormSubmissionValueDO::getValueNumber, num); return;
            }
        }
        if (date != null) {
            switch (op) {
                case "GE": w.ge(FormSubmissionValueDO::getValueDate, date); return;
                case "LE": w.le(FormSubmissionValueDO::getValueDate, date); return;
                case "BETWEEN":
                    LocalDateTime date2 = tryDate(f.getValue2());
                    if (date2 != null) {
                        w.between(FormSubmissionValueDO::getValueDate, date, date2);
                    } else {
                        w.ge(FormSubmissionValueDO::getValueDate, date);
                    }
                    return;
                default: w.eq(FormSubmissionValueDO::getValueDate, date); return;
            }
        }
        // 字符串
        switch (op) {
            case "LIKE": w.like(FormSubmissionValueDO::getValueString, v); return;
            default: w.eq(FormSubmissionValueDO::getValueString, v);
        }
    }

    private static BigDecimal tryNumber(String s) {
        if (StrUtil.isBlank(s)) return null;
        try { return new BigDecimal(s); } catch (Exception e) { return null; }
    }

    private static LocalDateTime tryDate(String s) {
        if (StrUtil.isBlank(s)) return null;
        try { return parseDateTime(s); } catch (Exception e) { return null; }
    }

    @Override
    public void exportSubmissionExcel(FormSubmissionPageReqVO reqVO, HttpServletResponse response) throws IOException {
        if (reqVO.getFormId() == null) {
            return;
        }
        // 全量
        reqVO.setPageNo(1);
        reqVO.setPageSize(Integer.MAX_VALUE);
        // 列头：来自表单字段定义
        com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO detail =
                formService.getFormDetail(reqVO.getFormId());
        List<com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO.FieldDetailVO> fields =
                detail.getFields();
        
        // 构建列头和字段编码列表
        List<String> labels = new ArrayList<>();
        List<String> codes = new ArrayList<>();
        for (com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO.FieldDetailVO f : fields) {
            labels.add(f.getLabel());
            codes.add(f.getFieldCode());
        }
        // 最后添加报名时间
        labels.add("报名时间");
        
        // 数据
        PageResult<FormSubmissionRespVO> page = getSubmissionPage(reqVO);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        // 使用 Apache POI 创建 Excel（与导入模板样式一致）
        org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("数据");
        
        // 表头样式：仅加粗，无背景色
        org.apache.poi.xssf.usermodel.XSSFCellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.xssf.usermodel.XSSFFont headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        
        // 数据样式
        org.apache.poi.xssf.usermodel.XSSFCellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
        dataStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
        
        // 写入表头
        org.apache.poi.xssf.usermodel.XSSFRow headerRow = sheet.createRow(0);
        for (int i = 0; i < labels.size(); i++) {
            org.apache.poi.xssf.usermodel.XSSFCell cell = headerRow.createCell(i);
            cell.setCellValue(labels.get(i));
            cell.setCellStyle(headerStyle);
            // 设置列宽
            sheet.setColumnWidth(i, 18 * 256);
        }
        
        // 写入数据
        int rowNum = 1;
        for (FormSubmissionRespVO r : page.getList()) {
            // 过滤黑名单：检查是否在黑名单中
            if (r.getIsBlacklisted() != null && r.getIsBlacklisted()) {
                log.info("导出时跳过黑名单用户: submissionId={}, name={}", r.getId(), 
                        r.getValueMap() != null ? r.getValueMap().get("name") : null);
                continue;
            }
            
            org.apache.poi.xssf.usermodel.XSSFRow row = sheet.createRow(rowNum++);
            int colNum = 0;
            
            // 先添加表单字段值
            for (String code : codes) {
                Object v = r.getValueMap() == null ? null : r.getValueMap().get(code);
                // 对于字典类型的字段，将value转换为label
                com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO.FieldDetailVO field = 
                        fields.stream().filter(f -> f.getFieldCode().equals(code)).findFirst().orElse(null);
                if (field != null && "DICT".equals(field.getOptionSource()) && field.getOptionDictType() != null && v != null) {
                    v = convertDictValueToLabel(field.getOptionDictType(), v);
                }
                
                // 格式化数字：手机号、年龄等不要小数点
                if (v != null) {
                    String lowerCode = code.toLowerCase();
                    // 判断是否为手机号或年龄字段
                    boolean isPhoneField = lowerCode.contains("phone") || lowerCode.contains("mobile") || 
                                          lowerCode.contains("手机") || lowerCode.contains("shouji");
                    boolean isAgeField = lowerCode.contains("age") || lowerCode.contains("年龄") || 
                                        lowerCode.contains("nianling");
                    
                    if ((isPhoneField || isAgeField) && v instanceof Number) {
                        // 转换为Long，去掉小数点
                        v = ((Number) v).longValue();
                    }
                }
                
                org.apache.poi.xssf.usermodel.XSSFCell cell = row.createCell(colNum++);
                String cellValue = v == null ? "" : (v instanceof LocalDateTime ? ((LocalDateTime) v).format(fmt) : v.toString());
                cell.setCellValue(cellValue);
                cell.setCellStyle(dataStyle);
            }
            // 最后添加报名时间
            org.apache.poi.xssf.usermodel.XSSFCell timeCell = row.createCell(colNum);
            timeCell.setCellValue(r.getSubmitTime() == null ? "" : r.getSubmitTime().format(fmt));
            timeCell.setCellStyle(dataStyle);
        }
        
        // 输出
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String fileName = URLEncoder.encode((detail.getName() == null ? "提交记录" : detail.getName()) + ".xlsx",
                StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        try (OutputStream os = response.getOutputStream()) {
            workbook.write(os);
        } finally {
            workbook.close();
        }
    }

    @Override
    public FormSubmissionDO getSubmission(Long id) {
        return submissionMapper.selectById(id);
    }

    @Override
    public List<AppMySubmissionRespVO> getMySubmissions(Long userId, Integer pageSize) {
        if (userId == null) {
            return Collections.emptyList();
        }
        
        // 1. 获取当前用户的手机号
        com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            log.warn("用户不存在或手机号为空, userId={}", userId);
            return Collections.emptyList();
        }
        String mobile = user.getMobile();
        log.info("查询用户报名信息, userId={}, mobile={}", userId, mobile);
        
        int limit = pageSize != null && pageSize > 0 ? pageSize : 20;
        
        // 2. 通过手机号在 form_submission_value 表中查找所有匹配的 submission_id
        // 手机号字段可能是 'mobile' 字段
        List<FormSubmissionValueDO> mobileValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueNumber, new BigDecimal(mobile))
        );
        
        // 同时也尝试字符串匹配（有些表单可能存为string）
        List<FormSubmissionValueDO> mobileStringValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueString, mobile)
        );
        
        // 合并去重
        Set<Long> submissionIdsByMobile = new HashSet<>();
        mobileValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        mobileStringValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        
        // 3. 同时也查询 submitter_user_id 匹配的记录（兼容已登录用户提交的记录）
        // 注意：只查询 biz_type='activity' 的活动报名，排除 biz_type='accommodation' 的住宿申请
        List<FormSubmissionDO> submissionsByUserId = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .eq(FormSubmissionDO::getSubmitterUserId, userId)
                        .eq(FormSubmissionDO::getBizType, "activity")
        );
        Set<Long> submissionIdsByUserId = submissionsByUserId.stream()
                .map(FormSubmissionDO::getId)
                .collect(Collectors.toSet());
        
        // 4. 合并所有 submission_id
        Set<Long> allSubmissionIds = new HashSet<>();
        allSubmissionIds.addAll(submissionIdsByMobile);
        allSubmissionIds.addAll(submissionIdsByUserId);
        
        if (allSubmissionIds.isEmpty()) {
            log.info("未找到用户报名信息, userId={}, mobile={}", userId, mobile);
            return Collections.emptyList();
        }
        
        log.info("找到报名记录ID列表, userId={}, count={}, ids={}", userId, allSubmissionIds.size(), allSubmissionIds);
        
        // 5. 查询报名主表记录，按提交时间倒序
        // 注意：只查询 biz_type='activity' 的活动报名
        List<FormSubmissionDO> submissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .in(FormSubmissionDO::getId, allSubmissionIds)
                        .eq(FormSubmissionDO::getBizType, "activity")
                        .orderByDesc(FormSubmissionDO::getSubmitTime)
                        .last("LIMIT " + limit)
        );
        
        if (CollUtil.isEmpty(submissions)) {
            return Collections.emptyList();
        }
        
        // 6. 批量查询活动信息
        Set<Long> activityIds = submissions.stream()
                .map(FormSubmissionDO::getBizId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, ActivityDO> activityMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(activityIds)) {
            List<ActivityDO> activities = activityMapper.selectBatchIds(activityIds);
            activityMap = activities.stream()
                    .collect(Collectors.toMap(ActivityDO::getId, a -> a, (a, b) -> a));
        }
        
        // 7. 组装VO（过滤掉已删除的活动）
        List<AppMySubmissionRespVO> result = new ArrayList<>();
        for (FormSubmissionDO sub : submissions) {
            // 如果活动已删除，则跳过该报名记录
            if (sub.getBizId() == null || !activityMap.containsKey(sub.getBizId())) {
                log.info("跳过已删除活动的报名记录, submissionId={}, activityId={}", sub.getId(), sub.getBizId());
                continue;
            }
            
            ActivityDO activity = activityMap.get(sub.getBizId());
            AppMySubmissionRespVO vo = new AppMySubmissionRespVO();
            vo.setId(sub.getId());
            vo.setActivityId(sub.getBizId());
            vo.setSubmitTime(sub.getSubmitTime());
            // 状态转为字符串
            String statusStr = mapStatusToString(sub.getStatus());
            vo.setStatus(statusStr);
            
            // 活动信息
            vo.setActivityTitle(activity.getTitle());
            vo.setStartTime(activity.getStartTime());
            vo.setEndTime(activity.getEndTime());
            
            result.add(vo);
        }
        
        log.info("返回用户报名列表, userId={}, count={}", userId, result.size());
        return result;
    }

    /**
     * 将字典value转换为label
     */
    private String convertDictValueToLabel(String dictType, Object value) {
        if (value == null) return "";
        String valueStr = value.toString();
        
        try {
            // 查询字典数据
            List<FabaosiDictDataDO> dictDataList = fabaosiDictDataMapper.selectListByDictType(dictType);
            for (FabaosiDictDataDO dictData : dictDataList) {
                if (dictData.getValue().equals(valueStr)) {
                    return dictData.getLabel();
                }
            }
        } catch (Exception e) {
            log.warn("转换字典值失败: dictType={}, value={}", dictType, valueStr);
        }
        
        return valueStr;
    }

    /**
     * 判断是否为性别字段（支持 gender / sex / xingbie / 性别 等多种编码）
     */
    private boolean isGenderField(String fieldCode) {
        if (fieldCode == null) return false;
        String lower = fieldCode.toLowerCase();
        return "gender".equals(lower) || "sex".equals(lower)
                || "xingbie".equals(lower) || "性别".equals(fieldCode);
    }

    /**
     * 将状态数字映射为字符串
     */
    private String mapStatusToString(Integer status) {
        if (status == null) {
            return "PENDING";
        }
        switch (status) {
            case 0: return "PENDING";
            case 1: return "APPROVED";
            case 2: return "REJECTED";
            default: return "PENDING";
        }
    }

    // 防止 Wrappers 未使用警告
    @SuppressWarnings("unused")
    private static void unused() {
        Wrappers.lambdaQuery();
    }

    @Override
    public AppMySubmissionDetailRespVO getMySubmissionDetail(Long submissionId, Long userId) {
        if (submissionId == null || userId == null) {
            return null;
        }

        // 1. 获取报名记录
        FormSubmissionDO submission = submissionMapper.selectById(submissionId);
        if (submission == null) {
            log.warn("报名记录不存在, submissionId={}", submissionId);
            return null;
        }

        // 2. 验证是否是当前用户的报名
        com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            log.warn("用户不存在或手机号为空, userId={}", userId);
            return null;
        }
        String mobile = user.getMobile();
        BigDecimal mobileDecimal = new BigDecimal(mobile);

        boolean isOwner = false;

        // 方式1：submitterUserId匹配
        if (submission.getSubmitterUserId() != null && submission.getSubmitterUserId().equals(userId)) {
            isOwner = true;
        }

        // 方式2：在该提交的所有字段值中查找手机号（不限定fieldCode）
        if (!isOwner) {
            List<FormSubmissionValueDO> allValues = valueMapper.selectList(
                    Wrappers.<FormSubmissionValueDO>lambdaQuery()
                            .eq(FormSubmissionValueDO::getSubmissionId, submissionId)
            );
            for (FormSubmissionValueDO value : allValues) {
                // 检查字符串值
                if (mobile.equals(value.getValueString())) {
                    isOwner = true;
                    break;
                }
                // 检查数字值（BigDecimal比较，不依赖toString）
                if (value.getValueNumber() != null && mobileDecimal.compareTo(value.getValueNumber()) == 0) {
                    isOwner = true;
                    break;
                }
            }
        }

        if (!isOwner) {
            log.warn("无权查看此报名记录, submissionId={}, userId={}, mobile={}", submissionId, userId, mobile);
            return null;
        }

        // 3. 构建详情VO
        AppMySubmissionDetailRespVO detailVO = new AppMySubmissionDetailRespVO();
        detailVO.setId(submission.getId());
        detailVO.setActivityId(submission.getBizId());
        detailVO.setSubmitTime(submission.getCreateTime());

        // 转换状态
        String status = mapStatusToString(submission.getStatus());
        detailVO.setStatus(status);
        // 设置拒绝原因（从 remark 字段获取）
        detailVO.setRejectReason(submission.getRemark());

        // 4. 获取活动信息
        ActivityDO activity = activityMapper.selectById(submission.getBizId());
        if (activity != null) {
            detailVO.setActivityTitle(activity.getTitle());
            detailVO.setStartTime(activity.getStartTime());
            detailVO.setEndTime(activity.getEndTime());
        }

        // 5. 获取表单字段值
        List<FormSubmissionValueDO> values = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, submissionId)
        );

        // 5.1 批量查询字段定义，构建 fieldCode -> label 的映射
        Set<String> fieldCodes = values.stream()
                .map(FormSubmissionValueDO::getFieldCode)
                .collect(Collectors.toSet());
        List<FormFieldDefDO> fieldDefs = CollUtil.isNotEmpty(fieldCodes)
                ? fieldDefMapper.selectList(
                        Wrappers.<FormFieldDefDO>lambdaQuery()
                                .in(FormFieldDefDO::getFieldCode, fieldCodes)
                )
                : Collections.emptyList();
        final Map<String, FormFieldDefDO> fieldDefMap = fieldDefs.stream()
                .collect(Collectors.toMap(FormFieldDefDO::getFieldCode, f -> f, (a, b) -> a));

        // 5.2 构建字段值VO列表
        List<AppMySubmissionDetailRespVO.FieldValueVO> fieldValues = values.stream()
                .map(value -> {
                    AppMySubmissionDetailRespVO.FieldValueVO fieldValueVO = new AppMySubmissionDetailRespVO.FieldValueVO();
                    fieldValueVO.setFieldCode(value.getFieldCode());

                    // 获取字段定义，优先使用label作为显示名称
                    FormFieldDefDO fieldDef = fieldDefMap.get(value.getFieldCode());
                    String fieldName = (fieldDef != null && fieldDef.getLabel() != null)
                            ? fieldDef.getLabel()
                            : value.getFieldCode();
                    fieldValueVO.setFieldName(fieldName);

                    // 获取字段值，按照dataType优先级取值
                    String fieldValue = null;
                    if (value.getValueString() != null) {
                        fieldValue = value.getValueString();
                    } else if (value.getValueNumber() != null) {
                        // 使用toPlainString避免科学计数法和多余小数位
                        fieldValue = value.getValueNumber().stripTrailingZeros().toPlainString();
                    } else if (value.getValueDate() != null) {
                        // 日期字段只保留 yyyy-MM-dd 格式，去掉时间部分
                        fieldValue = value.getValueDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    } else if (value.getValueText() != null) {
                        fieldValue = value.getValueText();
                    }

                    // 字典翻译：如果字段定义关联了字典类型，将值翻译为字典label
                    if (fieldDef != null && StrUtil.isNotBlank(fieldDef.getOptionDictType()) && fieldValue != null) {
                        fieldValue = convertDictValueToLabel(fieldDef.getOptionDictType(), fieldValue);
                    }

                    // 性别字段：将英文值转换为中文显示
                    if (fieldValue != null && isGenderField(value.getFieldCode())) {
                        fieldValue = com.qinlan.module.fabaosi.enums.GenderEnum.getGenderName(fieldValue);
                    }

                    fieldValueVO.setFieldValue(fieldValue);

                    return fieldValueVO;
                })
                .collect(Collectors.toList());

        detailVO.setFieldValues(fieldValues);

        return detailVO;
    }

    @Override
    public List<AppMyAccommodationRespVO> getMyAccommodations(Long userId, Integer pageSize) {
        if (userId == null) {
            return Collections.emptyList();
        }
        
        // 1. 获取当前用户的手机号
        com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            log.warn("用户不存在或手机号为空, userId={}", userId);
            return Collections.emptyList();
        }
        String mobile = user.getMobile();
        log.info("查询用户住宿申请记录, userId={}, mobile={}", userId, mobile);
        
        int limit = pageSize != null && pageSize > 0 ? pageSize : 20;
        
        // 2. 通过手机号在 form_submission_value 表中查找住宿申请的 submission_id
        List<FormSubmissionValueDO> mobileValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueString, mobile)
        );
        
        // 同时也尝试数字匹配
        List<FormSubmissionValueDO> mobileNumberValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueNumber, new BigDecimal(mobile))
        );
        
        // 合并去重
        Set<Long> submissionIdsByMobile = new HashSet<>();
        mobileValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        mobileNumberValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        
        if (submissionIdsByMobile.isEmpty()) {
            log.info("未找到用户住宿申请记录, userId={}, mobile={}", userId, mobile);
            return Collections.emptyList();
        }
        
        log.info("找到住宿申请记录ID列表, userId={}, count={}, ids={}", userId, submissionIdsByMobile.size(), submissionIdsByMobile);
        
        // 3. 查询住宿申请主表记录（biz_type='accommodation'），按提交时间倒序
        List<FormSubmissionDO> submissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .in(FormSubmissionDO::getId, submissionIdsByMobile)
                        .eq(FormSubmissionDO::getBizType, "accommodation")
                        .orderByDesc(FormSubmissionDO::getSubmitTime)
                        .last("LIMIT " + limit)
        );
        
        if (CollUtil.isEmpty(submissions)) {
            return Collections.emptyList();
        }
        
        // 4. 批量提取所有submission_id用于查询字段值
        List<Long> submissionIds = CollectionUtils.convertList(submissions, FormSubmissionDO::getId);
        
        // 5. 批量查询所有字段值
        List<FormSubmissionValueDO> allValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .in(FormSubmissionValueDO::getSubmissionId, submissionIds)
        );
        Map<Long, List<FormSubmissionValueDO>> valuesBySubId = allValues.stream()
                .collect(Collectors.groupingBy(FormSubmissionValueDO::getSubmissionId));
        
        // 6. 批量查询活动信息（如果有bizId）
        Set<Long> activityIds = submissions.stream()
                .map(FormSubmissionDO::getBizId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, ActivityDO> activityMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(activityIds)) {
            List<ActivityDO> activities = activityMapper.selectBatchIds(activityIds);
            activityMap = activities.stream()
                    .collect(Collectors.toMap(ActivityDO::getId, a -> a, (a, b) -> a));
        }
        
        // 7. 批量查询住宿人员信息（Resident）
        // 通过submissionId关联到Resident的sourceSubmissionId
        List<ResidentDO> residents = residentMapper.selectList(
                Wrappers.<ResidentDO>lambdaQuery()
                        .in(ResidentDO::getSourceSubmissionId, submissionIds)
        );
        Map<Long, ResidentDO> residentBySubmissionId = residents.stream()
                .collect(Collectors.toMap(ResidentDO::getSourceSubmissionId, r -> r, (a, b) -> a));
        
        // 8. 批量查询床位入住记录（BedOccupancy）
        Set<Long> residentIds = residents.stream()
                .map(ResidentDO::getId)
                .collect(Collectors.toSet());
        List<BedOccupancyDO> occupancies = Collections.emptyList();
        if (CollUtil.isNotEmpty(residentIds)) {
            occupancies = bedOccupancyMapper.selectList(
                    Wrappers.<BedOccupancyDO>lambdaQuery()
                            .in(BedOccupancyDO::getResidentId, residentIds)
                            .eq(BedOccupancyDO::getStatus, 0) // 0-在住
            );
        }
        Map<Long, BedOccupancyDO> occupancyByResidentId = occupancies.stream()
                .collect(Collectors.toMap(BedOccupancyDO::getResidentId, o -> o, (a, b) -> a));
        
        // 9. 批量查询床位信息
        Set<Long> bedIds = occupancies.stream()
                .map(BedOccupancyDO::getBedId)
                .collect(Collectors.toSet());
        Map<Long, BedDO> bedMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(bedIds)) {
            List<BedDO> beds = bedMapper.selectBatchIds(bedIds);
            bedMap = beds.stream()
                    .collect(Collectors.toMap(BedDO::getId, b -> b, (a, b) -> a));
        }
        
        // 10. 批量查询房间信息
        Set<Long> roomIds = bedMap.values().stream()
                .map(BedDO::getRoomId)
                .collect(Collectors.toSet());
        Map<Long, RoomDO> roomMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(roomIds)) {
            List<RoomDO> rooms = roomMapper.selectBatchIds(roomIds);
            roomMap = rooms.stream()
                    .collect(Collectors.toMap(RoomDO::getId, r -> r, (a, b) -> a));
        }
        
        // 11. 批量查询单元信息
        Set<Long> unitIds = roomMap.values().stream()
                .map(RoomDO::getUnitId)
                .filter(unitId -> unitId != null)
                .collect(Collectors.toSet());
        Map<Long, UnitDO> unitMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(unitIds)) {
            List<UnitDO> units = unitMapper.selectBatchIds(unitIds);
            unitMap = units.stream()
                    .collect(Collectors.toMap(UnitDO::getId, u -> u, (a, b) -> a));
        }
        
        // 12. 批量查询楼栋信息
        Set<Long> buildingIds = unitMap.values().stream()
                .map(UnitDO::getBuildingId)
                .filter(buildingId -> buildingId != null)
                .collect(Collectors.toSet());
        Map<Long, BuildingDO> buildingMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(buildingIds)) {
            List<BuildingDO> buildings = buildingMapper.selectBatchIds(buildingIds);
            buildingMap = buildings.stream()
                    .collect(Collectors.toMap(BuildingDO::getId, b -> b, (a, b) -> a));
        }
        
        // 13. 批量查询房型信息
        Set<Long> roomTypeIds = buildingMap.values().stream()
                .map(BuildingDO::getRoomTypeId)
                .filter(roomTypeId -> roomTypeId != null)
                .collect(Collectors.toSet());
        Map<Long, RoomTypeDO> roomTypeMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(roomTypeIds)) {
            List<RoomTypeDO> roomTypes = roomTypeMapper.selectBatchIds(roomTypeIds);
            roomTypeMap = roomTypes.stream()
                    .collect(Collectors.toMap(RoomTypeDO::getId, rt -> rt, (a, b) -> a));
        }
        
        // 14. 组装VO列表
        List<AppMyAccommodationRespVO> result = new ArrayList<>();
        for (FormSubmissionDO sub : submissions) {
            AppMyAccommodationRespVO vo = new AppMyAccommodationRespVO();
            vo.setId(sub.getId());
            vo.setActivityId(sub.getBizId());
            vo.setStatus(mapStatusToString(sub.getStatus()));
            
            // 获取字段值
            List<FormSubmissionValueDO> values = valuesBySubId.getOrDefault(sub.getId(), Collections.emptyList());
            
            // 提取姓名、性别、入住时间、离开时间
            String guestName = null;
            String gender = null;
            java.time.LocalDateTime checkInDate = null;
            java.time.LocalDateTime checkOutDate = null;
            
            for (FormSubmissionValueDO value : values) {
                String fieldCode = value.getFieldCode();
                if ("zhusuname".equals(fieldCode)) {
                    guestName = value.getValueString();
                } else if ("gender".equals(fieldCode) || "xingbie".equals(fieldCode)) {
                    gender = value.getValueString();
                } else if ("zhurtime".equals(fieldCode) || "checkInDate".equals(fieldCode)) {
                    if (value.getValueDate() != null) {
                        checkInDate = value.getValueDate();
                    }
                } else if ("churtime".equals(fieldCode) || "checkOutDate".equals(fieldCode)) {
                    if (value.getValueDate() != null) {
                        checkOutDate = value.getValueDate();
                    }
                }
            }
            
            vo.setGuestName(guestName);
            vo.setGender(gender);
            
            // 获取入住记录（用于获取审核后的时间和床位信息）
            ResidentDO resident = residentBySubmissionId.get(sub.getId());
            
            // 优先使用审核后的时间（Resident表中的liveBeginDate和liveEndDate）
            if (resident != null) {
                if (resident.getLiveBeginDate() != null) {
                    vo.setCheckInDate(resident.getLiveBeginDate().atStartOfDay());
                } else {
                    vo.setCheckInDate(checkInDate);
                }
                
                if (resident.getLiveEndDate() != null) {
                    vo.setCheckOutDate(resident.getLiveEndDate().atStartOfDay());
                } else {
                    vo.setCheckOutDate(checkOutDate);
                }
            } else {
                // 没有入住记录，使用申请表单中填写的时间
                vo.setCheckInDate(checkInDate);
                vo.setCheckOutDate(checkOutDate);
            }
            
            // 活动名称
            if (sub.getBizId() != null) {
                ActivityDO activity = activityMap.get(sub.getBizId());
                if (activity != null) {
                    vo.setActivityName(activity.getTitle());
                } else {
                    vo.setActivityName("自我申请");
                }
            } else {
                vo.setActivityName("自我申请");
            }
            
            // 如果有活动ID但找不到活动，也显示"自我申请"
            if (vo.getActivityName() == null) {
                vo.setActivityName("自我申请");
            }
            
            // 拼接床位路径（如果已安排床位）
            if (resident != null) {
                BedOccupancyDO occupancy = occupancyByResidentId.get(resident.getId());
                if (occupancy != null) {
                    BedDO bed = bedMap.get(occupancy.getBedId());
                    if (bed != null) {
                        RoomDO room = roomMap.get(bed.getRoomId());
                        if (room != null) {
                            // 拼接路径：房型/楼栋/单元/房间/床位
                            List<String> pathParts = new ArrayList<>();
                            
                            UnitDO unit = room.getUnitId() != null ? unitMap.get(room.getUnitId()) : null;
                            if (unit != null) {
                                BuildingDO building = unit.getBuildingId() != null ? buildingMap.get(unit.getBuildingId()) : null;
                                if (building != null) {
                                    RoomTypeDO roomType = building.getRoomTypeId() != null ? roomTypeMap.get(building.getRoomTypeId()) : null;
                                    if (roomType != null) {
                                        pathParts.add(roomType.getName());
                                    }
                                    pathParts.add(building.getName());
                                }
                                pathParts.add(unit.getName());
                            }
                            
                            pathParts.add(room.getRoomNo());
                            
                            // 添加床位号
                            if (bed.getBedNo() != null) {
                                pathParts.add(bed.getBedNo());
                            }
                            
                            // 添加铺位位置（如果有上下铺等，不是单一床铺）
                            if (bed.getPosition() != null && 
                                !com.qinlan.module.fabaosi.enums.BedPositionEnum.DEFAULT.equals(bed.getPosition())) {
                                String positionName = com.qinlan.module.fabaosi.enums.BedPositionEnum.getPositionName(bed.getPosition());
                                pathParts.add(positionName);
                            }
                            
                            vo.setBedPath(String.join("/", pathParts));
                            
                            // 如果已安排床位，更新状态为"已安排"
                            vo.setStatus("ARRANGED");
                        }
                    }
                }
            }
            
            result.add(vo);
        }
        
        log.info("返回用户住宿申请列表, userId={}, count={}", userId, result.size());
        return result;
    }

    @Override
    public AppMyAccommodationDetailRespVO getMyAccommodationDetail(Long id, Long userId) {
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 1. 查询住宿申请主表记录
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw new RuntimeException("住宿申请不存在");
        }
        
        // 2. 验证是否属于当前用户（通过手机号匹配）
        AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            throw new RuntimeException("用户信息不完整");
        }
        
        // 检查手机号是否匹配（与列表查询保持一致）
        List<FormSubmissionValueDO> mobileStringValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, id)
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueString, user.getMobile())
        );
        
        List<FormSubmissionValueDO> mobileNumberValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, id)
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueNumber, new BigDecimal(user.getMobile()))
        );
        
        boolean mobileMatched = !mobileStringValues.isEmpty() || !mobileNumberValues.isEmpty();
        
        if (!mobileMatched) {
            log.warn("手机号匹配失败, submissionId={}, userId={}, 用户手机号={}", id, userId, user.getMobile());
            throw new RuntimeException("无权查看此住宿申请");
        }
        
        // 3. 构建详情VO
        AppMyAccommodationDetailRespVO vo = new AppMyAccommodationDetailRespVO();
        vo.setId(submission.getId());
        
        // 转换状态：0-待审核，1-已通过，2-已拒绝
        if (submission.getStatus() != null) {
            if (submission.getStatus() == 0) {
                vo.setStatus("PENDING");
            } else if (submission.getStatus() == 1) {
                vo.setStatus("APPROVED");
            } else if (submission.getStatus() == 2) {
                vo.setStatus("REJECTED");
            } else {
                vo.setStatus("PENDING");
            }
        } else {
            vo.setStatus("PENDING");
        }
        vo.setStatusText(getAccommodationStatusText(vo.getStatus()));
        
        // 4. 查询活动信息
        if (submission.getBizId() != null) {
            ActivityDO activity = activityMapper.selectById(submission.getBizId());
            if (activity != null) {
                vo.setActivityId(activity.getId());
                vo.setActivityName(activity.getTitle());
            } else {
                vo.setActivityName("自主申请");
            }
        } else {
            vo.setActivityName("自主申请");
        }
        
        // 5. 查询表单字段值
        List<FormSubmissionValueDO> values = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, id)
        );
        
        // 5.1 批量查询字段定义，获取字段的显示名称（label）
        Set<String> fieldCodes = values.stream()
                .map(FormSubmissionValueDO::getFieldCode)
                .collect(Collectors.toSet());
        
        Map<String, String> fieldNameMap = new HashMap<>();
        if (!fieldCodes.isEmpty()) {
            List<FormFieldDefDO> fieldDefs = fieldDefMapper.selectList(
                    Wrappers.<FormFieldDefDO>lambdaQuery()
                            .in(FormFieldDefDO::getFieldCode, fieldCodes)
            );
            for (FormFieldDefDO def : fieldDefs) {
                fieldNameMap.put(def.getFieldCode(), def.getLabel());
            }
        }
        
        // 5.2 构建字段值列表，使用数据库中的label作为字段名称
        List<AppMyAccommodationDetailRespVO.FieldValueVO> fieldValues = new ArrayList<>();
        for (FormSubmissionValueDO v : values) {
            AppMyAccommodationDetailRespVO.FieldValueVO fieldValueVO = new AppMyAccommodationDetailRespVO.FieldValueVO();
            fieldValueVO.setFieldCode(v.getFieldCode());
            // 使用数据库中的label，如果没有则使用fieldCode
            fieldValueVO.setFieldName(fieldNameMap.getOrDefault(v.getFieldCode(), v.getFieldCode()));
            
            // 获取字段值
            String fieldValue = v.getValueString() != null ? v.getValueString() : 
                (v.getValueNumber() != null ? v.getValueNumber().toPlainString() :
                (v.getValueDate() != null ? v.getValueDate().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")) : ""));
            
            // 特殊字段格式化
            // 1. 性别字段：转换为中文
            if (isGenderField(v.getFieldCode())) {
                fieldValue = com.qinlan.module.fabaosi.enums.GenderEnum.getGenderName(fieldValue);
            }
            // 2. 日期字段：如果是时间戳，转换为日期格式
            else if (fieldValue.matches("\\d{13}")) { // 13位时间戳
                try {
                    long timestamp = Long.parseLong(fieldValue);
                    java.time.LocalDateTime dateTime = java.time.LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(timestamp), 
                        java.time.ZoneId.systemDefault()
                    );
                    fieldValue = dateTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } catch (Exception e) {
                    // 如果解析失败，保持原值
                }
            }
            
            fieldValueVO.setFieldValue(fieldValue);
            fieldValues.add(fieldValueVO);
        }
        
        vo.setFieldValues(fieldValues);
        
        // 6. 从字段值中提取基本信息
        for (FormSubmissionValueDO value : values) {
            if ("name".equals(value.getFieldCode())) {
                vo.setGuestName(value.getValueString());
            } else if (isGenderField(value.getFieldCode())) {
                vo.setGender(com.qinlan.module.fabaosi.enums.GenderEnum.getGenderName(value.getValueString()));
            } else if ("liveBeginDate".equals(value.getFieldCode())) {
                // 尝试解析日期字符串
                try {
                    vo.setCheckInDate(java.time.LocalDateTime.parse(value.getValueString() + "T00:00:00"));
                } catch (Exception e) {
                    // 忽略解析错误
                }
            } else if ("liveEndDate".equals(value.getFieldCode())) {
                try {
                    vo.setCheckOutDate(java.time.LocalDateTime.parse(value.getValueString() + "T00:00:00"));
                } catch (Exception e) {
                    // 忽略解析错误
                }
            }
        }
        
        // 7. 查询住宿人员信息（获取床位和备注）
        ResidentDO resident = residentMapper.selectOne(
                Wrappers.<ResidentDO>lambdaQuery()
                        .eq(ResidentDO::getSourceSubmissionId, id)
                        .last("LIMIT 1")
        );
        
        if (resident != null) {
            // 更新入住和离开时间（如果resident表中有）
            if (resident.getLiveBeginDate() != null) {
                vo.setCheckInDate(resident.getLiveBeginDate().atStartOfDay());
            }
            if (resident.getLiveEndDate() != null) {
                vo.setCheckOutDate(resident.getLiveEndDate().atStartOfDay());
            }
            
            // 获取备注
            if (resident.getRemark() != null) {
                vo.setRemark(resident.getRemark());
            }
            
            // 直接使用resident表中存储的完整路径
            if (resident.getLiveRoomDesc() != null) {
                vo.setBedPath(resident.getLiveRoomDesc());
                vo.setStatus("ARRANGED");
                vo.setStatusText(getAccommodationStatusText("ARRANGED"));
            }
        }
        
        // 8. 如果状态为已拒绝，查询拒绝原因
        if (submission.getStatus() != null && submission.getStatus() == 2) {
            // 优先从 form_submission 表的 remark 字段获取
            if (submission.getRemark() != null && !submission.getRemark().isEmpty()) {
                vo.setRejectReason(submission.getRemark());
                log.info("[住宿详情] 从 submission remark 获取拒绝原因: {}", submission.getRemark());
            } else {
                // 如果 remark 为空，尝试从黑名单表获取
                List<com.qinlan.module.fabaosi.dal.dataobject.blacklist.BlacklistDO> blacklists = 
                        blacklistService.getBlacklistBySubmissionId(submission.getId());
                if (blacklists != null && !blacklists.isEmpty()) {
                    vo.setRejectReason(blacklists.get(0).getReason());
                    log.info("[住宿详情] 从 blacklist 获取拒绝原因: {}", blacklists.get(0).getReason());
                }
            }
        }
        
        return vo;
    }
    
    /**
     * 转换住宿申请状态文本
     */
    private String getAccommodationStatusText(String status) {
        if (status == null) {
            return "待审核";
        }
        switch (status) {
            case "PENDING":
                return "待审核";
            case "APPROVED":
                return "已审核";
            case "REJECTED":
                return "已拒绝";
            case "ARRANGED":
                return "已安排";
            default:
                return "待审核";
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) {
            return "待审核";
        }
        switch (status) {
            case 0:
                return "待审核";
            case 1:
                return "已通过";
            case 2:
                return "已拒绝";
            default:
                return "待审核";
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeSubmission(Long id, String remark) {
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw exception(FORM_SUBMISSION_NOT_EXISTS);
        }
        submission.setStatus(SubmissionStatusEnum.COMPLETED);
        submission.setRemark(remark);
        submissionMapper.updateById(submission);
        log.info("completeSubmission: id={}, remark={}", id, remark);
    }

    @Override
    public AppSubmissionStatusRespVO getSubmissionStatus(String bizType, Long bizId) {
        AppSubmissionStatusRespVO resp = new AppSubmissionStatusRespVO();
        resp.setSubmitted(false);
        resp.setStatus(null);
        resp.setStatusText("");
        resp.setRemark("");

        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return resp;
        }

        // 查询当前用户在指定业务下的提交记录
        List<FormSubmissionDO> submissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .eq(FormSubmissionDO::getBizType, bizType)
                        .eq(FormSubmissionDO::getBizId, bizId)
                        .eq(FormSubmissionDO::getSubmitterUserId, userId)
                        .orderByDesc(FormSubmissionDO::getId)
                        .last("LIMIT 1")
        );

        if (CollUtil.isEmpty(submissions)) {
            return resp;
        }

        FormSubmissionDO submission = submissions.get(0);
        resp.setSubmitted(true);
        resp.setStatus(submission.getStatus());
        resp.setStatusText(SubmissionStatusEnum.getStatusName(submission.getStatus()));
        resp.setRemark(submission.getRemark() != null ? submission.getRemark() : "");
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubmissionFieldValue(Long submissionId, String fieldCode, String value) {
        // 1. 验证报名记录存在
        FormSubmissionDO submission = submissionMapper.selectById(submissionId);
        if (submission == null) {
            throw exception(FORM_SUBMISSION_NOT_EXISTS);
        }

        // 2. 查询该报名的所有字段值
        List<FormSubmissionValueDO> values = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, submissionId)
                        .eq(FormSubmissionValueDO::getFieldCode, fieldCode)
        );

        if (CollUtil.isEmpty(values)) {
            // 3. 字段值行不存在 → 自动创建（报名时未填写或后期新增字段）
            if (StrUtil.isBlank(value)) {
                // 空值无需创建空记录，与 submit 行为保持一致
                return;
            }
            FormFieldDefDO def = fieldDefMapper.selectOne(
                    Wrappers.<FormFieldDefDO>lambdaQuery()
                            .eq(FormFieldDefDO::getFieldCode, fieldCode)
            );
            if (def == null) {
                throw new ServiceException(FORM_SUBMISSION_FIELD_NOT_EXISTS.getCode(), "字段不存在：" + fieldCode);
            }
            FormSubmissionValueDO newRow = buildValueRow(submissionId, submission.getFormId(), def, def.getLabel(), value);
            valueMapper.insert(newRow);
            log.info("新增报名字段值: submissionId={}, fieldCode={}, value={}", submissionId, fieldCode, value);
            return;
        }

        // 4. 更新已有字段值（通常只有一个，但以防万一）
        for (FormSubmissionValueDO fieldValue : values) {
            // 根据dataType更新对应的值字段
            String dataType = fieldValue.getDataType();
            if ("STRING".equals(dataType) || "TEXT".equals(dataType)) {
                fieldValue.setValueString(value);
            } else if ("NUMBER".equals(dataType)) {
                try {
                    fieldValue.setValueNumber(new BigDecimal(value));
                } catch (Exception e) {
                    throw new ServiceException(FORM_SUBMISSION_FIELD_VALUE_INVALID.getCode(), "数字格式错误：" + value);
                }
            } else if ("DATE".equals(dataType)) {
                try {
                    // 支持多种日期格式
                    if (value.contains(" ")) {
                        fieldValue.setValueDate(LocalDateTime.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    } else {
                        fieldValue.setValueDate(LocalDate.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd")).atStartOfDay());
                    }
                } catch (Exception e) {
                    throw new ServiceException(FORM_SUBMISSION_FIELD_VALUE_INVALID.getCode(), "日期格式错误：" + value);
                }
            }
            valueMapper.updateById(fieldValue);
        }

        log.info("更新报名字段值: submissionId={}, fieldCode={}, value={}", submissionId, fieldCode, value);
    }

    @Override
    public List<AppMyZhunianRespVO> getMyZhunianList(Long userId, Integer pageSize) {
        if (userId == null) {
            return Collections.emptyList();
        }
        
        // 1. 获取当前用户的手机号
        AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            log.warn("用户不存在或手机号为空, userId={}", userId);
            return Collections.emptyList();
        }
        String mobile = user.getMobile();
        log.info("查询用户助念申请记录, userId={}, mobile={}", userId, mobile);
        
        int limit = pageSize != null && pageSize > 0 ? pageSize : 20;
        
        // 2. 通过手机号在 form_submission_value 表中查找助念申请的 submission_id
        List<FormSubmissionValueDO> mobileValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueString, mobile)
        );
        
        // 同时也尝试数字匹配
        List<FormSubmissionValueDO> mobileNumberValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueNumber, new BigDecimal(mobile))
        );
        
        // 合并去重
        Set<Long> submissionIdsByMobile = new HashSet<>();
        mobileValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        mobileNumberValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        
        if (submissionIdsByMobile.isEmpty()) {
            log.info("未找到用户助念申请记录, userId={}, mobile={}", userId, mobile);
            return Collections.emptyList();
        }
        
        log.info("找到助念申请记录ID列表, userId={}, count={}, ids={}", userId, submissionIdsByMobile.size(), submissionIdsByMobile);
        
        // 3. 查询助念申请主表记录（biz_type='zhunian'），按提交时间倒序
        List<FormSubmissionDO> submissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .in(FormSubmissionDO::getId, submissionIdsByMobile)
                        .eq(FormSubmissionDO::getBizType, "zhunian")
                        .orderByDesc(FormSubmissionDO::getSubmitTime)
                        .last("LIMIT " + limit)
        );
        
        if (CollUtil.isEmpty(submissions)) {
            return Collections.emptyList();
        }
        
        // 4. 批量提取所有submission_id用于查询字段值
        List<Long> submissionIds = CollectionUtils.convertList(submissions, FormSubmissionDO::getId);
        
        // 5. 批量查询所有字段值
        List<FormSubmissionValueDO> allValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .in(FormSubmissionValueDO::getSubmissionId, submissionIds)
        );
        Map<Long, List<FormSubmissionValueDO>> valuesBySubId = allValues.stream()
                .collect(Collectors.groupingBy(FormSubmissionValueDO::getSubmissionId));
        
        // 6. 批量查询活动信息（如果有bizId）
        Set<Long> activityIds = submissions.stream()
                .map(FormSubmissionDO::getBizId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, ActivityDO> activityMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(activityIds)) {
            List<ActivityDO> activities = activityMapper.selectBatchIds(activityIds);
            activityMap = activities.stream()
                    .collect(Collectors.toMap(ActivityDO::getId, a -> a, (a, b) -> a));
        }
        
        // 7. 组装VO列表
        List<AppMyZhunianRespVO> result = new ArrayList<>();
        for (FormSubmissionDO sub : submissions) {
            AppMyZhunianRespVO vo = new AppMyZhunianRespVO();
            vo.setId(sub.getId());
            vo.setActivityId(sub.getBizId());
            vo.setStatus(mapStatusToString(sub.getStatus()));
            vo.setSubmitTime(sub.getSubmitTime());
            
            // 获取字段值
            List<FormSubmissionValueDO> values = valuesBySubId.getOrDefault(sub.getId(), Collections.emptyList());
            
            // 提取姓名、性别、申请日期
            String applicantName = null;
            String gender = null;
            java.time.LocalDateTime applyDate = null;
            
            for (FormSubmissionValueDO value : values) {
                String fieldCode = value.getFieldCode();
                if ("xingming".equals(fieldCode) || "name".equals(fieldCode)) {
                    applicantName = value.getValueString();
                } else if ("gender".equals(fieldCode) || "xingbie".equals(fieldCode)) {
                    gender = value.getValueString();
                } else if ("shenqingriqi".equals(fieldCode) || "applyDate".equals(fieldCode)) {
                    if (value.getValueDate() != null) {
                        applyDate = value.getValueDate();
                    }
                }
            }
            
            vo.setApplicantName(applicantName);
            vo.setGender(gender);
            vo.setApplyDate(applyDate);
            
            // 活动名称
            if (sub.getBizId() != null) {
                ActivityDO activity = activityMap.get(sub.getBizId());
                if (activity != null) {
                    vo.setActivityName(activity.getTitle());
                } else {
                    vo.setActivityName("助念申请");
                }
            } else {
                vo.setActivityName("助念申请");
            }
            
            if (vo.getActivityName() == null) {
                vo.setActivityName("助念申请");
            }
            
            result.add(vo);
        }
        
        log.info("返回助念申请记录, userId={}, count={}", userId, result.size());
        return result;
    }

    @Override
    public AppMyZhunianDetailRespVO getMyZhunianDetail(Long id, Long userId) {
        if (id == null || userId == null) {
            return null;
        }
        
        // 1. 获取当前用户的手机号
        AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            log.warn("用户不存在或手机号为空, userId={}", userId);
            return null;
        }
        String mobile = user.getMobile();
        
        // 2. 查询提交记录
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            log.warn("助念申请记录不存在, id={}", id);
            return null;
        }
        
        // 3. 验证是否属于当前用户（通过手机号）
        List<FormSubmissionValueDO> mobileValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, id)
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueString, mobile)
        );
        
        if (mobileValues.isEmpty()) {
            // 尝试数字匹配
            List<FormSubmissionValueDO> mobileNumberValues = valueMapper.selectList(
                    Wrappers.<FormSubmissionValueDO>lambdaQuery()
                            .eq(FormSubmissionValueDO::getSubmissionId, id)
                            .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                            .eq(FormSubmissionValueDO::getValueNumber, new BigDecimal(mobile))
            );
            if (mobileNumberValues.isEmpty()) {
                log.warn("助念申请记录不属于当前用户, id={}, userId={}", id, userId);
                return null;
            }
        }
        
        // 4. 查询字段值
        List<FormSubmissionValueDO> allValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, id)
        );
        
        // 4.1 批量查询字段定义，获取字段的显示名称（label）
        Set<String> fieldCodes = allValues.stream()
                .map(FormSubmissionValueDO::getFieldCode)
                .collect(Collectors.toSet());
        
        Map<String, String> fieldNameMap = new HashMap<>();
        if (!fieldCodes.isEmpty()) {
            List<FormFieldDefDO> fieldDefs = fieldDefMapper.selectList(
                    Wrappers.<FormFieldDefDO>lambdaQuery()
                            .in(FormFieldDefDO::getFieldCode, fieldCodes)
            );
            for (FormFieldDefDO def : fieldDefs) {
                fieldNameMap.put(def.getFieldCode(), def.getLabel());
            }
        }
        
        // 5. 查询活动信息
        ActivityDO activity = null;
        if (submission.getBizId() != null) {
            activity = activityMapper.selectById(submission.getBizId());
        }
        
        // 6. 组装详情VO
        AppMyZhunianDetailRespVO vo = new AppMyZhunianDetailRespVO();
        vo.setId(submission.getId());
        vo.setActivityId(submission.getBizId());
        vo.setStatus(mapStatusToString(submission.getStatus()));
        vo.setStatusText(getStatusText(submission.getStatus()));
        vo.setRemark(submission.getRemark());
        // 拒绝原因从remark字段获取
        if (submission.getStatus() != null && submission.getStatus() == 2) {
            vo.setRejectReason(submission.getRemark());
        }
        vo.setSubmitTime(submission.getSubmitTime());
        
        // 提取字段值
        String applicantName = null;
        String gender = null;
        java.time.LocalDateTime applyDate = null;
        List<AppMyZhunianDetailRespVO.FieldValueVO> fieldValues = new ArrayList<>();
        
        for (FormSubmissionValueDO value : allValues) {
            String fieldCode = value.getFieldCode();
            
            // 提取特定字段
            if ("xingming".equals(fieldCode) || "name".equals(fieldCode)) {
                applicantName = value.getValueString();
            } else if ("gender".equals(fieldCode) || "xingbie".equals(fieldCode)) {
                gender = value.getValueString();
            } else if ("shenqingriqi".equals(fieldCode) || "applyDate".equals(fieldCode)) {
                if (value.getValueDate() != null) {
                    applyDate = value.getValueDate();
                }
            }
            
            // 构建字段值列表（排除手机号）
            if (!"mobile".equals(fieldCode)) {
                AppMyZhunianDetailRespVO.FieldValueVO fv = new AppMyZhunianDetailRespVO.FieldValueVO();
                fv.setFieldCode(fieldCode);
                // 使用数据库中的label，如果没有则使用fieldCode
                fv.setFieldName(fieldNameMap.getOrDefault(fieldCode, fieldCode));
                
                // 根据数据类型获取值
                String fieldValue = "";
                if ("STRING".equals(value.getDataType())) {
                    fieldValue = value.getValueString();
                } else if ("NUMBER".equals(value.getDataType())) {
                    fieldValue = value.getValueNumber() != null ? value.getValueNumber().toString() : "";
                } else if ("DATE".equals(value.getDataType())) {
                    if (value.getValueDate() != null) {
                        fieldValue = value.getValueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    }
                }
                
                // 特殊字段翻译：性别字段 man/woman -> 男/女
                if ("gender".equals(fieldCode) || "xingbie".equals(fieldCode)) {
                    if ("man".equalsIgnoreCase(fieldValue) || "male".equalsIgnoreCase(fieldValue)) {
                        fieldValue = "男";
                    } else if ("woman".equalsIgnoreCase(fieldValue) || "female".equalsIgnoreCase(fieldValue)) {
                        fieldValue = "女";
                    }
                }
                
                fv.setFieldValue(fieldValue);
                fieldValues.add(fv);
            }
        }
        
        vo.setApplicantName(applicantName);
        vo.setGender(gender);
        vo.setApplyDate(applyDate);
        vo.setFieldValues(fieldValues);
        
        // 活动名称
        if (activity != null) {
            vo.setActivityName(activity.getTitle());
        } else {
            vo.setActivityName("助念申请");
        }
        
        log.info("获取助念申请详情, id={}, userId={}", id, userId);
        return vo;
    }

    @Override
    public List<AppMyFeedbackRespVO> getMyFeedbackList(Long userId, Integer pageSize) {
        if (userId == null) {
            return Collections.emptyList();
        }
        
        // 1. 获取当前用户的手机号
        AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            log.warn("用户不存在或手机号为空, userId={}", userId);
            return Collections.emptyList();
        }
        String mobile = user.getMobile();
        log.info("查询用户寺务上报记录, userId={}, mobile={}", userId, mobile);
        
        int limit = pageSize != null && pageSize > 0 ? pageSize : 20;
        
        // 2. 通过手机号在 form_submission_value 表中查找寺务上报的 submission_id
        List<FormSubmissionValueDO> mobileValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueString, mobile)
        );
        
        // 同时也尝试数字匹配
        List<FormSubmissionValueDO> mobileNumberValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueNumber, new BigDecimal(mobile))
        );
        
        // 合并去重
        Set<Long> submissionIdsByMobile = new HashSet<>();
        mobileValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        mobileNumberValues.forEach(v -> submissionIdsByMobile.add(v.getSubmissionId()));
        
        if (submissionIdsByMobile.isEmpty()) {
            log.info("未找到用户寺务上报记录, userId={}, mobile={}", userId, mobile);
            return Collections.emptyList();
        }
        
        log.info("找到寺务上报记录ID列表, userId={}, count={}, ids={}", userId, submissionIdsByMobile.size(), submissionIdsByMobile);
        
        // 3. 查询寺务上报主表记录（biz_type='feedback'），按提交时间倒序
        List<FormSubmissionDO> submissions = submissionMapper.selectList(
                Wrappers.<FormSubmissionDO>lambdaQuery()
                        .in(FormSubmissionDO::getId, submissionIdsByMobile)
                        .eq(FormSubmissionDO::getBizType, "feedback")
                        .orderByDesc(FormSubmissionDO::getSubmitTime)
                        .last("LIMIT " + limit)
        );
        
        if (CollUtil.isEmpty(submissions)) {
            return Collections.emptyList();
        }
        
        // 4. 批量提取所有submission_id用于查询字段值
        List<Long> submissionIds = CollectionUtils.convertList(submissions, FormSubmissionDO::getId);
        
        // 5. 批量查询所有字段值
        List<FormSubmissionValueDO> allValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .in(FormSubmissionValueDO::getSubmissionId, submissionIds)
        );
        Map<Long, List<FormSubmissionValueDO>> valuesBySubId = allValues.stream()
                .collect(Collectors.groupingBy(FormSubmissionValueDO::getSubmissionId));
        
        // 6. 批量查询活动信息（如果有bizId）
        Set<Long> activityIds = submissions.stream()
                .map(FormSubmissionDO::getBizId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, ActivityDO> activityMap = Collections.emptyMap();
        if (CollUtil.isNotEmpty(activityIds)) {
            List<ActivityDO> activities = activityMapper.selectBatchIds(activityIds);
            activityMap = activities.stream()
                    .collect(Collectors.toMap(ActivityDO::getId, a -> a, (a, b) -> a));
        }
        
        // 7. 组装VO列表
        List<AppMyFeedbackRespVO> result = new ArrayList<>();
        for (FormSubmissionDO sub : submissions) {
            AppMyFeedbackRespVO vo = new AppMyFeedbackRespVO();
            vo.setId(sub.getId());
            vo.setActivityId(sub.getBizId());
            vo.setStatus(mapStatusToString(sub.getStatus()));
            vo.setSubmitTime(sub.getSubmitTime());
            
            // 获取字段值
            List<FormSubmissionValueDO> values = valuesBySubId.getOrDefault(sub.getId(), Collections.emptyList());
            
            // 提取姓名、性别、上报日期
            String reporterName = null;
            String gender = null;
            java.time.LocalDateTime reportDate = null;
            
            for (FormSubmissionValueDO value : values) {
                String fieldCode = value.getFieldCode();
                if ("xingming".equals(fieldCode) || "name".equals(fieldCode)) {
                    reporterName = value.getValueString();
                } else if ("gender".equals(fieldCode) || "xingbie".equals(fieldCode)) {
                    gender = value.getValueString();
                } else if ("shangbaoriqi".equals(fieldCode) || "reportDate".equals(fieldCode)) {
                    if (value.getValueDate() != null) {
                        reportDate = value.getValueDate();
                    }
                }
            }
            
            vo.setReporterName(reporterName);
            vo.setGender(gender);
            vo.setReportDate(reportDate);
            
            // 活动名称
            if (sub.getBizId() != null) {
                ActivityDO activity = activityMap.get(sub.getBizId());
                if (activity != null) {
                    vo.setActivityName(activity.getTitle());
                } else {
                    vo.setActivityName("寺务上报");
                }
            } else {
                vo.setActivityName("寺务上报");
            }
            
            if (vo.getActivityName() == null) {
                vo.setActivityName("寺务上报");
            }
            
            result.add(vo);
        }
        
        log.info("返回寺务上报记录, userId={}, count={}", userId, result.size());
        return result;
    }

    @Override
    public AppMyFeedbackDetailRespVO getMyFeedbackDetail(Long id, Long userId) {
        if (id == null || userId == null) {
            return null;
        }
        
        // 1. 获取当前用户的手机号
        AppUserDO user = appUserMapper.selectById(userId);
        if (user == null || user.getMobile() == null) {
            log.warn("用户不存在或手机号为空, userId={}", userId);
            return null;
        }
        String mobile = user.getMobile();
        
        // 2. 查询提交记录
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            log.warn("寺务上报记录不存在, id={}", id);
            return null;
        }
        
        // 3. 验证是否属于当前用户（通过手机号）
        List<FormSubmissionValueDO> mobileValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, id)
                        .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                        .eq(FormSubmissionValueDO::getValueString, mobile)
        );
        
        if (mobileValues.isEmpty()) {
            // 尝试数字匹配
            List<FormSubmissionValueDO> mobileNumberValues = valueMapper.selectList(
                    Wrappers.<FormSubmissionValueDO>lambdaQuery()
                            .eq(FormSubmissionValueDO::getSubmissionId, id)
                            .eq(FormSubmissionValueDO::getFieldCode, "mobile")
                            .eq(FormSubmissionValueDO::getValueNumber, new BigDecimal(mobile))
            );
            if (mobileNumberValues.isEmpty()) {
                log.warn("寺务上报记录不属于当前用户, id={}, userId={}", id, userId);
                return null;
            }
        }
        
        // 4. 查询字段值
        List<FormSubmissionValueDO> allValues = valueMapper.selectList(
                Wrappers.<FormSubmissionValueDO>lambdaQuery()
                        .eq(FormSubmissionValueDO::getSubmissionId, id)
        );
        
        // 4.1 批量查询字段定义，获取字段的显示名称（label）
        Set<String> fieldCodes = allValues.stream()
                .map(FormSubmissionValueDO::getFieldCode)
                .collect(Collectors.toSet());
        
        Map<String, String> fieldNameMap = new HashMap<>();
        if (!fieldCodes.isEmpty()) {
            List<FormFieldDefDO> fieldDefs = fieldDefMapper.selectList(
                    Wrappers.<FormFieldDefDO>lambdaQuery()
                            .in(FormFieldDefDO::getFieldCode, fieldCodes)
            );
            for (FormFieldDefDO def : fieldDefs) {
                fieldNameMap.put(def.getFieldCode(), def.getLabel());
            }
        }
        
        // 5. 查询活动信息
        ActivityDO activity = null;
        if (submission.getBizId() != null) {
            activity = activityMapper.selectById(submission.getBizId());
        }
        
        // 6. 组装详情VO
        AppMyFeedbackDetailRespVO vo = new AppMyFeedbackDetailRespVO();
        vo.setId(submission.getId());
        vo.setActivityId(submission.getBizId());
        vo.setStatus(mapStatusToString(submission.getStatus()));
        vo.setStatusText(getStatusText(submission.getStatus()));
        vo.setRemark(submission.getRemark());
        // 拒绝原因从remark字段获取
        if (submission.getStatus() != null && submission.getStatus() == 2) {
            vo.setRejectReason(submission.getRemark());
        }
        vo.setSubmitTime(submission.getSubmitTime());
        
        // 提取字段值
        String reporterName = null;
        String gender = null;
        java.time.LocalDateTime reportDate = null;
        List<AppMyFeedbackDetailRespVO.FieldValueVO> fieldValues = new ArrayList<>();
        
        for (FormSubmissionValueDO value : allValues) {
            String fieldCode = value.getFieldCode();
            
            // 提取特定字段
            if ("xingming".equals(fieldCode) || "name".equals(fieldCode)) {
                reporterName = value.getValueString();
            } else if ("gender".equals(fieldCode) || "xingbie".equals(fieldCode)) {
                gender = value.getValueString();
            } else if ("shangbaoriqi".equals(fieldCode) || "reportDate".equals(fieldCode)) {
                if (value.getValueDate() != null) {
                    reportDate = value.getValueDate();
                }
            }
            
            // 构建字段值列表（排除手机号）
            if (!"mobile".equals(fieldCode)) {
                AppMyFeedbackDetailRespVO.FieldValueVO fv = new AppMyFeedbackDetailRespVO.FieldValueVO();
                fv.setFieldCode(fieldCode);
                // 使用数据库中的label，如果没有则使用fieldCode
                fv.setFieldName(fieldNameMap.getOrDefault(fieldCode, fieldCode));
                
                // 根据数据类型获取值
                String fieldValue = "";
                if ("STRING".equals(value.getDataType())) {
                    fieldValue = value.getValueString();
                } else if ("NUMBER".equals(value.getDataType())) {
                    fieldValue = value.getValueNumber() != null ? value.getValueNumber().toString() : "";
                } else if ("DATE".equals(value.getDataType())) {
                    if (value.getValueDate() != null) {
                        fieldValue = value.getValueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    }
                }
                
                // 特殊字段翻译
                // 1. 性别字段：man/woman -> 男/女
                if ("gender".equals(fieldCode) || "xingbie".equals(fieldCode)) {
                    if ("man".equalsIgnoreCase(fieldValue) || "male".equalsIgnoreCase(fieldValue)) {
                        fieldValue = "男";
                    } else if ("woman".equalsIgnoreCase(fieldValue) || "female".equalsIgnoreCase(fieldValue)) {
                        fieldValue = "女";
                    }
                }
                // 2. 上报类型字段：使用数据字典翻译
                else if ("feedbacktype".equals(fieldCode) || "feedback_type".equals(fieldCode) || "type".equals(fieldCode)) {
                    fieldValue = convertDictValueToLabel("fabaosi_feedback_type", fieldValue);
                }
                
                fv.setFieldValue(fieldValue);
                fieldValues.add(fv);
            }
        }
        
        vo.setReporterName(reporterName);
        vo.setGender(gender);
        vo.setReportDate(reportDate);
        vo.setFieldValues(fieldValues);
        
        // 活动名称
        if (activity != null) {
            vo.setActivityName(activity.getTitle());
        } else {
            vo.setActivityName("寺务上报");
        }
        
        log.info("获取寺务上报详情, id={}, userId={}", id, userId);
        return vo;
    }
}
