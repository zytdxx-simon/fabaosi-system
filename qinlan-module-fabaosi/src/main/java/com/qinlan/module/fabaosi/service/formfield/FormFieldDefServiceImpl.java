package com.qinlan.module.fabaosi.service.formfield;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.formfield.FormFieldDefDO;
import com.qinlan.module.fabaosi.dal.mysql.formfield.FormFieldDefMapper;
import com.qinlan.module.fabaosi.dal.mysql.form.FormFieldMapper;
import com.qinlan.module.fabaosi.enums.formfield.FormFieldEnums;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

@Service
@Validated
public class FormFieldDefServiceImpl implements FormFieldDefService {

    @Resource
    private FormFieldDefMapper fieldDefMapper;

    @Resource
    private FormFieldMapper formFieldMapper;

    @Override
    public Long createFormFieldDef(FormFieldDefSaveReqVO reqVO) {
        validateForSave(null, reqVO);
        FormFieldDefDO entity = BeanUtils.toBean(reqVO, FormFieldDefDO.class);
        if (entity.getDataType() == null || entity.getDataType().isEmpty()) {
            entity.setDataType(FormFieldEnums.defaultDataType(entity.getWidgetType()));
        }
        fieldDefMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public void updateFormFieldDef(FormFieldDefSaveReqVO reqVO) {
        validateExists(reqVO.getId());
        validateForSave(reqVO.getId(), reqVO);
        FormFieldDefDO entity = BeanUtils.toBean(reqVO, FormFieldDefDO.class);
        if (entity.getDataType() == null || entity.getDataType().isEmpty()) {
            entity.setDataType(FormFieldEnums.defaultDataType(entity.getWidgetType()));
        }
        fieldDefMapper.updateById(entity);
    }

    @Override
    public void deleteFormFieldDef(Long id) {
        validateExists(id);
        validateNotInUse(Collections.singletonList(id));
        fieldDefMapper.deleteById(id);
    }

    @Override
    public void deleteFormFieldDefList(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        List<FormFieldDefDO> list = fieldDefMapper.selectByIds(ids);
        if (list.size() != ids.size()) {
            throw exception(FORM_FIELD_DEF_NOT_EXISTS);
        }
        validateNotInUse(ids);
        fieldDefMapper.deleteByIds(ids);
    }

    @Override
    public FormFieldDefDO getFormFieldDef(Long id) {
        return fieldDefMapper.selectById(id);
    }

    @Override
    public PageResult<FormFieldDefDO> getFormFieldDefPage(FormFieldDefPageReqVO reqVO) {
        return fieldDefMapper.selectPage(reqVO);
    }

    @Override
    public List<FormFieldDefDO> getEnabledList() {
        return fieldDefMapper.selectListByEnabled();
    }

    @Override
    public Map<Long, FormFieldDefDO> getMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        return CollectionUtils.convertMap(fieldDefMapper.selectByIds(ids), FormFieldDefDO::getId);
    }

    @Override
    public FormFieldDefDO validateExists(Long id) {
        FormFieldDefDO entity = fieldDefMapper.selectById(id);
        if (entity == null) {
            throw exception(FORM_FIELD_DEF_NOT_EXISTS);
        }
        return entity;
    }

    private void validateForSave(Long currentId, FormFieldDefSaveReqVO reqVO) {
        // 编码唯一
        FormFieldDefDO existed = fieldDefMapper.selectByFieldCode(reqVO.getFieldCode());
        if (existed != null && !existed.getId().equals(currentId)) {
            throw exception(FORM_FIELD_DEF_CODE_DUPLICATE);
        }
        // 枚举型必须配置选项来源
        if (FormFieldEnums.isEnumWidget(reqVO.getWidgetType())) {
            String src = reqVO.getOptionSource();
            if (src == null
                    || (FormFieldEnums.OPTION_DICT.equals(src) && (reqVO.getOptionDictType() == null || reqVO.getOptionDictType().isEmpty()))
                    || (FormFieldEnums.OPTION_MANUAL.equals(src) && (reqVO.getOptionItems() == null || reqVO.getOptionItems().isEmpty()))) {
                throw exception(FORM_FIELD_DEF_OPTION_REQUIRED);
            }
        }
    }

    private void validateNotInUse(Collection<Long> ids) {
        Long count = formFieldMapper.selectCountByFieldDefIds(ids);
        if (count != null && count > 0) {
            throw exception(FORM_FIELD_DEF_IN_USE);
        }
    }

    // 防止编译期警告：Convert 占位
    @SuppressWarnings("unused")
    private static void unused() {
        Convert.toLong(0);
    }
}
