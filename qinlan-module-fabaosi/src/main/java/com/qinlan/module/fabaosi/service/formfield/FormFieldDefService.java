package com.qinlan.module.fabaosi.service.formfield;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.formfield.FormFieldDefDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 基础字段定义 Service.
 */
public interface FormFieldDefService {

    Long createFormFieldDef(@Valid FormFieldDefSaveReqVO reqVO);

    void updateFormFieldDef(@Valid FormFieldDefSaveReqVO reqVO);

    void deleteFormFieldDef(Long id);

    void deleteFormFieldDefList(List<Long> ids);

    FormFieldDefDO getFormFieldDef(Long id);

    PageResult<FormFieldDefDO> getFormFieldDefPage(FormFieldDefPageReqVO reqVO);

    /** 获取启用中的全部字段定义（设计器左侧字段池用）. */
    List<FormFieldDefDO> getEnabledList();

    /** 按 id 批量取，返回 id->DO 映射. */
    Map<Long, FormFieldDefDO> getMap(Collection<Long> ids);

    /** 按 id 校验存在并返回；不存在抛异常. */
    FormFieldDefDO validateExists(Long id);

}
