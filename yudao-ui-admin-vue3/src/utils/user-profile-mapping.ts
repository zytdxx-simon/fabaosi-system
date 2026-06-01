/**
 * 用户注册信息与表单字段的统一映射配置
 *
 * 在填写各种表单（活动报名、住宿申请、义工报名等）时，
 * 根据此映射配置，自动从用户注册信息中读取对应值填充到表单字段中。
 *
 * 映射关系：
 * - userProfileKey: 用户注册信息中的字段名
 * - formFieldCodes: 表单中可能使用的字段编码（支持多种命名方式）
 */

/** 用户注册信息字段编码 → 表单字段编码列表 的映射 */
export const USER_PROFILE_FIELD_MAPPING: Record<string, string[]> = {
  // 手机号
  mobile: ['mobile', 'phone', 'tel', '手机号', '手机', 'shouji'],
  // 姓名
  name: ['name', '姓名', 'xingming', 'realName', 'realname', 'userName', 'username'],
  // 性别
  sex: ['sex', 'gender', '性别', 'xingbie'],
  // 出生年月日
  birthday: ['birthday', '出生年月日', '生日', 'birthDate', 'birthdate', 'birth_date', 'csrq'],
  // 文化程度
  education: ['education', '文化程度', '学历', 'xueli', 'wenhuachengdu', 'degree'],
  // 地址
  address: ['address', '地址', 'dizhi', 'addr', 'homeAddress', 'home_address', '住址']
}

/**
 * 根据表单字段编码，查找对应的用户注册信息值
 *
 * @param fieldCode 表单字段编码
 * @param userProfile 用户注册信息对象
 * @returns 匹配到的用户信息值，未匹配返回 undefined
 */
export const getUserProfileValue = (
  fieldCode: string,
  userProfile: Record<string, any>
): string | undefined => {
  if (!fieldCode || !userProfile) return undefined

  const lowerFieldCode = fieldCode.toLowerCase()

  for (const [profileKey, formFieldCodes] of Object.entries(USER_PROFILE_FIELD_MAPPING)) {
    // 精确匹配（不区分大小写）
    const matched = formFieldCodes.some(
      (code) => code.toLowerCase() === lowerFieldCode
    )
    if (matched) {
      const value = userProfile[profileKey]
      if (value !== undefined && value !== null && value !== '') {
        // 性别字段特殊处理：将 male/female 转换为 男/女
        if (profileKey === 'sex') {
          if (value === 'male') return '男'
          if (value === 'female') return '女'
        }
        return String(value)
      }
      return undefined
    }
  }

  return undefined
}

/**
 * 自动填充表单字段：遍历表单字段，从用户注册信息中匹配并填充
 *
 * @param fields 表单字段列表
 * @param userProfile 用户注册信息对象
 * @param formData 表单数据对象（将被直接修改）
 * @param fieldKeyPrefix 字段key前缀，默认 'field_'
 */
export const autoFillFormFields = (
  fields: Array<{ fieldCode: string; widgetType?: string; defaultValue?: string }>,
  userProfile: Record<string, any> | null,
  formData: Record<string, any>,
  fieldKeyPrefix: string = 'field_'
): void => {
  if (!userProfile || !fields) return

  for (const field of fields) {
    const fieldKey = fieldKeyPrefix + field.fieldCode
    const value = getUserProfileValue(field.fieldCode, userProfile)
    if (value !== undefined) {
      formData[fieldKey] = value
    } else if (field.widgetType === 'CHECKBOX') {
      // 多选框默认为空数组
      if (formData[fieldKey] === undefined) {
        formData[fieldKey] = []
      }
    } else if (field.defaultValue) {
      // 使用字段默认值
      if (formData[fieldKey] === undefined) {
        formData[fieldKey] = field.defaultValue
      }
    } else {
      if (formData[fieldKey] === undefined) {
        formData[fieldKey] = ''
      }
    }
  }
}
