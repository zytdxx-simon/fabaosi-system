<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="80px">
      <el-form-item label="人员姓名" prop="residentName">
        <el-input v-model="queryParams.residentName" class="!w-240px" clearable placeholder="请输入人员姓名" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="性别" prop="gender">
        <el-select v-model="queryParams.gender" class="!w-240px" clearable placeholder="请选择性别">
          <el-option label="男" value="MAN" />
          <el-option label="女" value="WOMAN" />
        </el-select>
      </el-form-item>
      <el-form-item label="来源" prop="sourceType">
        <el-select v-model="queryParams.sourceType" class="!w-240px" clearable placeholder="请选择来源">
          <el-option label="直接登记" value="MANUAL" />
          <el-option label="网络申请" value="ACTIVITY" />
          <el-option label="住宿申请" value="ACCOMMODATION" />
        </el-select>
      </el-form-item>
      <el-form-item label="床位描述" prop="bedDescKeyword">
        <el-input v-model="queryParams.bedDescKeyword" class="!w-240px" clearable placeholder="例如 西一楼（从全路径中搜索）" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="人员类别" prop="category">
        <el-select v-model="queryParams.category" class="!w-240px" clearable placeholder="请选择人员类别">
          <el-option
            v-for="dict in categoryDicts"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
        <el-button type="success" @click="handleExport" :loading="exportLoading"><Icon class="mr-5px" icon="ep:download" /> 导出</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true" border ref="tableRef">
      <el-table-column label="编号" align="center" prop="id" width="80" />
      <el-table-column label="人员" align="center" prop="residentName" width="120" resizable />
      <el-table-column label="来源" align="center" prop="sourceType" width="100" resizable>
        <template #default="scope">
          <el-tag :type="scope.row.sourceType === 'MANUAL' ? 'info' : 'success'">
            {{ scope.row.sourceType === 'MANUAL' ? '直接登记' : '网络申请' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="床位" align="center" prop="bedDesc" width="250" resizable />
      <el-table-column label="入住时间" align="center" width="180" resizable>
        <template #default="{ row }">
          {{ formatDateTime(row.checkInTime) }}
        </template>
      </el-table-column>
      <el-table-column label="退房时间" align="center" width="180" resizable>
        <template #default="{ row }">
          {{ row.checkOutTime ? formatDateTime(row.checkOutTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100" resizable>
        <template #default="scope">
          <el-tag v-if="scope.row.status === OCCUPANCY_STATUS.ACTIVE" type="success">在住</el-tag>
          <el-tag v-else-if="scope.row.status === OCCUPANCY_STATUS.TEMPORARY_LEAVE" type="warning">暂时离寺</el-tag>
          <el-tag v-else type="info">已退</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" width="200" resizable />
      <el-table-column label="操作" align="center" width="220" fixed="right">
        <template #default="{ row }">
          <el-button 
            v-if="row.sourceType === 'MANUAL' && (row.status === OCCUPANCY_STATUS.ACTIVE || row.status === OCCUPANCY_STATUS.TEMPORARY_LEAVE)" 
            type="primary" 
            link 
            size="small"
            @click="handleEditResident(row)"
          >
            修改
          </el-button>
          <el-button 
            v-if="row.status === OCCUPANCY_STATUS.ACTIVE" 
            type="warning" 
            link 
            size="small"
            @click="handleTemporaryLeave(row)"
          >
            暂时离寺
          </el-button>
          <el-button 
            v-if="row.status === OCCUPANCY_STATUS.ACTIVE" 
            type="success" 
            link 
            size="small"
            @click="handleSwapBed(row)"
          >
            调换床位
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <!-- 修改直接登记人员弹窗 -->
  <el-dialog v-model="editResidentVisible" title="修改住宿人员信息" width="800px" :close-on-click-modal="false">
    <el-form ref="editResidentFormRef" :model="editResidentForm" :rules="editResidentRules" label-width="120px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="editResidentForm.name" placeholder="请输入姓名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="editResidentForm.gender" placeholder="请选择性别" disabled style="width: 100%">
              <el-option label="男" value="MAN" />
              <el-option label="女" value="WOMAN" />
              <el-option label="不限" value="NOLIMIT" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="editResidentForm.idCard" placeholder="请输入身份证号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="editResidentForm.phone" placeholder="请输入手机号" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="民族" prop="nation">
            <el-select v-model="editResidentForm.nation" placeholder="请选择民族" filterable style="width: 100%">
              <el-option label="汉族" value="汉族" />
              <el-option label="蒙古族" value="蒙古族" />
              <el-option label="回族" value="回族" />
              <el-option label="藏族" value="藏族" />
              <el-option label="维吾尔族" value="维吾尔族" />
              <el-option label="苗族" value="苗族" />
              <el-option label="彝族" value="彝族" />
              <el-option label="壮族" value="壮族" />
              <el-option label="布依族" value="布依族" />
              <el-option label="朝鲜族" value="朝鲜族" />
              <el-option label="满族" value="满族" />
              <el-option label="侗族" value="侗族" />
              <el-option label="瑶族" value="瑶族" />
              <el-option label="白族" value="白族" />
              <el-option label="土家族" value="土家族" />
              <el-option label="哈尼族" value="哈尼族" />
              <el-option label="哈萨克族" value="哈萨克族" />
              <el-option label="傣族" value="傣族" />
              <el-option label="黎族" value="黎族" />
              <el-option label="傈僳族" value="傈僳族" />
              <el-option label="佤族" value="佤族" />
              <el-option label="畲族" value="畲族" />
              <el-option label="高山族" value="高山族" />
              <el-option label="拉祜族" value="拉祜族" />
              <el-option label="水族" value="水族" />
              <el-option label="东乡族" value="东乡族" />
              <el-option label="纳西族" value="纳西族" />
              <el-option label="景颇族" value="景颇族" />
              <el-option label="柯尔克孜族" value="柯尔克孜族" />
              <el-option label="土族" value="土族" />
              <el-option label="达斡尔族" value="达斡尔族" />
              <el-option label="仫佬族" value="仫佬族" />
              <el-option label="羌族" value="羌族" />
              <el-option label="布朗族" value="布朗族" />
              <el-option label="撒拉族" value="撒拉族" />
              <el-option label="毛难族" value="毛难族" />
              <el-option label="仡佬族" value="仡佬族" />
              <el-option label="锡伯族" value="锡伯族" />
              <el-option label="阿昌族" value="阿昌族" />
              <el-option label="普米族" value="普米族" />
              <el-option label="塔吉克族" value="塔吉克族" />
              <el-option label="怒族" value="怒族" />
              <el-option label="乌孜别克族" value="乌孜别克族" />
              <el-option label="俄罗斯族" value="俄罗斯族" />
              <el-option label="鄂温克族" value="鄂温克族" />
              <el-option label="德昂族" value="德昂族" />
              <el-option label="保安族" value="保安族" />
              <el-option label="裕固族" value="裕固族" />
              <el-option label="京族" value="京族" />
              <el-option label="塔塔尔族" value="塔塔尔族" />
              <el-option label="独龙族" value="独龙族" />
              <el-option label="鄂伦春族" value="鄂伦春族" />
              <el-option label="赫哲族" value="赫哲族" />
              <el-option label="门巴族" value="门巴族" />
              <el-option label="珞巴族" value="珞巴族" />
              <el-option label="基诺族" value="基诺族" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="出生日期" prop="birthDate">
            <el-date-picker
              v-model="editResidentForm.birthDate"
              type="date"
              placeholder="选择出生日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="登记日期" prop="registerDate">
            <el-date-picker
              v-model="editResidentForm.registerDate"
              type="date"
              placeholder="选择登记日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分类" prop="category">
            <el-select v-model="editResidentForm.category" placeholder="请选择分类" style="width: 100%">
              <el-option label="法师" value="fashi" />
              <el-option label="居士" value="jushi" />
              <el-option label="义工" value="yigong" />
              <el-option label="访客" value="fangke" />
              <el-option label="其他" value="qita" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="地址" prop="address">
        <el-input v-model="editResidentForm.address" placeholder="请输入地址" type="textarea" :rows="2" />
      </el-form-item>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="身份证有效期限" prop="idCardValidity">
            <el-input v-model="editResidentForm.idCardValidity" placeholder="例：2020.01.01-2030.01.01" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="收缴火种" prop="fireSeedCollection">
            <el-select v-model="editResidentForm.fireSeedCollection" placeholder="请选择" style="width: 100%">
              <el-option label="有" value="有" />
              <el-option label="无" value="无" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="备注" prop="remark">
        <el-input v-model="editResidentForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editResidentVisible = false">取消</el-button>
      <el-button type="primary" @click="handleUpdateResident">确定</el-button>
    </template>
  </el-dialog>

  <!-- 暂时离寺确认弹窗 -->
  <el-dialog v-model="temporaryLeaveVisible" title="暂时离寺确认" width="500px" :close-on-click-modal="false">
    <div style="padding: 20px;">
      <p style="font-size: 16px; margin-bottom: 16px;">确认将该人员标记为“暂时离寺”状态吗?</p>
      <p style="color: #909399; font-size: 14px;">标记后,该人员将从在住统计中移出,计入“暂时离寺”人数。</p>
    </div>
    <template #footer>
      <el-button @click="temporaryLeaveVisible = false">取消</el-button>
      <el-button type="warning" @click="confirmTemporaryLeave">确认离寺</el-button>
    </template>
  </el-dialog>

  <!-- 调换床位弹窗 -->
  <el-dialog v-model="swapDialogVisible" title="调换床位" width="800px" :close-on-click-modal="false">
    <div style="margin-bottom: 12px; color: #606266;">
      <span>当前住户：<strong>{{ swapCurrentResidentName }}</strong></span>
      <span style="margin-left: 20px;">当前床位：<strong>{{ swapCurrentBedDesc }}</strong></span>
    </div>
    <el-table :data="swapBedList" v-loading="swapLoading" max-height="400" border>
      <el-table-column label="选择" width="60" align="center">
        <template #default="{ row }">
          <el-checkbox 
            :model-value="swapSelectedBed && swapSelectedBed.bedId === row.bedId" 
            @change="(val: boolean) => handleSwapCheck(row, val)" 
          />
        </template>
      </el-table-column>
      <el-table-column label="床位路径" prop="bedDesc" min-width="280" show-overflow-tooltip />
      <el-table-column label="状态" prop="statusName" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.statusName === '空闲' ? 'success' : 'warning'" size="small">{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前住户" width="120" align="center">
        <template #default="{ row }">
          {{ row.residentName || '-' }}
        </template>
      </el-table-column>
    </el-table>
    <div v-if="swapSelectedBed" style="margin-top: 12px; padding: 10px; background: #f0f9ff; border-radius: 4px; color: #303133;">
      <template v-if="swapSelectedBed.statusName === '空闲'">
        将 <strong>{{ swapCurrentResidentName }}</strong> 调换到空闲床位 <strong>{{ swapSelectedBed.bedDesc }}</strong>
      </template>
      <template v-else>
        将 <strong>{{ swapCurrentResidentName }}</strong> 与 <strong>{{ swapSelectedBed.residentName }}</strong> 互换床位
      </template>
    </div>
    <template #footer>
      <el-button @click="swapDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="confirmSwapBed" :disabled="!swapSelectedBed">确认调换</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { BedOccupancyApi, BedOccupancyVO } from '@/api/fabaosi/accommodation/occupancy'
import { ResidentApi } from '@/api/fabaosi/accommodation/resident'
import { BedApi } from '@/api/fabaosi/accommodation/bed'
import download from '@/utils/download'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'FabaosiOccupancyHistory' })

// 入住记录状态枚举
const OCCUPANCY_STATUS = {
  ACTIVE: 0,        // 在住
  CHECKED_OUT: 1,   // 已退
  TEMPORARY_LEAVE: 2 // 暂时离寺
} as const

// 字典选项
const categoryDicts = getStrDictOptions(DICT_TYPE.FABAOSI_RESIDENT_CATEGORY)

const loading = ref(true)
const exportLoading = ref(false)
const list = ref<BedOccupancyVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const tableRef = ref()

// 编辑弹窗相关
const editResidentVisible = ref(false)
const editResidentFormRef = ref()
const editResidentForm = ref<any>({})
const editResidentRules = {
  name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  gender: [{ required: true, message: '性别不能为空', trigger: 'change' }]
}
const currentEditOccupancy = ref<BedOccupancyVO | null>(null)
const currentBedGender = ref<string>('') // 当前床位的性别要求

// 暂时离寺弹窗相关
const temporaryLeaveVisible = ref(false)
const currentLeaveOccupancy = ref<BedOccupancyVO | null>(null)

// 调换床位弹窗相关
const swapDialogVisible = ref(false)
const swapLoading = ref(false)
const swapBedList = ref<any[]>([])
const swapSelectedBed = ref<any>(null)
const swapCurrentResidentName = ref('')
const swapCurrentBedDesc = ref('')
const swapCurrentOccupancyId = ref<number>(0)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  bedDescKeyword: undefined as string | undefined,
  residentName: undefined as string | undefined,
  gender: undefined as string | undefined,
  sourceType: undefined as string | undefined,
  category: undefined as string | undefined
})

const getList = async () => {
  loading.value = true
  try {
    const data = await BedOccupancyApi.getPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

// 格式化日期时间
const formatDateTime = (dateTime: any) => {
  if (!dateTime) return '-'
  // 如果是时间戳（数字），转换为日期字符串
  if (typeof dateTime === 'number') {
    const date = new Date(dateTime)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  // 如果是字符串格式的时间（如 2024-01-15T10:30:00 或 2024-01-15 10:30:00）
  if (typeof dateTime === 'string') {
    // 如果已经是格式化好的时间字符串，直接返回
    if (dateTime.match(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/)) {
      return dateTime
    }
    // 如果是 ISO 格式（包含 T），转换为本地时间格式
    if (dateTime.includes('T')) {
      const date = new Date(dateTime)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    }
    // 其他字符串格式直接返回
    return dateTime
  }
  // 如果是 Date 对象
  if (dateTime instanceof Date) {
    const year = dateTime.getFullYear()
    const month = String(dateTime.getMonth() + 1).padStart(2, '0')
    const day = String(dateTime.getDate()).padStart(2, '0')
    const hours = String(dateTime.getHours()).padStart(2, '0')
    const minutes = String(dateTime.getMinutes()).padStart(2, '0')
    const seconds = String(dateTime.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  return String(dateTime)
}

// 导出Excel
const handleExport = async () => {
  exportLoading.value = true
  try {
    const data = await BedOccupancyApi.export(queryParams)
    download.excel(data, '入住历史.xlsx')
  } catch (error) {
    console.error('导出失败:', error)
  } finally {
    exportLoading.value = false
  }
}

// 修改直接登记的人员信息
const handleEditResident = async (row: BedOccupancyVO) => {
  if (!row.residentId) {
    ElMessage.error('人员信息不存在')
    return
  }
  
  // 保存当前编辑的入住记录
  currentEditOccupancy.value = row
  
  // 获取床位信息，确认床位的性别要求
  if (row.bedId) {
    try {
      const bedData = await BedApi.get(row.bedId)
      currentBedGender.value = bedData.gender || 'NOLIMIT'
    } catch (error) {
      console.error('获取床位信息失败:', error)
    }
  }
  
  // 获取人员详细信息
  try {
    const residentData = await ResidentApi.get(row.residentId)
    editResidentForm.value = {
      id: residentData.id,
      name: residentData.name,
      gender: residentData.gender,
      idCard: residentData.idCard,
      phone: residentData.phone,
      nation: residentData.nation,
      birthDate: residentData.birthDate,
      registerDate: residentData.registerDate,
      category: residentData.category,
      address: residentData.address,
      idCardValidity: residentData.idCardValidity,
      fireSeedCollection: residentData.fireSeedCollection,
      remark: residentData.remark
    }
    editResidentVisible.value = true
  } catch (error) {
    console.error('获取人员信息失败:', error)
    ElMessage.error('获取人员信息失败')
  }
}

// 提交修改
const handleUpdateResident = async () => {
  if (!editResidentFormRef.value) return
  
  await editResidentFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    
    // 检查性别是否符合床位要求
    const formGender = editResidentForm.value.gender
    if (currentBedGender.value && currentBedGender.value !== 'NOLIMIT') {
      if (formGender !== currentBedGender.value) {
        ElMessage.error(`该床位性别要求为${currentBedGender.value === 'MAN' ? '男' : '女'}，不能修改为其他性别`)
        return
      }
    }
    
    try {
      await ResidentApi.update(editResidentForm.value)
      ElMessage.success('修改成功')
      editResidentVisible.value = false
      // 刷新列表
      await getList()
    } catch (error) {
      console.error('修改失败:', error)
      ElMessage.error('修改失败')
    }
  })
}

// 暂时离寺
const handleTemporaryLeave = async (row: BedOccupancyVO) => {
  currentLeaveOccupancy.value = row
  temporaryLeaveVisible.value = true
}

// 确认暂时离寺
const confirmTemporaryLeave = async () => {
  if (!currentLeaveOccupancy.value) return
  
  try {
    // 调用后端API将状态改为暂时离寺
    await BedOccupancyApi.temporaryLeave(currentLeaveOccupancy.value.id!)
    ElMessage.success('已标记为暂时离寺')
    temporaryLeaveVisible.value = false
    // 刷新列表
    await getList()
  } catch (error) {
    console.error('标记暂时离寺失败:', error)
    ElMessage.error('操作失败')
  }
}

// ========== 调换床位 ==========
const handleSwapBed = async (row: BedOccupancyVO) => {
  swapCurrentOccupancyId.value = row.id!
  swapCurrentResidentName.value = row.residentName || ''
  swapCurrentBedDesc.value = row.bedDesc || ''
  swapSelectedBed.value = null
  swapDialogVisible.value = true
  
  // 加载可调换的床位列表
  swapLoading.value = true
  try {
    swapBedList.value = await BedOccupancyApi.getSwapAvailableBeds(row.id!)
  } catch (e) {
    console.error('加载可调换床位失败:', e)
    swapBedList.value = []
  } finally {
    swapLoading.value = false
  }
}

const handleSwapCheck = (row: any, checked: boolean) => {
  if (checked) {
    swapSelectedBed.value = row
  } else {
    swapSelectedBed.value = null
  }
}

const confirmSwapBed = async () => {
  if (!swapSelectedBed.value) return
  
  // 如果是互换，需要确认
  if (swapSelectedBed.value.statusName !== '空闲' && swapSelectedBed.value.residentName) {
    try {
      await ElMessageBox.confirm(
        `确认将 ${swapCurrentResidentName.value} 与 ${swapSelectedBed.value.residentName} 互换床位吗？`,
        '互换确认',
        { confirmButtonText: '确认互换', cancelButtonText: '取消', type: 'warning' }
      )
    } catch {
      return // 用户取消
    }
  }
  
  try {
    await BedOccupancyApi.swapBed(swapCurrentOccupancyId.value, swapSelectedBed.value.bedId)
    ElMessage.success('调换床位成功')
    swapDialogVisible.value = false
    await getList()
  } catch (e) {
    console.error('调换床位失败:', e)
  }
}

onMounted(() => {
  getList()
})
</script>
