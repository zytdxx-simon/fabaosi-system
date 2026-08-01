package com.qinlan.module.fabaosi.service.form;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormFieldDO;

import javax.validation.Valid;
import java.util.List;

public interface FormService {

    Long createForm(@Valid FormSaveReqVO reqVO);

    void updateForm(@Valid FormSaveReqVO reqVO);

    void deleteForm(Long id);

    void deleteFormList(List<Long> ids);

    FormDO getForm(Long id);

    PageResult<FormDO> getFormPage(FormPageReqVO reqVO);

    /** 包含字段定义合并的详情，用于设计器/填写页/查看. */
    FormDetailRespVO getFormDetail(Long id);

    /** 根据表单类型获取表单详情，用于移动端住宿申请等场景. */
    FormDetailRespVO getFormDetailByType(String formType);

    /** 校验表单存在并启用，返回主表 + 字段配置. */
    FormDO validateUsableForm(Long id);

    /** 取该表单的字段配置列表（按 sort 排序）. */
    List<FormFieldDO> listFieldsByFormId(Long formId);

}
