<template>
  <ContentWrap>
    <!-- 筛选栏 -->
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="80px">
      <el-form-item label="订单状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-200px" clearable placeholder="全部">
          <el-option label="已预定" value="RESERVED" />
          <el-option label="已入住" value="CHECKED_IN" />
          <el-option label="已退房" value="CHECKED_OUT" />
          <el-option label="已退订" value="CANCELLED" />
          <el-option label="已作废" value="VOIDED" />
        </el-select>
      </el-form-item>
      <el-form-item label="入住人" prop="residentName">
        <el-input v-model="queryParams.residentName" class="!w-180px" clearable placeholder="请输入姓名" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="入住日期" prop="checkInDate">
        <el-date-picker
          v-model="queryParams.checkInDate"
          type="daterange"
          class="!w-240px"
          start-placeholder="开始"
          end-placeholder="结束"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
        />
      </el-form-item>
      <el-form-item label="创建日期" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
          type="daterange"
          class="!w-240px"
          start-placeholder="开始"
          end-placeholder="结束"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
        />
      </el-form-item>
      <el-form-item label="房间" prop="bedDescKeyword">
        <el-input v-model="queryParams.bedDescKeyword" class="!w-240px" clearable placeholder="搜索房间全路径，如：A栋/101" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
        <!-- <el-button type="success" @click="handleExport" :loading="exportLoading"><Icon class="mr-5px" icon="ep:download" /> 导出</el-button> -->
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <div style="display: flex; gap: 10px; margin-bottom: 10px;">
      <el-button type="primary" @click="openReservationDialog"><Icon class="mr-5px" icon="ep:plus" /> 新增预定</el-button>
      <el-button type="success" @click="openDirectCheckInDialog"><Icon class="mr-5px" icon="ep:check" /> 直接入住</el-button>
      <el-button type="warning" @click="openReservationStatusDialog"><Icon class="mr-5px" icon="ep:calendar" /> 预订情况</el-button>
      <!-- <el-button type="info" @click="handleBatchExport" :loading="exportLoading"><Icon class="mr-5px" icon="ep:download" /> 批量导出</el-button> -->
      <el-button type="primary" @click="openBatchImportDialog"><Icon class="mr-5px" icon="ep:upload" /> 批量导入</el-button>
    </div>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true" border ref="tableRef">
      <el-table-column label="订单号" align="center" prop="orderNo" width="60" />
      <el-table-column label="入住人姓名" align="center" prop="residentName" width="120" resizable>
        <template #default="{ row }">
          <span>{{ row.residentName }}</span>
          <el-tag v-if="row.occupancyStatus === 2" size="small" type="warning" style="margin-left: 4px; font-size: 10px; padding: 0 4px; line-height: 16px; height: 16px; vertical-align: baseline;">暂离</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="联系电话" align="center" prop="phone" width="130" resizable>
        <template #default="{ row }">
          {{ row.phone || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="房间" align="center" prop="bedDesc" width="250" resizable show-overflow-tooltip />
      <el-table-column label="入住日期" align="center" width="110">
        <template #default="{ row }">
          {{ row.checkInDate ? formatDate(row.checkInDate) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="预计离开" align="center" width="110">
        <template #default="{ row }">
          {{ row.expectedCheckOutDate ? formatDate(row.expectedCheckOutDate) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" width="110">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)">{{ row.statusName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="实际退房" align="center" width="110">
        <template #default="{ row }">
          {{ row.actualCheckOutDate ? formatDate(row.actualCheckOutDate) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" width="180" resizable show-overflow-tooltip />
      <el-table-column label="操作" align="center" width="280" fixed="right">
        <template #default="{ row }">
          <!-- 已预定 -->
          <template v-if="row.status === 'RESERVED' || row.status === 'PENDING'">
            <el-button type="success" link size="small" @click="handleConfirmCheckIn(row)">入住</el-button>
            <el-button type="danger" link size="small" @click="handleCancelOrder(row)">退订</el-button>
            <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="info" link size="small" @click="openDetailDialog(row)">详情</el-button>
          </template>
          <!-- 已入住 -->
          <template v-else-if="row.status === 'CHECKED_IN'">
            <el-button type="warning" link size="small" @click="handleCheckOut(row)">退房</el-button>
            <el-button v-if="row.occupancyStatus !== 2" type="info" link size="small" @click="handleTemporaryLeave(row)">暂时离寺</el-button>
            <el-button v-else type="success" link size="small" @click="handleReturnFromLeave(row)">返回寺庙</el-button>
            <el-button type="primary" link size="small" @click="handleSwapBed(row)">调换</el-button>
            <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="info" link size="small" @click="openDetailDialog(row)">详情</el-button>
          </template>
          <!-- 已退房 -->
          <template v-else-if="row.status === 'CHECKED_OUT'">
            <el-button v-if="row.bedStatus === 'DIRTY'" type="success" link size="small" @click="handleMarkCleaned(row)">标记已打扫</el-button>
            <el-button type="info" link size="small" @click="openDetailDialog(row)">详情</el-button>
            <el-button v-if="row.bedStatus === 'DIRTY'" type="primary" link size="small" @click="openEditDialog(row)">编辑备注</el-button>
            <el-button type="danger" link size="small" @click="handleDeleteOrder(row)">删除</el-button>
          </template>
          <!-- 已退订 / 已作废 -->
          <template v-else>
            <el-button type="info" link size="small" @click="openDetailDialog(row)">详情</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <Pagination v-model:limit="queryParams.pageSize" v-model:page="queryParams.pageNo" :total="total" @pagination="getList" />
  </ContentWrap>

  <!-- 新增预定弹窗 -->
  <el-dialog v-model="reservationVisible" title="新增预定" width="750px" :close-on-click-modal="false">
    <el-form :model="reservationForm" label-width="120px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="入住日期" required>
            <el-date-picker v-model="reservationForm.checkInDate" type="datetime" placeholder="选择入住日期" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="预计退房日期" required>
            <el-date-picker v-model="reservationForm.expectedCheckOutDate" type="datetime" placeholder="选择预计退房日期" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="性别" required>
            <el-select v-model="reservationForm.gender" placeholder="请选择性别" style="width: 100%" @change="loadReservationBeds">
              <el-option label="男" value="MAN" />
              <el-option label="女" value="WOMAN" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入住人姓名">
            <el-input v-model="reservationForm.residentName" placeholder="选填" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="入住人电话">
            <el-input v-model="reservationForm.phone" placeholder="选填" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="选择床位" required>
        <el-select
          v-model="reservationForm.bedId"
          placeholder="请先选择日期和性别"
          style="width: 100%"
          :loading="reservationBedsLoading"
          filterable
        >
          <el-option
            v-for="bed in reservationAvailableBeds"
            :key="bed.bedId"
            :label="bed.bedDesc + ' (' + bed.genderName + ')'"
            :value="bed.bedId"
          />
        </el-select>
        <div v-if="reservationAvailableBeds.length > 0" style="margin-top: 8px; color: #909399; font-size: 12px;">
          已筛选出 {{ reservationAvailableBeds.length }} 个空闲床位
        </div>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="reservationForm.remark" type="textarea" :rows="3" placeholder="选填" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="reservationVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReservation" :loading="submitLoading" :disabled="!reservationForm.bedId">确认预定</el-button>
    </template>
  </el-dialog>

  <!-- 直接入住弹窗 -->
  <el-dialog v-model="directCheckInVisible" title="直接入住" width="500px" :close-on-click-modal="false">
    <el-form ref="directCheckInFormRef" :model="directCheckInForm" :rules="directCheckInRules" label-width="100px">
      <el-form-item label="住宿人员" prop="residentId">
        <div style="display: flex; gap: 8px; width: 100%">
          <el-select
            v-model="directCheckInForm.residentId"
            filterable
            placeholder="请选择已预定人员"
            style="flex: 1"
            @change="onDirectResidentChange"
          >
            <el-option
              v-for="r in directPendingResidents"
              :key="r.id"
              :label="r.name + (r.phone ? ' · ' + r.phone : '') + (r.bedDesc ? ' [' + r.bedDesc + ']' : '')"
              :value="r.id"
            />
          </el-select>
          <el-button type="primary" @click="openAddResident">
            <Icon icon="ep:plus" /> 直接登记
          </el-button>
        </div>
      </el-form-item>
      <el-form-item v-if="directCheckInForm.gender" label="性别">
        <el-tag :type="directCheckInForm.gender === 'MAN' ? 'primary' : 'danger'">{{ directCheckInForm.gender === 'MAN' ? '男' : '女' }}</el-tag>
      </el-form-item>
      <el-form-item label="床位" prop="bedId">
        <el-select v-model="directCheckInForm.bedId" :placeholder="directCheckInForm.gender ? '请选择床位' : '请先登记或选择住宿人员以确定性别'" style="width: 100%" filterable @change="onDirectBedChange" :loading="directBedsLoading" :disabled="!directCheckInForm.gender">
          <el-option
            v-for="bed in directAvailableBeds"
            :key="bed.bedId"
            :label="bed.bedDesc + ' (' + bed.genderName + ')'"
            :value="bed.bedId"
          />
        </el-select>
        <div v-if="directCheckInForm.gender && directAvailableBeds.length > 0" style="margin-top: 4px; color: #909399; font-size: 12px;">
          已筛选出 {{ directAvailableBeds.length }} 个可用床位
        </div>
      </el-form-item>
      <el-form-item label="入住时间" prop="checkInDate">
        <el-date-picker 
          v-model="directCheckInForm.checkInDate" 
          type="datetime" 
          placeholder="选择入住时间" 
          value-format="YYYY-MM-DD HH:mm:ss" 
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="预计离开时间" prop="expectedCheckOutDate">
        <el-date-picker 
          v-model="directCheckInForm.expectedCheckOutDate" 
          type="datetime" 
          placeholder="选择预计离开时间（选填）" 
          value-format="YYYY-MM-DD HH:mm:ss" 
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="directCheckInForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="directCheckInVisible = false">取消</el-button>
      <el-button type="primary" @click="submitDirectCheckIn" :loading="submitLoading">确定</el-button>
    </template>
  </el-dialog>

  <!-- 新增住宿人员弹窗 -->
  <el-dialog v-model="addResidentVisible" title="直接登记住宿人员" width="800px" :close-on-click-modal="false">
    <el-form ref="addResidentFormRef" :model="addResidentForm" :rules="addResidentRules" label-width="120px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="addResidentForm.name" placeholder="请输入姓名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="addResidentForm.gender" placeholder="请选择性别" style="width: 100%">
              <el-option label="男" value="MAN" />
              <el-option label="女" value="WOMAN" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="addResidentForm.idCard" placeholder="请输入身份证号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="addResidentForm.phone" placeholder="请输入手机号" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="民族" prop="nation">
            <el-input v-model="addResidentForm.nation" placeholder="请输入民族" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="籍贯" prop="nativePlace">
            <el-input v-model="addResidentForm.nativePlace" placeholder="请输入籍贯" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="出生日期" prop="birthDate">
            <el-date-picker 
              v-model="addResidentForm.birthDate" 
              type="date" 
              placeholder="选择出生日期" 
              value-format="YYYY-MM-DD" 
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="人员类别" prop="category">
            <el-select v-model="addResidentForm.category" placeholder="请选择人员类别" style="width: 100%">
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
        <el-input v-model="addResidentForm.address" placeholder="请输入地址" type="textarea" :rows="2" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="addResidentForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="addResidentVisible = false">取消</el-button>
      <el-button type="primary" @click="handleAddResident">确定</el-button>
    </template>
  </el-dialog>

  <!-- 确认入住弹窗 -->
  <el-dialog v-model="confirmCheckInVisible" title="确认入住" width="500px" :close-on-click-modal="false">
    <el-form :model="confirmCheckInForm" label-width="110px">
      <el-form-item label="入住时间">
        <el-date-picker v-model="confirmCheckInForm.confirmCheckInTime" type="datetime" placeholder="选择入住时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="预计退房日期">
        <el-date-picker v-model="confirmCheckInForm.expectedCheckOutDate" type="datetime" placeholder="选择预计退房日期" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="confirmCheckInVisible = false">取消</el-button>
      <el-button type="primary" @click="submitConfirmCheckIn" :loading="submitLoading">确认</el-button>
    </template>
  </el-dialog>

  <!-- 退房弹窗 -->
  <el-dialog v-model="checkOutVisible" title="办理退房" width="500px" :close-on-click-modal="false">
    <el-form :model="checkOutForm" label-width="110px">
      <el-form-item label="退房时间">
        <el-date-picker v-model="checkOutForm.checkOutTime" type="datetime" placeholder="选择退房时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="checkOutForm.remark" type="textarea" :rows="3" placeholder="选填" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="checkOutVisible = false">取消</el-button>
      <el-button type="warning" @click="submitCheckOut" :loading="submitLoading">确认退房</el-button>
    </template>
  </el-dialog>

  <!-- 调换床位弹窗 -->
  <el-dialog v-model="swapBedVisible" title="调换床位" width="800px" :close-on-click-modal="false">
    <div style="margin-bottom: 12px; color: #606266;">
      <span>当前住户：<strong>{{ swapCurrentResidentName }}</strong></span>
      <span style="margin-left: 20px;">当前床位：<strong>{{ swapCurrentBedDesc }}</strong></span>
    </div>
    <el-table :data="swapBedList" v-loading="swapLoading" max-height="400" border>
      <el-table-column label="选择" width="60" align="center">
        <template #default="{ row }">
          <el-radio 
            :model-value="swapSelectedBed && swapSelectedBed.bedId === row.bedId ? row.bedId : ''" 
            :label="row.bedId"
            @change="() => handleSwapCheck(row)" 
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
      <el-button @click="swapBedVisible = false">取消</el-button>
      <el-button type="primary" @click="confirmSwapBed" :disabled="!swapSelectedBed">确认调换</el-button>
    </template>
  </el-dialog>

  <!-- 查看详情弹窗 -->
  <el-dialog v-model="detailVisible" title="订单详情" width="700px" :close-on-click-modal="false">
    <template v-if="detailData">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTagType(detailData.status)">{{ detailData.statusName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="入住人姓名">{{ detailData.residentName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="房间" :span="2">{{ detailData.bedDesc || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ detailData.checkInDate ? formatDateTime(detailData.checkInDate) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="预计退房日期">{{ detailData.expectedCheckOutDate ? formatDateTime(detailData.expectedCheckOutDate) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际退房日期">{{ detailData.actualCheckOutDate ? formatDateTime(detailData.actualCheckOutDate) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="入住人数">{{ detailData.occupantCount }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime ? formatDateTime(detailData.createTime) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detailData.createTime ? formatDateTime(detailData.createTime) : '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 操作流水时间线 -->
      <div v-if="detailData.logs && detailData.logs.length > 0" style="margin-top: 20px;">
        <h4 style="margin-bottom: 12px;">操作流水 <span style="font-size: 12px; color: #909399; font-weight: normal;">（时间倒序）</span></h4>
        <el-timeline>
          <el-timeline-item
            v-for="log in detailData.logs"
            :key="log.id"
            :timestamp="formatDateTime(log.operateTime)"
            placement="top"
          >
            <strong>{{ log.operationName }}</strong> - {{ log.operatorName }}
            <div v-if="log.detail" style="color: #909399; font-size: 13px;">{{ log.detail }}</div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </template>
    <template #footer>
      <el-button @click="detailVisible = false">关闭</el-button>
    </template>
  </el-dialog>

  <!-- 编辑弹窗 -->
  <el-dialog v-model="editVisible" title="编辑订单" width="600px" :close-on-click-modal="false">
    <el-form :model="editForm" label-width="110px">
      <el-form-item label="床位">
        <el-input v-model="editForm.bedDesc" disabled />
      </el-form-item>
      <!-- 入住人：只读显示，点击修改按钮弹层修改 -->
      <el-form-item label="入住人">
        <div style="display: flex; gap: 8px; width: 100%">
          <el-input v-model="editForm.residentName" disabled style="flex: 1" />
          <el-button type="primary" @click="openEditAddResident">修改</el-button>
        </div>
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="editForm.phone" placeholder="请输入联系电话" />
      </el-form-item>
      <!-- 预定状态显示预定日期 -->
      <template v-if="editForm.status === 'RESERVED' || editForm.status === 'PENDING'">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预定开始日期">
              <el-date-picker v-model="editForm.checkInDate" type="datetime" placeholder="选择预定开始日期" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预定结束日期">
              <el-date-picker v-model="editForm.expectedCheckOutDate" type="datetime" placeholder="选择预定结束日期" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </template>
      <!-- 已入住状态显示入住时间和预计离开时间 -->
      <template v-else-if="editForm.status === 'CHECKED_IN'">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入住时间">
              <el-date-picker v-model="editForm.checkInDate" type="datetime" placeholder="入住时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计离开时间">
              <el-date-picker v-model="editForm.expectedCheckOutDate" type="datetime" placeholder="选择预计离开时间" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </template>
      <!-- 已退房状态仅显示实际退房时间 -->
      <template v-else-if="editForm.status === 'CHECKED_OUT'">
        <el-form-item label="实际退房时间">
          <el-input :value="editForm.actualCheckOutDate ? formatDateTime(editForm.actualCheckOutDate) : '-'" disabled />
        </el-form-item>
      </template>
      <el-form-item label="备注">
        <el-input v-model="editForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editVisible = false">取消</el-button>
      <el-button type="primary" @click="submitEdit" :loading="submitLoading">保存</el-button>
    </template>
  </el-dialog>

  <!-- 预订情况弹窗 -->
  <el-dialog v-model="reservationStatusVisible" title="预订情况" width="1400px" top="15px" destroy-on-close :style="{ maxHeight: 'calc(100vh - 30px)', overflow: 'hidden' }">
    <div style="display: flex; align-items: center; gap: 12px; margin-bottom: 12px; flex-wrap: wrap;">
      <el-button @click="changeReservationStatusDate(-1)"><Icon icon="ep:arrow-left" /> 前一天</el-button>
      <el-date-picker
        v-model="reservationStatusDate"
        type="date"
        placeholder="选择日期"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        style="width: 180px;"
        @change="loadReservationStatus"
      />
      <el-button @click="changeReservationStatusDate(1)">后一天 <Icon icon="ep:arrow-right" /></el-button>
      <el-select v-model="reservationStatusGender" placeholder="选择性别" style="width: 120px;" @change="loadReservationStatus">
        <el-option label="全部" value="" />
        <el-option label="男众" value="MAN" />
        <el-option label="女众" value="WOMAN" />
      </el-select>
      <el-button type="primary" @click="loadReservationStatus" :loading="reservationStatusLoading">查询</el-button>
      <div class="filter-pills">
        <span class="pill" :class="{ active: reservationStatusFilter === '' }" @click="setReservationFilter('')">全部</span>
        <span class="pill pill-occ" :class="{ active: reservationStatusFilter === 'OCCUPIED' }" @click="setReservationFilter('OCCUPIED')">已入住</span>
        <span class="pill pill-res" :class="{ active: reservationStatusFilter === 'RESERVED' }" @click="setReservationFilter('RESERVED')">已预订</span>
        <span class="pill pill-vac" :class="{ active: reservationStatusFilter === 'VACANT' }" @click="setReservationFilter('VACANT')">空闲</span>
      </div>
    </div>
    <div style="max-height: calc(100vh - 180px); overflow-y: auto;">
    <el-table :data="reservationStatusRows" border v-loading="reservationStatusLoading" :show-header="true">
      <el-table-column label="房间" align="left" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <div v-if="row.left">{{ row.left.fullPath }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="80">
        <template #default="{ row }">
          <template v-if="row.left">
            <el-link v-if="row.left.status === 'OCCUPIED' || row.left.status === 'RESERVED'" type="primary" :underline="false" @click="openBedDetail(row.left)">
              <el-tag :type="getBedStatusTagType(row.left.status)" style="cursor:pointer">{{ row.left.statusName }}</el-tag>
            </el-link>
            <el-tag v-else :type="getBedStatusTagType(row.left.status)">{{ row.left.statusName }}</el-tag>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="房间" align="left" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <div v-if="row.middle">{{ row.middle.fullPath }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="80">
        <template #default="{ row }">
          <template v-if="row.middle">
            <el-link v-if="row.middle.status === 'OCCUPIED' || row.middle.status === 'RESERVED'" type="primary" :underline="false" @click="openBedDetail(row.middle)">
              <el-tag :type="getBedStatusTagType(row.middle.status)" style="cursor:pointer">{{ row.middle.statusName }}</el-tag>
            </el-link>
            <el-tag v-else :type="getBedStatusTagType(row.middle.status)">{{ row.middle.statusName }}</el-tag>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="房间" align="left" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <div v-if="row.right">{{ row.right.fullPath }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="80">
        <template #default="{ row }">
          <template v-if="row.right">
            <el-link v-if="row.right.status === 'OCCUPIED' || row.right.status === 'RESERVED'" type="primary" :underline="false" @click="openBedDetail(row.right)">
              <el-tag :type="getBedStatusTagType(row.right.status)" style="cursor:pointer">{{ row.right.statusName }}</el-tag>
            </el-link>
            <el-tag v-else :type="getBedStatusTagType(row.right.status)">{{ row.right.statusName }}</el-tag>
          </template>
        </template>
      </el-table-column>
    </el-table>
    </div>
  </el-dialog>

  <!-- 床位详情弹窗（已入住/已预定人员信息） -->
  <el-dialog v-model="bedDetailDialogVisible" title="床位详情" width="480px" destroy-on-close>
    <div v-if="bedDetailData" style="padding: 0 10px;">
      <div style="margin-bottom: 16px;">
        <span style="color: #909399; margin-right: 8px;">床位路径：</span>
        <span style="font-weight: 500;">{{ bedDetailData.fullPath }}</span>
      </div>
      <el-descriptions :column="1" border label-class-name="detail-label" content-class-name="detail-value">
        <el-descriptions-item label="姓名">{{ bedDetailData.residentName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ bedDetailData.residentPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ getCategoryName(bedDetailData.residentCategory) }}</el-descriptions-item>
        <el-descriptions-item :label="bedDetailData.status === 'OCCUPIED' ? '入住时间' : '预计入住时间'">
          {{ formatDateTimeStr(bedDetailData.checkInTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="离开时间">{{ formatDateTimeStr(bedDetailData.expectedCheckOutTime) }}</el-descriptions-item>
        <el-descriptions-item label="当前状态">
          <el-tag :type="getBedStatusTagType(bedDetailData.status)">{{ bedDetailData.statusName }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </div>
    <template #footer>
      <el-button @click="bedDetailDialogVisible = false">关闭</el-button>
    </template>
  </el-dialog>

  <!-- 批量导入弹窗 -->
  <el-dialog v-model="batchImportVisible" title="批量导入入住人员" width="500px" :close-on-click-modal="false">
    <div style="margin-bottom: 16px; color: #909399; font-size: 13px;">
      <p>请上传从"房间业务管理 → 住宿人员导出"下载的Excel文件。</p>
      <p>系统将读取文件中的入住人员信息、床位ID、入住时间，批量写入入住记录。</p>
    </div>
    <el-upload
      ref="uploadRef"
      :auto-upload="false"
      :limit="1"
      accept=".xlsx"
      :on-change="handleFileChange"
      :on-remove="handleFileRemove"
      drag
    >
      <el-icon class="el-icon--upload"><Icon icon="ep:upload-filled" /></el-icon>
      <div class="el-upload__text">将Excel文件拖到此处，或<em>点击上传</em></div>
    </el-upload>
    <template #footer>
      <el-button @click="batchImportVisible = false">取消</el-button>
      <el-button type="primary" :loading="batchImportLoading" @click="handleBatchImport" :disabled="!selectedFile">
        开始导入
      </el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { CheckinOrderApi, CheckinOrderVO, CheckinOrderPageReqVO, CheckinOrderSaveReqVO } from '@/api/fabaosi/accommodation/checkinOrder'
import { RoomBusinessApi } from '@/api/fabaosi/accommodation/roomBusiness'
import { ResidentApi } from '@/api/fabaosi/accommodation/resident'
import { BedOccupancyApi } from '@/api/fabaosi/accommodation/occupancy'
import download from '@/utils/download'
import { DICT_TYPE, getStrDictOptions } from '@/utils/dict'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute } from 'vue-router'

defineOptions({ name: 'FabaosiCheckinManagement' })

const categoryDicts = getStrDictOptions(DICT_TYPE.FABAOSI_RESIDENT_CATEGORY)

// ========== 订单状态枚举 ==========
const ORDER_STATUS = {
  RESERVED: 'RESERVED',
  CHECKED_IN: 'CHECKED_IN',
  CHECKED_OUT: 'CHECKED_OUT',
  CANCELLED: 'CANCELLED',
  VOIDED: 'VOIDED'
} as const

// ========== 状态标签类型 ==========
const getStatusTagType = (status: string): 'success' | 'warning' | 'info' | 'danger' => {
  switch (status) {
    case ORDER_STATUS.RESERVED:
    case 'PENDING': return 'warning'  // 兼容历史数据
    case ORDER_STATUS.CHECKED_IN: return 'success'
    case ORDER_STATUS.CHECKED_OUT: return 'info'
    case ORDER_STATUS.CANCELLED: return 'danger'
    case ORDER_STATUS.VOIDED: return 'info'
    default: return 'info'
  }
}

// ========== 列表相关 ==========
const loading = ref(true)
const exportLoading = ref(false)
const submitLoading = ref(false)
const list = ref<CheckinOrderVO[]>([])
const total = ref(0)
const queryFormRef = ref()
const tableRef = ref()

const queryParams = reactive<CheckinOrderPageReqVO>({
  pageNo: 1,
  pageSize: 10,
  status: undefined,
  residentName: undefined,
  bedDescKeyword: undefined,
  checkInDate: undefined,
  createTime: undefined
})

// ========== 列表查询 ==========
const getList = async () => {
  loading.value = true
  try {
    const data = await CheckinOrderApi.getPage(queryParams)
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
  queryFormRef.value?.resetFields()
  handleQuery()
}

// 格式化日期（仅日期 YYYY-MM-DD）
const formatDate = (dateTime: any) => {
  if (!dateTime) return '-'
  if (dateTime instanceof Date) {
    return `${dateTime.getFullYear()}-${String(dateTime.getMonth() + 1).padStart(2, '0')}-${String(dateTime.getDate()).padStart(2, '0')}`
  }
  if (typeof dateTime === 'string') {
    // 已经是 yyyy-MM-dd 格式
    if (/^\d{4}-\d{2}-\d{2}$/.test(dateTime)) return dateTime
    // yyyy-MM-dd HH:mm:ss 取前10位
    if (/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/.test(dateTime)) return dateTime.substring(0, 10)
    // ISO 格式
    if (dateTime.includes('T')) {
      const d = new Date(dateTime)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
    return dateTime
  }
  return String(dateTime)
}

// 格式化日期时间
const formatDateTime = (dateTime: any) => {
  if (!dateTime) return '-'
  if (typeof dateTime === 'string') {
    if (dateTime.match(/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/)) return dateTime
    if (dateTime.includes('T')) {
      const d = new Date(dateTime)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
    }
    return dateTime
  }
  return String(dateTime)
}

// ========== 导出 ==========
const handleExport = async () => {
  exportLoading.value = true
  try {
    const data = await CheckinOrderApi.exportExcel(queryParams)
    download.excel(data, '入住订单.xlsx')
  } catch (e) {
    console.error('导出失败:', e)
  } finally {
    exportLoading.value = false
  }
}

const handleBatchExport = () => {
  handleExport()
}

// ========== 批量导入 ==========
const batchImportVisible = ref(false)
const batchImportLoading = ref(false)
const selectedFile = ref<File | null>(null)
const uploadRef = ref()

const openBatchImportDialog = () => {
  selectedFile.value = null
  batchImportVisible.value = true
}

const handleFileChange = (uploadFile: any) => {
  selectedFile.value = uploadFile.raw || null
}

const handleFileRemove = () => {
  selectedFile.value = null
}

const handleBatchImport = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择Excel文件')
    return
  }
  batchImportLoading.value = true
  try {
    const result = await CheckinOrderApi.batchImport(selectedFile.value)
    ElMessage.success('批量导入完成！' + result)
    batchImportVisible.value = false
    selectedFile.value = null
    uploadRef.value?.clearFiles()
    getList()
  } catch (e: any) {
    console.error('批量导入失败:', e)
    ElMessage.error(e?.message || '批量导入失败')
  } finally {
    batchImportLoading.value = false
  }
}

// ========== 新增预定 ==========
const reservationVisible = ref(false)
const reservationBedsLoading = ref(false)
const reservationAvailableBeds = ref<any[]>([])
const reservationForm = reactive<{
  checkInDate: string
  expectedCheckOutDate: string
  gender: string
  bedId: number | undefined
  residentName: string
  phone: string
  remark: string
}>({
  checkInDate: '',
  expectedCheckOutDate: '',
  gender: 'MAN',
  bedId: undefined,
  residentName: '',
  phone: '',
  remark: ''
})

const openReservationDialog = () => {
  reservationForm.checkInDate = ''
  reservationForm.expectedCheckOutDate = ''
  reservationForm.gender = 'MAN'
  reservationForm.bedId = undefined
  reservationForm.residentName = ''
  reservationForm.phone = ''
  reservationForm.remark = ''
  reservationAvailableBeds.value = []
  reservationVisible.value = true
}

const loadReservationBeds = async () => {
  if (!reservationForm.checkInDate || !reservationForm.expectedCheckOutDate || !reservationForm.gender) {
    reservationAvailableBeds.value = []
    return
  }
  if (new Date(reservationForm.checkInDate) >= new Date(reservationForm.expectedCheckOutDate)) {
    ElMessage.warning('入住日期必须早于预计退房日期')
    reservationAvailableBeds.value = []
    return
  }
  reservationBedsLoading.value = true
  try {
    const beds = await RoomBusinessApi.getAvailableBeds(
      reservationForm.checkInDate,
      reservationForm.expectedCheckOutDate,
      reservationForm.gender
    )
    reservationAvailableBeds.value = beds || []
    reservationForm.bedId = undefined
  } catch (e) {
    reservationAvailableBeds.value = []
  } finally {
    reservationBedsLoading.value = false
  }
}

const submitReservation = async () => {
  if (!reservationForm.bedId || !reservationForm.checkInDate || !reservationForm.expectedCheckOutDate) {
    ElMessage.warning('请完整填写预定信息')
    return
  }
  submitLoading.value = true
  try {
    await CheckinOrderApi.createReservation({
      residentName: reservationForm.residentName || '待定',
      phone: reservationForm.phone,
      bedId: reservationForm.bedId,
      gender: reservationForm.gender,
      checkInDate: reservationForm.checkInDate,
      expectedCheckOutDate: reservationForm.expectedCheckOutDate,
      occupantCount: 1,
      remark: reservationForm.remark
    })
    ElMessage.success('预定成功')
    reservationVisible.value = false
    await getList()
  } catch (e) {
    // 拦截器已处理
  } finally {
    submitLoading.value = false
  }
}

// ========== 直接入住 ==========
const directCheckInVisible = ref(false)
const directCheckInFormRef = ref()
const directBedsLoading = ref(false)
const directAvailableBeds = ref<any[]>([])
const directPendingResidents = ref<any[]>([])
const directCheckInForm = reactive<{
  checkInDate: string
  expectedCheckOutDate: string
  bedId: number | undefined
  bedDesc: string
  residentId: number | undefined
  residentName: string
  gender: string
  remark: string
}>({
  checkInDate: '',
  expectedCheckOutDate: '',
  bedId: undefined,
  bedDesc: '',
  residentId: undefined,
  residentName: '',
  gender: '',
  remark: ''
})
const directCheckInRules = {
  bedId: [{ required: true, message: '请选择床位', trigger: 'change' }],
  residentId: [{ required: true, message: '请选择或登记住宿人员', trigger: 'change' }],
  checkInDate: [{ required: true, message: '请选择入住时间', trigger: 'change' }]
}

const openDirectCheckInDialog = async () => {
  const now = new Date()
  directCheckInForm.checkInDate = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
  directCheckInForm.expectedCheckOutDate = ''
  directCheckInForm.bedId = undefined
  directCheckInForm.bedDesc = ''
  directCheckInForm.residentId = undefined
  directCheckInForm.residentName = ''
  directCheckInForm.gender = ''
  directCheckInForm.remark = ''
  directAvailableBeds.value = []
  directPendingResidents.value = []

  directCheckInVisible.value = true
  // 加载已预定人员列表
  loadDirectReservedResidents()
}

// 加载直接入住弹窗的已预定人员列表（包括审核通过 + 新增预定的）
const loadDirectReservedResidents = async () => {
  try {
    // 查询所有已预定的床位占用记录（status=3 RESERVED）
    const occupancyData = await BedOccupancyApi.getPage({
      pageNo: 1,
      pageSize: 200,
      status: 3 // RESERVED
    })
    const reservedOccupancies = occupancyData.list || []
    if (reservedOccupancies.length === 0) {
      directPendingResidents.value = []
      return
    }
    // 获取住宿人员信息
    const residentData = await ResidentApi.getPage({ pageNo: 1, pageSize: 200 })
    const residents = residentData.list || []
    const residentMap = new Map<number, any>(residents.map((r: any) => [r.id, r]))
    // 构建已预定人员列表（不过滤性别，展示所有已预定人员）
    directPendingResidents.value = reservedOccupancies
      .filter((occ: any) => residentMap.has(occ.residentId))
      .map((occ: any) => {
        const resident = residentMap.get(occ.residentId)
        return {
          id: occ.residentId,
          name: resident?.name || '',
          phone: resident?.phone || '',
          gender: resident?.gender || '',
          bedDesc: occ.bedDesc || '',
          occupancyId: occ.id
        }
      })
  } catch (e) {
    console.error('加载已预定人员列表失败', e)
    directPendingResidents.value = []
  }
}
// 选择床位后回显床位描述
const onDirectBedChange = (val: number | undefined) => {
  if (val) {
    const bed = directAvailableBeds.value.find(b => b.bedId === val)
    if (bed) {
      directCheckInForm.bedDesc = bed.bedDesc
    }
  } else {
    directCheckInForm.bedDesc = ''
  }
}

// 根据性别加载可用床位，residentId 用于排除该人员自己的预定冲突
const loadBedsByGender = async (gender: string, residentId?: number) => {
  const now = new Date()
  const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
  try {
    directBedsLoading.value = true
    // 直接入住只关心今天是否空闲，未来的预定不阻挡今天入住
    const beds = await RoomBusinessApi.getAvailableBeds(today, today, gender, residentId).catch(() => [])
    directAvailableBeds.value = beds || []
    // 清空已选床位（因为床位列表已变）
    directCheckInForm.bedId = undefined
    directCheckInForm.bedDesc = ''
  } catch (e) {
    directAvailableBeds.value = []
  } finally {
    directBedsLoading.value = false
  }
}

// 选中已预定人员后，自动设置性别并加载床位
const onDirectResidentChange = (residentId: number | undefined) => {
  if (!residentId) {
    directCheckInForm.residentName = ''
    directCheckInForm.gender = ''
    directAvailableBeds.value = []
    return
  }
  const resident = directPendingResidents.value.find(r => r.id === residentId)
  if (resident) {
    directCheckInForm.residentName = resident.name
    directCheckInForm.gender = resident.gender
    // 根据性别加载可用床位，传入 residentId 排除自身预定冲突
    if (resident.gender) {
      loadBedsByGender(resident.gender, residentId)
    }
  }
}

const submitDirectCheckIn = async () => {
  if (!directCheckInFormRef.value) return
  try {
    await directCheckInFormRef.value.validate()
  } catch (e) {
    return
  }

  // 检查床位是否有活跃预定
  if (directCheckInForm.bedId) {
    try {
      const reservation = await CheckinOrderApi.getBedReservation(directCheckInForm.bedId)
      if (reservation) {
        // 弹出确认对话框
        try {
          await ElMessageBox.confirm(
            `该床位已有预定订单：\n\n订单号：${reservation.orderNo}\n预订人：${reservation.residentName}\n电话：${reservation.phone || '未填写'}\n预定时间：${formatDateTime(reservation.checkInDate)} 至 ${formatDateTime(reservation.expectedCheckOutDate)}\n\n是否加载此预定订单并办理入住？`,
            '床位已有预定',
            {
              confirmButtonText: '是，加载预定入住',
              cancelButtonText: '否，重新选择',
              type: 'warning'
            }
          )
        } catch {
          // 用户选择“否”，直接返回
          return
        }
        // 用户选择“是”，调用确认入住接口
        submitLoading.value = true
        try {
          await CheckinOrderApi.confirmCheckIn(reservation.id, {
            residentName: reservation.residentName,
            residentId: reservation.residentId,
            bedId: reservation.bedId,
            checkInDate: directCheckInForm.checkInDate,
            expectedCheckOutDate: directCheckInForm.expectedCheckOutDate || reservation.expectedCheckOutDate,
            remark: directCheckInForm.remark
          })
          ElMessage.success('入住成功')
          directCheckInVisible.value = false
          await getList()
        } catch (e) {
          // 拦截器已处理
        } finally {
          submitLoading.value = false
        }
        return
      }
    } catch (e) {
      // 查询预定失败，继续执行直接入住
    }
  }

  submitLoading.value = true
  try {
    await CheckinOrderApi.directCheckIn({
      residentName: directCheckInForm.residentName,
      residentId: directCheckInForm.residentId,
      gender: directCheckInForm.gender || undefined,
      bedId: directCheckInForm.bedId,
      bedDesc: directCheckInForm.bedDesc,
      checkInDate: directCheckInForm.checkInDate,
      expectedCheckOutDate: directCheckInForm.expectedCheckOutDate,
      occupantCount: 1,
      remark: directCheckInForm.remark
    })
    ElMessage.success('入住成功')
    directCheckInVisible.value = false
    await getList()
  } catch (e) {
    // 拦截器已处理
  } finally {
    submitLoading.value = false
  }
}

// ========== 新增住宿人员（直接登记） ==========
const addResidentVisible = ref(false)
const addResidentFormRef = ref()
const addResidentForm = reactive({
  id: null as number | null,
  name: '',
  gender: 'MAN',
  idCard: '',
  phone: '',
  nation: '',
  nativePlace: '',
  birthDate: '',
  category: '居士',
  address: '',
  remark: '',
  _fromEdit: false
})
const addResidentRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

const openAddResident = () => {
  addResidentForm.id = null
  addResidentForm.name = ''
  addResidentForm.gender = 'MAN'
  addResidentForm.idCard = ''
  addResidentForm.phone = ''
  addResidentForm.nation = ''
  addResidentForm.nativePlace = ''
  addResidentForm.birthDate = ''
  addResidentForm.category = '居士'
  addResidentForm.address = ''
  addResidentForm.remark = ''
  addResidentForm._fromEdit = false
  addResidentVisible.value = true
}

const handleAddResident = async () => {
  if (!addResidentFormRef.value) return
  try {
    await addResidentFormRef.value.validate()
  } catch { return }

  try {
    const isUpdate = addResidentForm._fromEdit && addResidentForm.id
    let residentId: number
    if (isUpdate) {
      // 更新已有住户
      await ResidentApi.update(addResidentForm as any)
      residentId = addResidentForm.id!
      ElMessage.success('修改成功')
    } else {
      // 新建住户
      const result = await ResidentApi.create(addResidentForm as any)
      residentId = typeof result === 'number' ? result : (result as any)?.id
      ElMessage.success('添加成功')
    }
    const residentName = addResidentForm.name
    addResidentVisible.value = false

    if (addResidentForm._fromEdit) {
      // 回显到编辑弹窗
      editForm.residentId = residentId
      editForm.residentName = residentName
      editForm.phone = addResidentForm.phone || ''
      addResidentForm._fromEdit = false
      // 同步更新订单表的resident_name
      if (editForm.id) {
        try {
          await CheckinOrderApi.update({
            id: editForm.id,
            residentName: residentName,
            residentId: residentId,
            phone: addResidentForm.phone || ''
          } as any)
        } catch (e) {
          // 订单同步失败不影响住户修改
        }
      }
    } else {
      // 回显到直接入住弹窗
      directCheckInForm.residentId = residentId
      directCheckInForm.residentName = residentName
      // 回传性别并筛选床位，新创建的人员无历史预定，residentId 可为空
      directCheckInForm.gender = addResidentForm.gender
      await loadBedsByGender(addResidentForm.gender, residentId)
      // 将新创建的人员添加到已预定人员列表，确保 el-select 能显示名字
      const newResident = {
        id: residentId,
        name: residentName,
        phone: addResidentForm.phone || '',
        gender: addResidentForm.gender || '',
        bedDesc: ''
      }
      // 避免重复添加
      if (!directPendingResidents.value.find(r => r.id === residentId)) {
        directPendingResidents.value.push(newResident)
      }
      // 刷新已预定人员列表
      loadDirectReservedResidents()
    }
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 确认入住 ==========
const confirmCheckInVisible = ref(false)
const confirmCheckInForm = reactive({
  confirmCheckInTime: '',
  expectedCheckOutDate: ''
})
const currentConfirmOrder = ref<CheckinOrderVO | null>(null)

const handleConfirmCheckIn = (row: CheckinOrderVO) => {
  currentConfirmOrder.value = row
  const now = new Date()
  confirmCheckInForm.confirmCheckInTime = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
  confirmCheckInForm.expectedCheckOutDate = row.expectedCheckOutDate || ''
  confirmCheckInVisible.value = true
}

const submitConfirmCheckIn = async () => {
  if (!currentConfirmOrder.value) return
  submitLoading.value = true
  try {
    await CheckinOrderApi.confirmCheckIn(currentConfirmOrder.value.id, {
      residentName: currentConfirmOrder.value.residentName,
      confirmCheckInTime: confirmCheckInForm.confirmCheckInTime,
      expectedCheckOutDate: confirmCheckInForm.expectedCheckOutDate
    })
    ElMessage.success('确认入住成功')
    confirmCheckInVisible.value = false
    await getList()
  } catch (e) {
    // 拦截器已处理
  } finally {
    submitLoading.value = false
  }
}

// ========== 退订 ==========
const handleCancelOrder = async (row: CheckinOrderVO) => {
  try {
    await ElMessageBox.confirm('确认退订该订单吗？退订后床位将释放。', '退订确认', {
      confirmButtonText: '确认退订',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    await CheckinOrderApi.cancelOrder(row.id)
    ElMessage.success('退订成功')
    await getList()
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 退房 ==========
const checkOutVisible = ref(false)
const checkOutForm = reactive({ checkOutTime: '', remark: '' })
const currentCheckOutOrder = ref<CheckinOrderVO | null>(null)

const handleCheckOut = (row: CheckinOrderVO) => {
  currentCheckOutOrder.value = row
  const now = new Date()
  checkOutForm.checkOutTime = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
  checkOutForm.remark = ''
  checkOutVisible.value = true
}

const submitCheckOut = async () => {
  if (!currentCheckOutOrder.value) return
  submitLoading.value = true
  try {
    await CheckinOrderApi.checkOut(currentCheckOutOrder.value.id, {
      residentName: currentCheckOutOrder.value.residentName,
      checkOutTime: checkOutForm.checkOutTime,
      remark: checkOutForm.remark
    })
    ElMessage.success('退房成功')
    checkOutVisible.value = false
    await getList()
  } catch (e) {
    // 拦截器已处理
  } finally {
    submitLoading.value = false
  }
}

// ========== 标记已打扫 ==========
const handleMarkCleaned = async (row: CheckinOrderVO) => {
  try {
    await ElMessageBox.confirm('确认该房间已打扫完成？打扫后床位将恢复空闲可预定。', '打扫确认', {
      confirmButtonText: '确认已打扫',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch {
    return
  }

  try {
    await CheckinOrderApi.markCleaned(row.id)
    ElMessage.success('标记已打扫成功')
    await getList()
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 删除已退房订单 ==========
const handleDeleteOrder = async (row: CheckinOrderVO) => {
  try {
    await ElMessageBox.confirm(
      `确认删除「${row.residentName || '未知'}」的已退房订单吗？删除后不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  try {
    await CheckinOrderApi.delete(row.id)
    ElMessage.success('删除成功')
    await getList()
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 暂时离寺 ==========
const handleTemporaryLeave = async (row: CheckinOrderVO) => {
  try {
    await ElMessageBox.confirm(
      `确认将「${row.residentName}」标记为暂时离寺吗？标记后床位占用记录状态将更新。`,
      '暂时离寺确认',
      {
        confirmButtonText: '确认离寺',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }

  try {
    await CheckinOrderApi.temporaryLeave(row.id)
    ElMessage.success('已标记暂时离寺')
    await getList()
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 返回寺庙 ==========
const handleReturnFromLeave = async (row: CheckinOrderVO) => {
  try {
    await ElMessageBox.confirm(
      `确认「${row.residentName}」已返回寺庙吗？`,
      '返回寺庙确认',
      {
        confirmButtonText: '确认返回',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
  } catch {
    return
  }

  try {
    await CheckinOrderApi.returnFromLeave(row.id)
    ElMessage.success('已返回寺庙')
    await getList()
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 调换床位 ==========
const swapBedVisible = ref(false)
const swapLoading = ref(false)
const swapBedList = ref<any[]>([])
const swapSelectedBed = ref<any>(null)
const swapCurrentResidentName = ref('')
const swapCurrentBedDesc = ref('')
const swapCurrentOrderId = ref<number>(0)

const handleSwapBed = async (row: CheckinOrderVO) => {
  swapCurrentOrderId.value = row.id
  swapCurrentResidentName.value = row.residentName || ''
  swapCurrentBedDesc.value = row.bedDesc || ''
  swapSelectedBed.value = null
  swapBedVisible.value = true
  
  // 加载可调换的床位列表
  swapLoading.value = true
  try {
    const data = await CheckinOrderApi.getSwapAvailableBeds(row.id)
    swapBedList.value = data || []
  } catch (e) {
    // 拦截器已处理
    swapBedList.value = []
  } finally {
    swapLoading.value = false
  }
}

const handleSwapCheck = (row: any) => {
  swapSelectedBed.value = row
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
    await CheckinOrderApi.swapBed(swapCurrentOrderId.value, swapSelectedBed.value.bedId)
    ElMessage.success('调换床位成功')
    swapBedVisible.value = false
    await getList()
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 查看详情 ==========
const detailVisible = ref(false)
const detailData = ref<CheckinOrderVO | null>(null)

const openDetailDialog = async (row: CheckinOrderVO) => {
  try {
    detailData.value = await CheckinOrderApi.getDetail(row.id)
    detailVisible.value = true
  } catch (e) {
    // 拦截器已处理
  }
}

// ========== 编辑 ==========
const editVisible = ref(false)
const editForm = reactive<CheckinOrderSaveReqVO & { status?: string; actualCheckOutDate?: string; residentId?: number }>({
  id: undefined,
  residentName: '',
  residentId: undefined,
  phone: '',
  bedId: undefined,
  bedDesc: '',
  checkInDate: '',
  expectedCheckOutDate: '',
  remark: '',
  status: undefined,
  actualCheckOutDate: undefined
})

const openEditDialog = (row: CheckinOrderVO) => {
  editForm.id = row.id
  editForm.residentName = row.residentName
  editForm.residentId = row.residentId
  editForm.phone = row.phone
  editForm.bedId = row.bedId
  editForm.bedDesc = row.bedDesc
  editForm.checkInDate = row.checkInDate
  editForm.expectedCheckOutDate = row.expectedCheckOutDate
  editForm.remark = row.remark
  editForm.status = row.status
  editForm.actualCheckOutDate = row.actualCheckOutDate
  editVisible.value = true
}

// 编辑弹窗：打开新增住宿人员
const openEditAddResident = async () => {
  // 重置表单
  addResidentForm.id = editForm.residentId || null
  addResidentForm.idCard = ''
  addResidentForm.phone = ''
  addResidentForm.nation = ''
  addResidentForm.nativePlace = ''
  addResidentForm.birthDate = ''
  addResidentForm.category = '居士'
  addResidentForm.address = ''
  addResidentForm.remark = ''
  addResidentForm._fromEdit = true

  // 带入当前入住人姓名
  addResidentForm.name = editForm.residentName || ''
  
  // 从resident表加载完整信息
  if (editForm.residentId) {
    try {
      const resident = await ResidentApi.get(editForm.residentId)
      addResidentForm.gender = resident?.gender || 'MAN'
      addResidentForm.idCard = resident?.idCard || ''
      addResidentForm.phone = resident?.phone || ''
      addResidentForm.nation = resident?.nation || ''
      addResidentForm.nativePlace = resident?.nativePlace || ''
      addResidentForm.birthDate = resident?.birthDate || ''
      addResidentForm.category = resident?.category || '居士'
      addResidentForm.address = resident?.address || ''
      addResidentForm.remark = resident?.remark || ''
    } catch (e) {
      addResidentForm.gender = 'MAN'
    }
  } else {
    addResidentForm.gender = 'MAN'
  }

  addResidentVisible.value = true
}

const submitEdit = async () => {
  if (!editForm.id) return

  submitLoading.value = true
  try {
    await CheckinOrderApi.update({
      id: editForm.id,
      residentName: editForm.residentName,
      residentId: editForm.residentId,
      phone: editForm.phone,
      bedId: editForm.bedId,
      bedDesc: editForm.bedDesc,
      checkInDate: editForm.checkInDate,
      expectedCheckOutDate: editForm.expectedCheckOutDate,
      remark: editForm.remark
    })
    ElMessage.success('保存成功')
    editVisible.value = false
    await getList()
  } catch (e) {
    // 拦截器已处理
  } finally {
    submitLoading.value = false
  }
}

// ========== 监听预定弹窗日期/性别变化，自动加载空闲床位 ==========
watch(
  () => [reservationForm.checkInDate, reservationForm.expectedCheckOutDate, reservationForm.gender],
  () => {
    if (reservationForm.checkInDate && reservationForm.expectedCheckOutDate && reservationForm.gender) {
      loadReservationBeds()
    }
  }
)

// ========== 初始化 ==========
onMounted(() => {
  // 检查 URL 参数中是否有 searchName，如果有则自动填充搜索
  const route = useRoute()
  const searchName = route.query.searchName as string
  if (searchName) {
    queryParams.residentName = searchName
  }
  getList()
})

// ========== 预定情况 ==========
const reservationStatusVisible = ref(false)
const reservationStatusLoading = ref(false)
const reservationStatusDate = ref(formatDate(new Date()))
const reservationStatusGender = ref('')
const reservationStatusRows = ref<any[]>([])
const reservationStatusAllBeds = ref<any[]>([])  // 缓存全部床位数据
const reservationStatusFilter = ref('')  // 状态过滤：'' | 'OCCUPIED' | 'RESERVED' | 'VACANT'

// 设置过滤并重建表格
const setReservationFilter = (status: string) => {
  reservationStatusFilter.value = status
  buildReservationRows()
}

// 从缓存数据按当前过滤条件重建表格行
const buildReservationRows = () => {
  let filtered = reservationStatusAllBeds.value
  if (reservationStatusFilter.value) {
    filtered = filtered.filter(b => b.status === reservationStatusFilter.value)
  }
  const rows: any[] = []
  for (let i = 0; i < filtered.length; i += 3) {
    rows.push({
      left: filtered[i] || null,
      middle: filtered[i + 1] || null,
      right: filtered[i + 2] || null
    })
  }
  reservationStatusRows.value = rows
}

// ========== 床位详情弹窗 ==========
const bedDetailDialogVisible = ref(false)
const bedDetailData = ref<any>(null)

const openBedDetail = (bedItem: any) => {
  bedDetailData.value = bedItem
  bedDetailDialogVisible.value = true
}

// 住户类型名称
const getCategoryName = (category: string): string => {
  switch (category) {
    case 'MALE_MONK': return '出家男众'
    case 'FEMALE_MONK': return '出家女众'
    case 'MALE_LAITY': return '在家男众'
    case 'FEMALE_LAITY': return '在家女众'
    default: return category || '-'
  }
}

// 格式化日期时间显示（兼容字符串、数组、Date对象）
const formatDateTimeStr = (dt: any): string => {
  if (!dt) return '-'
  // 数组格式 [year, month, day, hour, minute, second]
  if (Array.isArray(dt)) {
    const [y = 0, m = 1, d = 1, h = 0, mi = 0] = dt
    const pad = (n: number) => String(n).padStart(2, '0')
    return `${y}-${pad(m)}-${pad(d)} ${pad(h)}:${pad(mi)}`
  }
  // Date 对象
  if (dt instanceof Date) {
    const y = dt.getFullYear()
    const m = String(dt.getMonth() + 1).padStart(2, '0')
    const d = String(dt.getDate()).padStart(2, '0')
    const h = String(dt.getHours()).padStart(2, '0')
    const mi = String(dt.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${d} ${h}:${mi}`
  }
  // 字符串格式
  if (typeof dt === 'string') {
    return dt.replace('T', ' ').substring(0, 16)
  }
  return '-'
}

// 床位状态标签颜色
const getBedStatusTagType = (status: string): 'success' | 'warning' | 'info' | 'danger' | 'primary' => {
  switch (status) {
    case 'OCCUPIED': return 'success'    // 在住 - 绿色
    case 'RESERVED': return 'warning'    // 已预定 - 橙色
    case 'DIRTY': return 'danger'        // 脏 - 红色
    case 'VACANT': return 'primary'      // 空闲 - 蓝色
    case 'TEMPORARY_LEAVE': return 'info' // 暂时离寺 - 灰色
    default: return 'info'
  }
}

// 打开预定情况弹窗
const openReservationStatusDialog = () => {
  reservationStatusVisible.value = true
  reservationStatusDate.value = formatDate(new Date())
  reservationStatusGender.value = ''
  reservationStatusFilter.value = 'RESERVED'  // 默认选中"已预订"
  reservationStatusAllBeds.value = []
  loadReservationStatus()
}

// 前一天/后一天
const changeReservationStatusDate = (delta: number) => {
  const d = new Date(reservationStatusDate.value)
  d.setDate(d.getDate() + delta)
  reservationStatusDate.value = formatDate(d)
  loadReservationStatus()
}

// 加载预定情况数据
const loadReservationStatus = async () => {
  reservationStatusLoading.value = true
  try {
    const data = await RoomBusinessApi.getRoomList(reservationStatusDate.value)
    // 过滤性别
    let filteredData = data
    if (reservationStatusGender.value) {
      filteredData = data.filter((room: any) => room.roomGender === reservationStatusGender.value)
    }
    // 展开所有床位为扁平列表，每个床位带房间全路径
    const bedItems: any[] = []
    filteredData.forEach((room: any) => {
      if (room.beds && room.beds.length > 0) {
        room.beds.forEach((bed: any) => {
          const bedPath = bed.bedNo ? (bed.positionName ? bed.bedNo + '(' + bed.positionName + ')' : bed.bedNo) : (bed.positionName || '')
          bedItems.push({
            fullPath: room.fullPath + (bedPath ? '/' + bedPath : ''),
            status: bed.status,
            statusName: bed.statusName,
            residentName: bed.residentName,
            residentPhone: bed.residentPhone,
            residentCategory: bed.residentCategory,
            checkInTime: bed.checkInTime,
            expectedCheckOutTime: bed.expectedCheckOutTime
          })
        })
      }
    })
    // 缓存全部数据并重建表格
    reservationStatusAllBeds.value = bedItems
    buildReservationRows()
  } catch (e) {
    console.error(e)
  } finally {
    reservationStatusLoading.value = false
  }
}
</script>

<style scoped>
:deep(.detail-label) {
  width: 100px;
  font-weight: 500;
  color: #606266;
}
:deep(.detail-value) {
  color: #303133;
}

/* 过滤按钮 */
.filter-pills {
  display: inline-flex;
  gap: 8px;
  align-items: center;
}
.pill {
  padding: 5px 14px;
  border-radius: 16px;
  font-size: 13px;
  cursor: pointer;
  background: #f5f7fa;
  color: #606266;
  border: 1px solid transparent;
  transition: all 0.2s;
  user-select: none;
}
.pill:hover { opacity: 0.8; }
.pill.active { border-width: 1px; }
.pill.active:not([class*="pill-"]) { background: #409eff; color: #fff; border-color: #409eff; }
.pill-occ.active { background: #e1f3d8; color: #67c23a; border-color: #67c23a; }
.pill-res.active { background: #ecf5ff; color: #409eff; border-color: #409eff; }
.pill-vac.active { background: #f0f9eb; color: #67c23a; border-color: #67c23a; }
</style>
