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
  gender: ['sex', 'gender', '性别', 'xingbie'],
  // 出生年月日
  birthday: ['birthday', '出生年月日', '生日', 'birthDate', 'birthdate', 'birth_date', 'csrq'],
  // 文化程度
  education: ['education', '文化程度', '学历', 'xueli', 'wenhuachengdu', 'degree'],
  // 地址
  address: ['address', '地址', 'dizhi', 'addr', 'homeAddress', 'home_address', '住址'],
  // 法名（来自用户昵称）
  nickname: ['faming', '法名', 'dhammaname', 'dharma_name', 'nickname', 'nickName'],
  // 学佛经历
  buddhistExperience: [
    'xuefojingli', 
    '学佛经历', 
    'buddhistExperience', 
    'buddhist_experience', 
    'xuefojingyan',
    'xuefo',
    'buddhist',
    'fojingli',
    '修行经历',
    '修学经历'
  ]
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
  fields: Array<{ fieldCode: string; widgetType?: string; defaultValue?: string; optionSource?: string; optionItems?: string; optionDictType?: string }>,
  userProfile: Record<string, any> | null,
  formData: Record<string, any>,
  fieldKeyPrefix: string = 'field_'
): void => {
  if (!userProfile || !fields) return

  console.log('🔧 [autoFillFormFields] 开始自动填充表单字段')
  console.log('🔧 表单字段数量:', fields.length)
  console.log('🔧 用户信息:', JSON.stringify(userProfile, null, 2))

  for (const field of fields) {
    const fieldKey = fieldKeyPrefix + field.fieldCode
    const rawValue = getUserProfileValue(field.fieldCode, userProfile)

    console.log(`  📝 字段: ${field.fieldCode} (${field.label})`)
    console.log(`     widgetType: ${field.widgetType || 'N/A'}`)
    console.log(`     匹配到的用户值: ${rawValue !== undefined ? `"${rawValue}"` : '未匹配'}`)

    if (rawValue !== undefined) {
      // 对于RADIO/SELECT类型，尝试将中文值转换为对应的选项value
      if (field.widgetType === 'RADIO' || field.widgetType === 'SELECT') {
        const matchedOptionValue = findOptionValueByLabel(field, rawValue)
        if (matchedOptionValue !== undefined) {
          formData[fieldKey] = matchedOptionValue
          console.log(`     ✅ 已填充(选项匹配): ${fieldKey} = "${matchedOptionValue}"`)
        } else {
          // 无法匹配时直接使用原始值
          formData[fieldKey] = rawValue
          console.log(`     ⚠️ 已填充(原始值): ${fieldKey} = "${rawValue}" (选项匹配失败)`)
        }
      } else {
        formData[fieldKey] = rawValue
        console.log(`     ✅ 已填充: ${fieldKey} = "${rawValue}"`)
      }
    } else if (field.widgetType === 'CHECKBOX') {
      // 多选框默认为空数组
      if (formData[fieldKey] === undefined) {
        formData[fieldKey] = []
        console.log(`     ⚪ 初始化为空数组`)
      }
    } else if (field.defaultValue) {
      // 使用字段默认值
      if (formData[fieldKey] === undefined) {
        formData[fieldKey] = field.defaultValue
        console.log(`     ⚪ 使用默认值: ${fieldKey} = "${field.defaultValue}"`)
      }
    } else {
      if (formData[fieldKey] === undefined) {
        formData[fieldKey] = ''
        console.log(`     ⚪ 初始化为空字符串`)
      }
    }
  }

  console.log('🔧 [autoFillFormFields] 自动填充完成')
  console.log('🔧 最终formData:', JSON.stringify(formData, null, 2))
}

/**
 * 在RADIO/SELECT字段的选项列表中，通过label匹配对应的value
 * 例如：用户档案性别="男"，字段选项为 [{label:"男",value:"1"},{label:"女",value:"2"}] → 返回"1"
 * 同时也支持：
 *   1. value 直接匹配（rawValue 本身就是选项 value）
 *   2. 性别等常见枚举值的语义映射（male ↔ man，female ↔ woman）
 */
const findOptionValueByLabel = (
  field: { optionSource?: string; optionItems?: string; optionDictType?: string },
  label: string
): string | undefined => {
  // 只有MANUAL选项源可以本地解析
  if (field.optionSource === 'MANUAL' && field.optionItems) {
    try {
      const options = JSON.parse(field.optionItems)
      const strLabel = String(label).trim()
      const lowerLabel = strLabel.toLowerCase()

      // 1. 先尝试 value 直接匹配（精确 / 字符串相等）
      for (const opt of options) {
        if (opt.value === label || String(opt.value) === strLabel) {
          return opt.value
        }
      }

      // 2. value 大小写不敏感匹配
      for (const opt of options) {
        if (String(opt.value).toLowerCase() === lowerLabel) {
          return opt.value
        }
      }

      // 3. 性别等常见枚举值的语义映射
      const semanticMap: Record<string, string[]> = {
        // 男
        male: ['man', 'm', '1', '男'],
        man: ['male', 'm', '1', '男'],
        // 女
        female: ['woman', 'f', '0', '2', '女'],
        woman: ['female', 'f', '0', '2', '女']
      }
      if (semanticMap[lowerLabel]) {
        for (const opt of options) {
          const optValLower = String(opt.value).toLowerCase()
          if (semanticMap[lowerLabel].includes(optValLower)) {
            return opt.value
          }
        }
      }

      // 4. label 精确匹配
      for (const opt of options) {
        if (opt.label === label || String(opt.label).trim() === strLabel) {
          return opt.value
        }
      }

      // 5. label 大小写不敏感匹配
      for (const opt of options) {
        if (String(opt.label).toLowerCase().trim() === lowerLabel) {
          return opt.value
        }
      }
    } catch {
      // ignore parse errors
    }
  }
  return undefined
}
