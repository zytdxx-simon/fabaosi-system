package com.qinlan.module.fabaosi.service.form;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormFieldDO;
import com.qinlan.module.fabaosi.dal.dataobject.formfield.FormFieldDefDO;
import com.qinlan.module.fabaosi.dal.mysql.form.FormFieldMapper;
import com.qinlan.module.fabaosi.dal.mysql.form.FormMapper;
import com.qinlan.module.fabaosi.service.formfield.FormFieldDefService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

@Service
@Validated
public class FormServiceImpl implements FormService {

    @Resource
    private FormMapper formMapper;

    @Resource
    private FormFieldMapper formFieldMapper;

    @Resource
    private FormFieldDefService formFieldDefService;

    @Resource
    private com.qinlan.module.fabaosi.dal.mysql.activity.ActivityMapper activityMapper;

    @Resource
    private com.qinlan.module.fabaosi.dal.mysql.formfield.FormFieldDefMapper formFieldDefMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createForm(FormSaveReqVO reqVO) {
        validateFields(reqVO);
        FormDO form = BeanUtils.toBean(reqVO, FormDO.class);
        formMapper.insert(form);
        saveFields(form.getId(), reqVO);
        return form.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateForm(FormSaveReqVO reqVO) {
        validateExists(reqVO.getId());
        validateFields(reqVO);
        FormDO form = BeanUtils.toBean(reqVO, FormDO.class);
        formMapper.updateById(form);
        // 全量替换字段配置
        formFieldMapper.deleteByFormId(form.getId());
        saveFields(form.getId(), reqVO);
    }

    private void validateFields(FormSaveReqVO reqVO) {
        if (CollUtil.isEmpty(reqVO.getFields())) {
            throw exception(FORM_FIELD_EMPTY);
        }
        Set<Long> ids = reqVO.getFields().stream()
                .map(FormSaveReqVO.FieldItemVO::getFieldDefId)
                .collect(Collectors.toSet());
        Map<Long, FormFieldDefDO> map = formFieldDefService.getMap(ids);
        if (map.size() != ids.size()) {
            throw exception(FORM_FIELD_DEF_NOT_EXISTS);
        }
    }

    private void saveFields(Long formId, FormSaveReqVO reqVO) {
        Set<Long> ids = reqVO.getFields().stream()
                .map(FormSaveReqVO.FieldItemVO::getFieldDefId)
                .collect(Collectors.toSet());
        Map<Long, FormFieldDefDO> defMap = formFieldDefService.getMap(ids);
        List<FormFieldDO> rows = new ArrayList<>(reqVO.getFields().size());
        int autoSort = 0;
        for (FormSaveReqVO.FieldItemVO item : reqVO.getFields()) {
            FormFieldDefDO def = defMap.get(item.getFieldDefId());
            FormFieldDO row = FormFieldDO.builder()
                    .formId(formId)
                    .fieldDefId(item.getFieldDefId())
                    .fieldCode(def.getFieldCode())
                    .labelOverride(item.getLabelOverride())
                    .required(Boolean.TRUE.equals(item.getRequired()))
                    .colSpan(item.getColSpan() == null ? 24 : item.getColSpan())
                    .sort(item.getSort() == null ? autoSort : item.getSort())
                    .defaultValueOverride(item.getDefaultValueOverride())
                    .build();
            rows.add(row);
            autoSort++;
        }
        formFieldMapper.insertBatch(rows);
        // 占位提示直接回写到字段定义上，不走 override
        for (FormSaveReqVO.FieldItemVO item : reqVO.getFields()) {
            if (StrUtil.isNotBlank(item.getPlaceholder())) {
                FormFieldDefDO def = defMap.get(item.getFieldDefId());
                if (def != null && !Objects.equals(def.getPlaceholder(), item.getPlaceholder())) {
                    def.setPlaceholder(item.getPlaceholder());
                    formFieldDefMapper.updateById(def);
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteForm(Long id) {
        validateExists(id);
        
        // 检查是否有活动正在使用此表单
        Long count = activityMapper.selectCountByRegistrationFormId(id);
        if (count > 0) {
            throw exception(FORM_IN_USE_BY_ACTIVITY);
        }
        
        formMapper.deleteById(id);
        formFieldMapper.deleteByFormId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFormList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        for (Long id : ids) {
            deleteForm(id);
        }
    }

    private void validateExists(Long id) {
        if (formMapper.selectById(id) == null) {
            throw exception(FORM_NOT_EXISTS);
        }
    }

    @Override
    public FormDO getForm(Long id) {
        return formMapper.selectById(id);
    }

    @Override
    public PageResult<FormDO> getFormPage(FormPageReqVO reqVO) {
        return formMapper.selectPage(reqVO);
    }

    @Override
    public FormDetailRespVO getFormDetail(Long id) {
        FormDO form = formMapper.selectById(id);
        if (form == null) {
            throw exception(FORM_NOT_EXISTS);
        }
        FormDetailRespVO resp = BeanUtils.toBean(form, FormDetailRespVO.class);
        List<FormFieldDO> fields = formFieldMapper.selectListByFormId(id);
        if (CollUtil.isEmpty(fields)) {
            resp.setFields(Collections.emptyList());
            return resp;
        }
        Map<Long, FormFieldDefDO> defMap = formFieldDefService.getMap(
                CollectionUtils.convertSet(fields, FormFieldDO::getFieldDefId));
        List<FormDetailRespVO.FieldDetailVO> merged = new ArrayList<>(fields.size());
        for (FormFieldDO ff : fields) {
            FormFieldDefDO def = defMap.get(ff.getFieldDefId());
            if (def == null) {
                continue; // 字段定义被删除则跳过
            }
            FormDetailRespVO.FieldDetailVO v = new FormDetailRespVO.FieldDetailVO();
            v.setId(ff.getId());
            v.setFieldDefId(def.getId());
            v.setFieldCode(def.getFieldCode());
            v.setLabel(ff.getLabelOverride() != null && !ff.getLabelOverride().isEmpty()
                    ? ff.getLabelOverride() : def.getLabel());
            v.setWidgetType(def.getWidgetType());
            v.setDataType(def.getDataType());
            v.setOptionSource(def.getOptionSource());
            v.setOptionDictType(def.getOptionDictType());
            v.setOptionItems(def.getOptionItems());
            v.setPlaceholder(def.getPlaceholder());
            v.setDefaultValue(ff.getDefaultValueOverride() != null && !ff.getDefaultValueOverride().isEmpty()
                    ? ff.getDefaultValueOverride() : def.getDefaultValue());
            v.setMaxLength(def.getMaxLength());
            v.setMinValue(def.getMinValue());
            v.setMaxValue(def.getMaxValue());
            v.setRequired(Boolean.TRUE.equals(ff.getRequired()));
            v.setColSpan(ff.getColSpan() == null ? 24 : ff.getColSpan());
            v.setSort(ff.getSort() == null ? 0 : ff.getSort());
            merged.add(v);
        }
        resp.setFields(merged);
        return resp;
    }

    @Override
    public FormDetailRespVO getFormDetailByType(String formType) {
        // 根据form_type动态查询表单（取最新的启用表单）
        FormDO form = formMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FormDO>()
                        .eq(FormDO::getFormType, formType)
                        .eq(FormDO::getStatus, 0) // 0-启用
                        .orderByDesc(FormDO::getId)
                        .last("LIMIT 1")
        );
        if (form == null) {
            throw exception(FORM_NOT_EXISTS);
        }
        return getFormDetail(form.getId());
    }

    @Override
    public FormDO validateUsableForm(Long id) {
        FormDO form = formMapper.selectById(id);
        if (form == null) {
            throw exception(FORM_NOT_EXISTS);
        }
        if (form.getStatus() != null && form.getStatus() != 0) {
            throw exception(FORM_DISABLED);
        }
        return form;
    }

    @Override
    public List<FormFieldDO> listFieldsByFormId(Long formId) {
        return formFieldMapper.selectListByFormId(formId);
    }

}
