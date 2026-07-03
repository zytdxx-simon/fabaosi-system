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
        <el-button type="primary" @click="openCheckInDialog">登记入住</el-button>
        <el-button type="primary" @click="openReservation">房间预定</el-button>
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
          <el-tag v-else-if="scope.row.status === OCCUPANCY_STATUS.RESERVED" type="primary">已预订</el-tag>
          <el-tag v-else type="info">已退</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" width="200" resizable />
      <el-table-column label="操作" align="center" width="300" fixed="right">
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
            @click="handleCheckOut(row)"
          >
            退房
          </el-button>
          <el-button 
            v-if="row.status === OCCUPANCY_STATUS.ACTIVE" 
            type="warning" 
            link 
            size="small"
            @click="handleTemporaryLeave(row)"
          >
            暂离
          </el-button>
          <el-button 
            v-if="row.status === OCCUPANCY_STATUS.ACTIVE" 
            type="success" 
            link 
            size="small"
            @click="handleSwapBed(row)"
          >
            调换
          </el-button>
          <el-button 
            v-if="row.status === OCCUPANCY_STATUS.RESERVED" 
            type="danger" 
            link 
            size="small"
            @click="handleCancelReservation(row)"
          >
            退订
          </el-button>
          <el-button 
            v-if="row.status === OCCUPANCY_STATUS.RESERVED" 
            type="primary" 
            link 
            size="small"
            @click="handleReservedCheckIn(row)"
          >
            入住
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
          <el-form-item label="籍贯" prop="nativePlace">
            <el-input v-model="editResidentForm.nativePlace" placeholder="请输入籍贯" />
          </el-form-item>
        </el-col>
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
      </el-row>
      
      <el-row :gutter="20">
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

  <!-- 房间预定弹窗 -->
  <el-dialog v-model="reservationDialogVisible" title="房间预定" width="900px" :close-on-click-modal="false">
    <el-form :model="reservationForm" label-width="120px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="预定开始时间" required>
            <el-date-picker
              v-model="reservationForm.startDate"
              type="datetime"
              placeholder="选择开始时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="预定结束时间" required>
            <el-date-picker
              v-model="reservationForm.endDate"
              type="datetime"
              placeholder="选择结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="性别" required>
            <el-select v-model="reservationForm.gender" placeholder="请选择性别" style="width: 100%" @change="loadAvailableBeds">
              <el-option label="男" value="MAN" />
              <el-option label="女" value="WOMAN" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="住户姓名">
            <el-input v-model="reservationForm.residentName" placeholder="选填" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="选择床位" required>
        <el-select 
          v-model="reservationForm.bedId" 
          placeholder="请先选择日期和性别" 
          style="width: 100%"
          :loading="availableBedsLoading"
          filterable
        >
          <el-option 
            v-for="bed in availableBeds" 
            :key="bed.bedId" 
            :label="bed.bedDesc + ' (' + bed.genderName + ')'" 
            :value="bed.bedId"
          />
        </el-select>
        <div v-if="reservationForm.startDate && reservationForm.endDate && reservationForm.gender" style="margin-top: 8px; color: #909399; font-size: 12px;">
          已筛选出 {{ availableBeds.length }} 个空闲床位
        </div>
      </el-form-item>
      
      <el-form-item label="备注">
        <el-input v-model="reservationForm.remark" type="textarea" :rows="3" placeholder="选填" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="reservationDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReservation" :disabled="!reservationForm.bedId">确认预定</el-button>
    </template>
  </el-dialog>

  <!-- 登记入住弹窗 -->
  <el-dialog v-model="checkInDialogVisible" title="办理入住" width="500px" :close-on-click-modal="false">
    <el-form ref="checkInFormRef" :model="checkInForm" :rules="checkInRules" label-width="120px">
      <el-form-item label="性别" prop="gender">
        <el-select 
          v-model="checkInForm.gender" 
          placeholder="请选择性别" 
          style="width: 100%"
          @change="handleGenderChange"
        >
          <el-option label="男" value="MAN" />
          <el-option label="女" value="WOMAN" />
        </el-select>
      </el-form-item>
      <el-form-item label="床位" prop="bedId">
        <el-select 
          v-model="checkInForm.bedId" 
          placeholder="请先选择性别" 
          style="width: 100%"
          :loading="availableBedsForCheckInLoading"
          filterable
          @change="handleBedChange"
        >
          <el-option 
            v-for="bed in availableBedsForCheckIn" 
            :key="bed.bedId" 
            :label="bed.bedDesc + ' (' + bed.genderName + ')'" 
            :value="bed.bedId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="住宿人员" prop="residentId">
        <div style="display: flex; gap: 8px; width: 100%">
          <el-select 
            v-model="checkInForm.residentId" 
            filterable 
            placeholder="请选择已预定人员" 
            style="flex: 1"
          >
            <el-option 
              v-for="r in reservedResidentList" 
              :key="r.id" 
              :label="r.name + (r.phone ? ' · ' + r.phone : '') + (r.bedDesc ? ' [' + r.bedDesc + ']' : '')" 
              :value="r.id" 
            />
          </el-select>
          <el-button type="primary" @click="openAddResidentForCheckIn">
            <Icon icon="ep:plus" /> 直接登记
          </el-button>
        </div>
      </el-form-item>
      <el-form-item label="入住时间" prop="checkInTime">
        <el-date-picker 
          v-model="checkInForm.checkInTime" 
          type="datetime" 
          placeholder="选择入住时间" 
          value-format="YYYY-MM-DD HH:mm:ss" 
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="预计离开时间" prop="expectedCheckOutTime">
        <el-date-picker 
          v-model="checkInForm.expectedCheckOutTime" 
          type="datetime" 
          placeholder="选择预计离开时间（选填）" 
          value-format="YYYY-MM-DD HH:mm:ss" 
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="checkInForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="checkInDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="confirmCheckIn" :disabled="!checkInForm.gender || !checkInForm.bedId || !checkInForm.residentId">入住</el-button>
    </template>
  </el-dialog>

  <!-- 新增住宿人员弹窗（登记入住用） -->
  <el-dialog v-model="addResidentForCheckInVisible" title="直接登记住宿人员" width="800px" :close-on-click-modal="false">
    <el-form ref="addResidentForCheckInFormRef" :model="addResidentForCheckInForm" :rules="addResidentRules" label-width="120px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="addResidentForCheckInForm.name" placeholder="请输入姓名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="addResidentForCheckInForm.gender" placeholder="请选择性别" style="width: 100%" disabled>
              <el-option label="男" value="MAN" />
              <el-option label="女" value="WOMAN" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="addResidentForCheckInForm.idCard" placeholder="请输入身份证号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="addResidentForCheckInForm.phone" placeholder="请输入手机号" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="民族" prop="nation">
            <el-input v-model="addResidentForCheckInForm.nation" placeholder="请输入民族" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="籍贯" prop="nativePlace">
            <el-input v-model="addResidentForCheckInForm.nativePlace" placeholder="请输入籍贯" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="出生日期" prop="birthDate">
            <el-date-picker 
              v-model="addResidentForCheckInForm.birthDate" 
              type="date" 
              placeholder="选择出生日期" 
              value-format="YYYY-MM-DD" 
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="人员类别" prop="category">
            <el-select v-model="addResidentForCheckInForm.category" placeholder="请选择人员类别" style="width: 100%">
              <el-option
                v-for="dict in categoryDicts"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="地址" prop="address">
        <el-input v-model="addResidentForCheckInForm.address" placeholder="请输入地址" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="addResidentForCheckInForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="addResidentForCheckInVisible = false">取消</el-button>
      <el-button type="primary" @click="handleAddResidentForCheckIn">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { BedOccupancyApi, BedOccupancyVO } from '@/api/fabaosi/accommodation/occupancy'
import { ResidentApi } from '@/api/fabaosi/accommodation/resident'
import { BedApi } from '@/api/fabaosi/accommodation/bed'
import { RoomBusinessApi } from '@/api/fabaosi/accommodation/roomBusiness'
import download from '@/utils/download'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import { ElMessage, ElMessageBox } from 'element-plus'

defineOptions({ name: 'FabaosiOccupancyHistory' })

// 入住记录状态枚举
const OCCUPANCY_STATUS = {
  ACTIVE: 0,        // 在住
  CHECKED_OUT: 1,   // 已退
  TEMPORARY_LEAVE: 2, // 暂时离寺
  RESERVED: 3       // 已预订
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

// 房间预定相关
const reservationDialogVisible = ref(false)
const availableBedsLoading = ref(false)
const availableBeds = ref<any[]>([])
const reservationForm = reactive({
  startDate: '',
  endDate: '',
  gender: 'MAN',
  bedId: undefined as number | undefined,
  residentName: '',
  remark: ''
})

// 登记入住相关
const checkInDialogVisible = ref(false)
const checkInFormRef = ref()
const availableBedsForCheckInLoading = ref(false)
const availableBedsForCheckIn = ref<any[]>([])
const reservedResidentList = ref<any[]>([])
const checkInForm = reactive({
  gender: '',
  bedId: undefined as number | undefined,
  residentId: undefined as number | undefined,
  checkInTime: '',
  expectedCheckOutTime: '',
  remark: ''
})
const checkInRules = {
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  bedId: [{ required: true, message: '请选择床位', trigger: 'change' }],
  residentId: [{ required: true, message: '请选择住宿人员', trigger: 'change' }],
  checkInTime: [{ required: true, message: '请选择入住时间', trigger: 'change' }]
}

// 新增住宿人员（登记入住用）
const addResidentForCheckInVisible = ref(false)
const addResidentForCheckInFormRef = ref()
const addResidentForCheckInForm = reactive({
  name: '',
  gender: 'MAN',
  idCard: '',
  phone: '',
  nation: '',
  nativePlace: '',
  birthDate: '',
  category: '居士',
  address: '',
  remark: ''
})
const addResidentRules = {
  name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  gender: [{ required: true, message: '性别不能为空', trigger: 'change' }]
}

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
      nativePlace: residentData.nativePlace,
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

// 退订操作
const handleCancelReservation = async (row: BedOccupancyVO) => {
  if (!row.bedId) {
    ElMessage.error('床位信息不存在')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确认要退订该房间吗？退订后房间将变为空闲状态。',
      '退订确认',
      { confirmButtonText: '确认退订', cancelButtonText: '取消', type: 'warning' }
    )
    
    await RoomBusinessApi.cancelReservation(row.bedId)
    ElMessage.success('退订成功')
    await getList()
  } catch (error: any) {
    // 用户取消确认不显示错误
    if (error !== 'cancel' && error?.toString() !== 'cancel') {
      console.error('退订失败:', error)
      ElMessage.error('退订失败')
    }
  }
}

// 已预订入住
const handleReservedCheckIn = async (row: BedOccupancyVO) => {
  if (!row.bedId) {
    ElMessage.error('床位信息不存在')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确认将该预订床位转为入住？',
      '入住确认',
      { confirmButtonText: '确认入住', cancelButtonText: '取消', type: 'info' }
    )
    
    await RoomBusinessApi.reservedCheckIn(row.bedId)
    ElMessage.success('入住成功')
    await getList()
  } catch (error: any) {
    if (error !== 'cancel' && error?.toString() !== 'cancel') {
      console.error('入住失败:', error)
      ElMessage.error('入住失败')
    }
  }
}

// 退房操作
const handleCheckOut = async (row: BedOccupancyVO) => {
  if (!row.bedId) {
    ElMessage.error('床位信息不存在')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确认办理退房？退房后床位状态变为"待打扫"',
      '退房确认',
      { confirmButtonText: '确认退房', cancelButtonText: '取消', type: 'warning' }
    )
    
    await RoomBusinessApi.checkOut(row.bedId)
    ElMessage.success('退房成功')
    await getList()
  } catch (error: any) {
    if (error !== 'cancel' && error?.toString() !== 'cancel') {
      console.error('退房失败:', error)
      ElMessage.error('退房失败')
    }
  }
}

// ========== 房间预定 ==========
// 打开预定弹窗
const openReservation = () => {
  reservationForm.startDate = ''
  reservationForm.endDate = ''
  reservationForm.gender = 'MAN'
  reservationForm.bedId = undefined
  reservationForm.residentName = ''
  reservationForm.remark = ''
  availableBeds.value = []
  reservationDialogVisible.value = true
}

// 加载空闲床位
const loadAvailableBeds = async () => {
  if (!reservationForm.startDate || !reservationForm.endDate || !reservationForm.gender) {
    availableBeds.value = []
    return
  }
  
  if (new Date(reservationForm.startDate) >= new Date(reservationForm.endDate)) {
    ElMessage.warning('开始时间必须早于结束时间')
    availableBeds.value = []
    return
  }
  
  availableBedsLoading.value = true
  try {
    const beds = await RoomBusinessApi.getAvailableBeds(
      reservationForm.startDate,
      reservationForm.endDate,
      reservationForm.gender
    )
    availableBeds.value = beds || []
    reservationForm.bedId = undefined
  } catch (e) {
    console.error('加载空闲床位失败', e)
    availableBeds.value = []
  } finally {
    availableBedsLoading.value = false
  }
}

// 提交预定
const submitReservation = async () => {
  if (!reservationForm.bedId) {
    ElMessage.warning('请选择床位')
    return
  }
  if (!reservationForm.startDate || !reservationForm.endDate) {
    ElMessage.warning('请选择预定时间')
    return
  }
  if (!reservationForm.gender) {
    ElMessage.warning('请选择性别')
    return
  }
  
  try {
    await RoomBusinessApi.reserveBed({
      bedId: reservationForm.bedId,
      startDate: reservationForm.startDate,
      endDate: reservationForm.endDate,
      residentName: reservationForm.residentName || undefined,
      residentGender: reservationForm.gender,
      remark: reservationForm.remark || undefined
    })
    ElMessage.success('预定成功')
    reservationDialogVisible.value = false
    await getList()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 监听日期变化，自动加载空闲床位
watch(() => [reservationForm.startDate, reservationForm.endDate, reservationForm.gender], () => {
  if (reservationForm.startDate && reservationForm.endDate && reservationForm.gender) {
    loadAvailableBeds()
  }
})

// ========== 登记入住 ==========
// 打开登记入住弹窗
const openCheckInDialog = async () => {
  // 重置表单
  checkInForm.gender = ''
  checkInForm.bedId = undefined
  checkInForm.residentId = undefined
  checkInForm.expectedCheckOutTime = ''
  checkInForm.remark = ''
  availableBedsForCheckIn.value = []
  reservedResidentList.value = []
  
  // 设置默认入住时间为当前时间
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  checkInForm.checkInTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  
  checkInDialogVisible.value = true
}

// 加载今天空闲床位
const loadAvailableBedsForCheckIn = async () => {
  availableBedsForCheckInLoading.value = true
  try {
    // 获取今天的日期范围
    const now = new Date()
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
    const tomorrow = new Date(today.getTime() + 24 * 60 * 60 * 1000)
    
    const startDate = formatDate(today)
    const endDate = formatDate(tomorrow)
    
    // 根据选择的性别筛选床位
    const beds = await RoomBusinessApi.getAvailableBeds(startDate, endDate, checkInForm.gender)
    availableBedsForCheckIn.value = beds || []
  } catch (e) {
    console.error('加载空闲床位失败', e)
    availableBedsForCheckIn.value = []
  } finally {
    availableBedsForCheckInLoading.value = false
  }
}

// 格式化日期
const formatDate = (date: Date): string => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day} 00:00:00`
}

// 性别选择变化
const handleGenderChange = async (gender: string) => {
  // 重置床位和住宿人员选择
  checkInForm.bedId = undefined
  checkInForm.residentId = undefined
  
  if (gender) {
    // 加载该性别的空闲床位
    await loadAvailableBedsForCheckIn()
    // 加载该性别的已预定人员
    await loadReservedResidentList()
  } else {
    availableBedsForCheckIn.value = []
    reservedResidentList.value = []
  }
}

// 床位选择变化
const handleBedChange = (bedId: number) => {
  const bed = availableBedsForCheckIn.value.find(b => b.bedId === bedId)
  if (bed) {
    // 根据床位性别设置住宿人员性别默认值
    addResidentForCheckInForm.gender = checkInForm.gender
  }
}

// 加载已预定人员列表（包括房间预定和住宿审核通过的）
const loadReservedResidentList = async () => {
  try {
    // 查询已预定的占用记录
    const occupancyData = await BedOccupancyApi.getPage({ 
      pageNo: 1, 
      pageSize: 200,
      status: 3 // RESERVED 状态
    })
    
    const reservedOccupancies = occupancyData.list || []
    
    // 获取住宿人员信息
    const residentData = await ResidentApi.getPage({ pageNo: 1, pageSize: 200 })
    const residents = residentData.list || []
    const residentMap = new Map<number, any>(residents.map((r: any) => [r.id, r]))
    
    // 构建已预定人员列表
    reservedResidentList.value = reservedOccupancies
      .filter((occ: any) => {
        const resident = residentMap.get(occ.residentId)
        return resident && resident.gender === checkInForm.gender
      })
      .map((occ: any) => {
        const resident = residentMap.get(occ.residentId)
        return {
          id: occ.residentId,
          name: resident?.name || '',
          phone: resident?.phone || '',
          bedDesc: occ.bedDesc || '',
          occupancyId: occ.id
        }
      })
  } catch (e) {
    console.error('加载已预定人员列表失败', e)
    reservedResidentList.value = []
  }
}

// 打开新增住宿人员弹窗（登记入住用）
const openAddResidentForCheckIn = () => {
  addResidentForCheckInForm.name = ''
  // 使用登记入住弹窗选择的性别，如果没有选择则默认MAN
  addResidentForCheckInForm.gender = checkInForm.gender || 'MAN'
  addResidentForCheckInForm.idCard = ''
  addResidentForCheckInForm.phone = ''
  addResidentForCheckInForm.nation = ''
  addResidentForCheckInForm.nativePlace = ''
  addResidentForCheckInForm.birthDate = ''
  addResidentForCheckInForm.category = '居士'
  addResidentForCheckInForm.address = ''
  addResidentForCheckInForm.remark = ''
  addResidentForCheckInVisible.value = true
}

// 处理新增住宿人员（登记入住用）
const handleAddResidentForCheckIn = async () => {
  if (!addResidentForCheckInFormRef.value) return
  
  try {
    await addResidentForCheckInFormRef.value.validate()
  } catch (e) {
    return
  }
  
  try {
    const result = await ResidentApi.create(addResidentForCheckInForm)
    ElMessage.success('添加成功')
    
    addResidentForCheckInVisible.value = false
    
    // 回显到入住弹窗的住宿人员字段
    const residentName = addResidentForCheckInForm.name
    const residentId = typeof result === 'number' ? result : (result as any)?.id
    
    checkInForm.residentId = residentId
    
    // 刷新已预定人员列表
    await loadReservedResidentList()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 确认入住
const confirmCheckIn = async () => {
  if (!checkInFormRef.value) return
  
  try {
    await checkInFormRef.value.validate()
  } catch (e) {
    return
  }
  
  try {
    // 判断入住时间是今天还是未来
    const checkInDate = new Date(checkInForm.checkInTime)
    const today = new Date()
    today.setHours(0, 0, 0, 0)
    const checkInDay = new Date(checkInDate)
    checkInDay.setHours(0, 0, 0, 0)
    
    if (checkInDay.getTime() > today.getTime()) {
      // 入住时间在今天之后，执行预定
      await ElMessageBox.confirm(
        '入住时间在今天之后，系统将预定此房间，确认继续？',
        '预定确认',
        { confirmButtonText: '确认预定', cancelButtonText: '取消', type: 'info' }
      )
      
      // 计算预定结束时间（如果没有设置预计离开时间，默认7天后）
      let endDate = checkInForm.expectedCheckOutTime
      if (!endDate) {
        const end = new Date(checkInDate.getTime() + 7 * 24 * 60 * 60 * 1000)
        endDate = `${end.getFullYear()}-${String(end.getMonth() + 1).padStart(2, '0')}-${String(end.getDate()).padStart(2, '0')} 00:00:00`
      }
      
      await RoomBusinessApi.reserveBed({
        bedId: checkInForm.bedId!,
        startDate: checkInForm.checkInTime,
        endDate: endDate,
        residentGender: 'MAN', // 默认值，实际应该从住宿人员获取
        remark: checkInForm.remark || undefined
      })
      ElMessage.success('预定成功')
    } else {
      // 入住时间是今天，直接入住
      await RoomBusinessApi.checkIn(checkInForm.bedId!, checkInForm.residentId!)
      ElMessage.success('入住成功')
    }
    
    checkInDialogVisible.value = false
    await getList()
  } catch (error: any) {
    if (error !== 'cancel' && error?.toString() !== 'cancel') {
      console.error('入住失败:', error)
      ElMessage.error('入住失败')
    }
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
