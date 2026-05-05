package com.qinlan.module.fabaosi.service.formsubmission;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.idev.excel.FastExcel;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionRespVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionSubmitReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormFieldDO;
import com.qinlan.module.fabaosi.dal.dataobject.formfield.FormFieldDefDO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionValueDO;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionMapper;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionValueMapper;
import com.qinlan.module.fabaosi.enums.formfield.FormFieldEnums;
import com.qinlan.module.fabaosi.service.form.FormService;
import com.qinlan.module.fabaosi.service.formfield.FormFieldDefService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(FormSubmissionSubmitReqVO reqVO) {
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
        // 写主表
        FormSubmissionDO submission = FormSubmissionDO.builder()
                .formId(form.getId())
                .bizType(reqVO.getBizType())
                .bizId(reqVO.getBizId())
                .submitTime(LocalDateTime.now())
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
        FormSubmissionRespVO resp = toResp(sub, valueMapper.selectListBySubmissionIds(Collections.singletonList(id)));
        return resp;
    }

    private FormSubmissionRespVO toResp(FormSubmissionDO sub, List<FormSubmissionValueDO> values) {
        FormSubmissionRespVO r = new FormSubmissionRespVO();
        r.setId(sub.getId());
        r.setFormId(sub.getFormId());
        r.setBizType(sub.getBizType());
        r.setBizId(sub.getBizId());
        r.setSubmitterUserId(sub.getSubmitterUserId());
        r.setSubmitTime(sub.getSubmitTime());
        List<FormSubmissionRespVO.ValueVO> vs = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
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
                map.put(v.getFieldCode(), pickDisplayValue(v));
            }
        }
        r.setValues(vs);
        r.setValueMap(map);
        return r;
    }

    private static Object pickDisplayValue(FormSubmissionValueDO v) {
        if (v.getValueString() != null) return v.getValueString();
        if (v.getValueNumber() != null) return v.getValueNumber();
        if (v.getValueDate() != null) return v.getValueDate();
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
        if (reqVO.getFormId() == null) {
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
        List<FormSubmissionRespVO> list = page.getList().stream()
                .map(sub -> toResp(sub, valuesBySubId.getOrDefault(sub.getId(), Collections.emptyList())))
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
        List<List<String>> head = new ArrayList<>();
        head.add(Collections.singletonList("提交编号"));
        head.add(Collections.singletonList("提交时间"));
        List<String> codes = new ArrayList<>();
        for (com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO.FieldDetailVO f : fields) {
            head.add(Collections.singletonList(f.getLabel()));
            codes.add(f.getFieldCode());
        }
        // 数据
        PageResult<FormSubmissionRespVO> page = getSubmissionPage(reqVO);
        List<List<Object>> data = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (FormSubmissionRespVO r : page.getList()) {
            List<Object> row = new ArrayList<>();
            row.add(r.getId());
            row.add(r.getSubmitTime() == null ? "" : r.getSubmitTime().format(fmt));
            for (String code : codes) {
                Object v = r.getValueMap() == null ? null : r.getValueMap().get(code);
                row.add(v == null ? "" : (v instanceof LocalDateTime ? ((LocalDateTime) v).format(fmt) : v.toString()));
            }
            data.add(row);
        }
        // 输出
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String fileName = URLEncoder.encode((detail.getName() == null ? "提交记录" : detail.getName()) + ".xls",
                StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        try (OutputStream os = response.getOutputStream()) {
            FastExcel.write(os).head(head).sheet("数据").doWrite(data);
        }
    }

    @Override
    public FormSubmissionDO getSubmission(Long id) {
        return submissionMapper.selectById(id);
    }

    // 防止 Wrappers 未使用警告
    @SuppressWarnings("unused")
    private static void unused() {
        Wrappers.lambdaQuery();
    }
}
