<template>
  <div class="accommodation-container">
    <!-- 左侧树形导航 -->
    <div class="left-panel">
      <el-card shadow="never" class="tree-card">
        <template #header>
          <div class="card-header">
            <span>层级导航</span>
            <div class="header-actions">
              <el-button type="primary" size="small" @click="handleAddRoomType">
                <Icon icon="ep:plus" /> 新增类型
              </el-button>
              <el-button type="info" size="small" @click="handleRefreshTree">
                <Icon icon="ep:refresh" /> 刷新
              </el-button>
            </div>
          </div>
        </template>
        <el-tree
          v-loading="treeLoading"
          :data="treeData"
          :props="treeProps"
          node-key="id"
          default-expand-all
          highlight-current
          @node-click="handleNodeClick"
        >
          <template #default="{ node, data }">
            <div class="tree-node-wrapper">
              <span class="tree-node">
                <Icon :icon="data.icon" class="mr-5px" />
                <el-tooltip :content="node.label" placement="top" :disabled="node.label.length <= 10">
                  <span class="tree-node-label">{{ node.label }}</span>
                </el-tooltip>
                <el-tag v-if="data.status !== undefined" size="small" :type="data.status === 0 ? 'success' : 'info'" class="ml-5px">
                  {{ data.status === 0 ? '启用' : '停用' }}
                </el-tag>
              </span>
              <div class="tree-node-actions">
                <el-button v-if="data.type === 'roomType'" type="primary" link size="small" @click.stop="handleAddBuilding(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button v-if="data.type === 'building'" type="primary" link size="small" @click.stop="handleAddUnit(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button v-if="data.type === 'unit'" type="primary" link size="small" @click.stop="handleAddRoom(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button v-if="data.type === 'room'" type="primary" link size="small" @click.stop="handleAddBed(data)">
                  <Icon icon="ep:plus" />
                </el-button>
                <el-button type="warning" link size="small" @click.stop="handleEdit(data)">
                  <Icon icon="ep:edit" />
                </el-button>
                <el-button type="danger" link size="small" @click.stop="handleDelete(data)">
                  <Icon icon="ep:delete" />
                </el-button>
              </div>
            </div>
          </template>
        </el-tree>
      </el-card>
    </div>

    <!-- 右侧床位视图 -->
    <div class="right-panel">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>{{ currentTitle }}</span>
            <div class="header-actions">
              <el-button v-if="currentNode && currentNode.type !== 'bed'" type="primary" size="small" @click="openAddBed">
                <Icon icon="ep:plus" /> 新增床位
              </el-button>
            </div>
          </div>
        </template>

        <!-- 未选择节点提示 -->
        <el-empty v-if="!currentNode" description="请从左侧选择房间或床位" />

        <!-- 统计信息 + 房间床位网格（非房间节点） -->
        <div v-else-if="currentNode.type !== 'room' && currentNode.type !== 'bed'" class="statistics-and-beds">
          <!-- 统计信息 -->
          <el-card shadow="never" class="statistics-card">
            <div class="statistics-content">
              <div class="stat-item">
                <div class="stat-label">总床位数</div>
                <div class="stat-value">{{ statistics.totalBeds }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">已入住</div>
                <div class="stat-value stat-occupied">{{ statistics.occupiedBeds }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">空余数</div>
                <div class="stat-value stat-vacant">{{ statistics.vacantBeds }}</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">男众</div>
                <div class="stat-value stat-male">{{ statistics.maleCount }}人</div>
              </div>
              <div class="stat-item">
                <div class="stat-label">女众</div>
                <div class="stat-value stat-female">{{ statistics.femaleCount }}人</div>
              </div>
            </div>
          </el-card>

          <!-- 下级房间床位列表 -->
          <div class="room-beds-section">
            <h3 class="section-title">房间床位</h3>
            <div v-for="roomData in allRoomsBedData" :key="roomData.room.id" class="room-section">
              <h4 class="room-title">{{ roomData.roomPath }}</h4>
              <el-row :gutter="20">
                <el-col v-for="bedGroup in roomData.groupedBeds" :key="bedGroup.bedNo" :xs="12" :sm="8" :md="6" :lg="6" :xl="4">
                  <el-card
                    shadow="hover"
                    class="bed-card"
                    :class="{ 
                      'bed-fully-occupied': bedGroup.isFullyOccupied,
                      'bed-available': !bedGroup.isFullyOccupied
                    }"
                  >
                    <!-- 删除按钮 -->
                    <div class="bed-delete-btn" @click.stop="handleDeleteBedGroup(bedGroup)">
                      <Icon icon="ep:delete" :size="18" />
                    </div>
                    
                    <div class="bed-card-content" @click="handleBedGroupClick(bedGroup)">
                      <!-- 床位头部 -->
                      <div class="bed-header">
                        <div class="bed-title">
                          <div class="bed-no">{{ bedGroup.bedNo }}</div>
                          <div class="bed-subtitle" :class="{ 'bed-fully-text': bedGroup.isFullyOccupied }">
                            {{ bedGroup.isFullyOccupied ? '已满' : bedGroup.beds.length + '个铺位' }}
                          </div>
                        </div>
                      </div>
                      
                      <!-- 铺位列表 -->
                      <div class="bed-positions">
                        <div v-for="bed in bedGroup.beds" :key="bed.id" class="bed-position-item" :class="`position-${bed.position}`">
                          <div class="position-info">
                            <span class="position-label">
                              {{ getPositionLabel(bed.position) }}
                            </span>
                          </div>
                          <div class="position-status">
                            <span v-if="bed.status === BED_STATUS.VACANT" class="status-text status-available">空闲</span>
                            <span v-else-if="bed.status === BED_STATUS.OCCUPIED" class="status-text status-occupied">{{ bed.currentResidentName || '已入住' }}</span>
                            <span v-else-if="bed.status === BED_STATUS.DIRTY" class="status-text status-dirty">待打扫</span>
                            <span v-else-if="bed.status === BED_STATUS.RESERVED" class="status-text status-reserved">已预订</span>
                            <span v-else class="status-text status-disabled">停用</span>
                          </div>
                        </div>
                      </div>

                      <!-- 快捷操作 -->
                      <div class="bed-actions">
                        <el-button 
                          :type="bedGroup.isFullyOccupied ? 'info' : 'primary'"
                          :disabled="bedGroup.isFullyOccupied"
                          size="small" 
                          round
                          @click.stop="handleQuickCheckIn(bedGroup)"
                        >
                          入住
                        </el-button>
                        <el-button 
                          v-if="bedGroup.hasDirty"
                          type="success"
                          size="small" 
                          round
                          @click.stop="handleQuickMarkCleaned(bedGroup)"
                        >
                          打扫完成
                        </el-button>
                        <el-button 
                          :type="bedGroup.hasOccupied ? 'warning' : 'info'"
                          :disabled="!bedGroup.hasOccupied"
                          size="small" 
                          round
                          @click.stop="handleQuickCheckOut(bedGroup)"
                        >
                          离开
                        </el-button>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
            <el-empty v-if="allRoomsBedData.length === 0" description="该节点下暂无房间" />
          </div>
        </div>

        <!-- 房间床位网格 -->
        <div v-else-if="currentNode.type === 'room'" class="bed-grid">
          <el-row :gutter="20">
            <el-col v-for="bedGroup in groupedBedList" :key="bedGroup.bedNo" :xs="12" :sm="8" :md="6" :lg="6" :xl="4">
              <el-card
                shadow="hover"
                class="bed-card"
                :class="{ 
                  'bed-fully-occupied': bedGroup.isFullyOccupied,
                  'bed-available': !bedGroup.isFullyOccupied
                }"
              >
                <!-- 删除按钮 -->
                <div class="bed-delete-btn" @click.stop="handleDeleteBedGroup(bedGroup)">
                  <Icon icon="ep:delete" :size="18" />
                </div>
                
                <div class="bed-card-content" @click="handleBedGroupClick(bedGroup)">
                  <!-- 床位头部 -->
                  <div class="bed-header">
                    <div class="bed-title">
                      <div class="bed-no">{{ bedGroup.bedNo }}</div>
                      <div class="bed-subtitle" :class="{ 'bed-fully-text': bedGroup.isFullyOccupied }">
                        {{ bedGroup.isFullyOccupied ? '已满' : bedGroup.beds.length + '个铺位' }}
                      </div>
                    </div>
                  </div>
                  
                  <!-- 铺位列表 -->
                  <div class="bed-positions">
                    <div v-for="bed in bedGroup.beds" :key="bed.id" class="bed-position-item" :class="`position-${bed.position}`">
                      <div class="position-info">
                        <span class="position-label">
                          {{ getPositionLabel(bed.position) }}
                        </span>
                      </div>
                      <div class="position-status">
                        <span v-if="bed.status === BED_STATUS.VACANT" class="status-text status-available">空闲</span>
                        <span v-else-if="bed.status === BED_STATUS.OCCUPIED" class="status-text status-occupied">{{ bed.currentResidentName || '已入住' }}</span>
                        <span v-else-if="bed.status === BED_STATUS.DIRTY" class="status-text status-dirty">待打扫</span>
                        <span v-else-if="bed.status === BED_STATUS.RESERVED" class="status-text status-reserved">已预订</span>
                        <span v-else class="status-text status-disabled">停用</span>
                      </div>
                    </div>
                  </div>

                  <!-- 快捷操作 -->
                  <div class="bed-actions">
                    <el-button 
                      :type="bedGroup.isFullyOccupied ? 'info' : 'primary'"
                      :disabled="bedGroup.isFullyOccupied"
                      size="small" 
                      round
                      @click.stop="handleQuickCheckIn(bedGroup)"
                    >
                      入住
                    </el-button>
                    <el-button 
                      v-if="bedGroup.hasDirty"
                      type="success"
                      size="small" 
                      round
                      @click.stop="handleQuickMarkCleaned(bedGroup)"
                    >
                      打扫完成
                    </el-button>
                    <el-button 
                      :type="bedGroup.hasOccupied ? 'warning' : 'info'"
                      :disabled="!bedGroup.hasOccupied"
                      size="small" 
                      round
                      @click.stop="handleQuickCheckOut(bedGroup)"
                    >
                      离开
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-empty v-if="groupedBedList.length === 0" description="该房间暂无床位" />
        </div>

        <!-- 床位详情视图 -->
        <div v-else-if="currentNode.type === 'bed'" class="bed-detail-view">
          <div class="bed-detail-header">
            <h2>{{ currentBedGroup?.bedNo }}</h2>
            <el-button type="primary" @click="handleBackToRoom">
              <Icon icon="ep:back" /> 返回
            </el-button>
          </div>
          
          <el-table v-loading="bedPositionLoading" :data="currentBedGroup?.beds || []" border class="bed-position-table">
            <el-table-column label="铺位名称" width="100">
              <template #default="{ row }">
                {{ getPositionLabel(row.position) }}
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === BED_STATUS.VACANT ? 'success' : row.status === BED_STATUS.OCCUPIED ? 'warning' : row.status === BED_STATUS.DIRTY ? 'danger' : row.status === BED_STATUS.RESERVED ? 'info' : 'info'" size="small">
                  {{ row.status === BED_STATUS.VACANT ? '空闲' : row.status === BED_STATUS.OCCUPIED ? '已入住' : row.status === BED_STATUS.DIRTY ? '待打扫' : row.status === BED_STATUS.RESERVED ? '已预订' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="入住人" prop="currentResidentName" min-width="100" show-overflow-tooltip />
            <el-table-column label="入住时间" width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.currentCheckInTime) }}
              </template>
            </el-table-column>
            <el-table-column label="预计离开时间" width="160">
              <template #default="{ row }">
                <span v-if="row.currentCheckInTime">
                  {{ row.expectedCheckOutTime ? formatDateTime(row.expectedCheckOutTime) : '-' }}
                </span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right" align="center">
              <template #default="{ row }">
                <el-button v-if="row.status === BED_STATUS.VACANT" type="success" link size="small" @click="handleBedPositionCheckIn(row)">
                  入住
                </el-button>
                <el-button v-if="row.status === BED_STATUS.OCCUPIED" type="warning" link size="small" @click="handleBedPositionCheckOut(row)">
                  离开
                </el-button>
                <el-button v-if="row.status === BED_STATUS.DIRTY" type="success" link size="small" @click="handleBedPositionMarkCleaned(row)">
                  打扫完成
                </el-button>
                <el-button type="primary" link size="small" @click="handleViewOccupancyHistory(row)">
                  历史
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>
    </div>
  </div>

  <!-- 入住弹窗 -->
  <el-dialog v-model="checkInVisible" title="办理入住" width="500px" :close-on-click-modal="false">
    <el-form ref="checkInFormRef" :model="checkInForm" :rules="checkInRules" label-width="100px">
      <el-form-item label="床位" prop="bedDesc">
        <el-input v-model="checkInForm.bedDesc" disabled />
      </el-form-item>
      <el-form-item label="住宿人员" prop="residentId">
        <div style="display: flex; gap: 8px; width: 100%">
          <el-input v-model="checkInForm.residentName" placeholder="请点击直接登记添加住宿人员" disabled style="flex: 1" />
          <el-button type="primary" @click="openAddResident">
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
      <el-button @click="checkInVisible = false">取消</el-button>
      <el-button type="primary" @click="handleCheckIn">确定</el-button>
    </template>
  </el-dialog>

  <!-- 退房弹窗 -->
  <el-dialog v-model="checkOutVisible" title="办理退房" width="500px" :close-on-click-modal="false">
    <el-form ref="checkOutFormRef" :model="checkOutForm" label-width="100px">
      <el-form-item label="床位" required>
        <el-input v-model="checkOutForm.bedDesc" disabled />
      </el-form-item>
      <el-form-item label="当前住户">
        <el-input v-model="checkOutForm.residentName" disabled />
      </el-form-item>
      <el-form-item label="退房时间" prop="checkOutTime">
        <el-date-picker v-model="checkOutForm.checkOutTime" type="datetime" placeholder="选择退房时间" value-format="YYYY-MM-DD HH:mm:ss" class="w-100%" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="checkOutForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="checkOutVisible = false">取消</el-button>
      <el-button type="primary" @click="handleCheckOut">确定</el-button>
    </template>
  </el-dialog>

  <!-- 铺位离开弹窗 -->
  <el-dialog v-model="bedPositionCheckOutVisible" title="办理离开" width="500px" :close-on-click-modal="false">
    <el-form ref="bedPositionCheckOutFormRef" :model="bedPositionCheckOutForm" label-width="100px">
      <el-form-item label="铺位" required>
        <el-select v-model="bedPositionCheckOutForm.bedId" placeholder="请选择要离开的铺位" style="width: 100%" @change="handleBedPositionChange">
          <el-option 
            v-for="bed in availableCheckOutBeds" 
            :key="bed.id" 
            :label="`${bed.bedNo} - ${getPositionLabel(bed.position)} (${bed.currentResidentName})`" 
            :value="Number(bed.id)" 
          />
        </el-select>
      </el-form-item>
      <el-form-item label="当前住户">
        <el-input v-model="bedPositionCheckOutForm.residentName" disabled />
      </el-form-item>
      <el-form-item label="离开时间" prop="checkOutTime">
        <el-date-picker v-model="bedPositionCheckOutForm.checkOutTime" type="datetime" placeholder="选择离开时间" value-format="YYYY-MM-DD HH:mm:ss" class="w-100%" />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="bedPositionCheckOutForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="bedPositionCheckOutVisible = false">取消</el-button>
      <el-button type="primary" @click="handleBedPositionCheckOutSubmit">确定</el-button>
    </template>
  </el-dialog>

  <!-- 管理床位弹窗 -->
  <el-dialog v-model="manageBedsVisible" :title="`管理床位 - ${currentRoomInfo}`" width="800px" :close-on-click-modal="false">
    <div class="manage-beds-container">
      <div class="toolbar">
        <el-button type="primary" size="small" @click="handleAddBedInManage">
          <Icon icon="ep:plus" /> 新增床位
        </el-button>
      </div>
      <el-table v-loading="bedsLoading" :data="manageBedList" border>
        <el-table-column label="床位编号" prop="bedNo" width="150" />
        <el-table-column label="铺位类型" width="120">
          <template #default="{ row }">
            {{ getDictLabel(DICT_TYPE.FABAOSI_BED_POSITION, row.position) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === BED_STATUS.VACANT ? 'success' : row.status === BED_STATUS.OCCUPIED ? 'warning' : row.status === BED_STATUS.DIRTY ? 'danger' : row.status === BED_STATUS.RESERVED ? 'info' : 'info'" size="small">
              {{ row.status === BED_STATUS.VACANT ? '空闲' : row.status === BED_STATUS.OCCUPIED ? '在住' : row.status === BED_STATUS.DIRTY ? '待打扫' : row.status === BED_STATUS.RESERVED ? '已预订' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="当前住户" prop="currentResidentName" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.currentResidentId"
              type="info" 
              link 
              size="small" 
              @click="handleViewCurrentResident(row)"
            >
              <Icon icon="ep:view" /> 查看
            </el-button>
            <el-button 
              v-if="row.currentResidentId"
              type="warning" 
              link 
              size="small" 
              @click="handleCheckOutFromManage(row)"
            >
              <Icon icon="ep:switch-button" /> 退房
            </el-button>
            <el-button type="primary" link size="small" :disabled="row.status === BED_STATUS.OCCUPIED" @click="handleEditBedInManage(row)">
              <Icon icon="ep:edit" /> 编辑
            </el-button>
            <el-button type="danger" link size="small" :disabled="row.status === BED_STATUS.OCCUPIED" @click="handleDeleteBedInManage(row)">
              <Icon icon="ep:delete" /> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="manageBedList.length === 0 && !bedsLoading" description="该房间暂无床位" />
    </div>
  </el-dialog>

  <!-- 各类表单弹窗 -->
  <RoomTypeForm ref="roomTypeFormRef" @success="handleRefreshTree" />
  <BuildingForm ref="buildingFormRef" @success="handleRefreshTree" />
  <UnitForm ref="unitFormRef" @success="handleRefreshTree" />
  <RoomForm ref="roomFormRef" @success="handleRefreshTree" />
  <BedForm ref="bedFormRef" @success="handleRefreshTree" @refresh-beds="handleRefreshBeds" />

  <!-- 入住历史弹窗 -->
  <el-dialog v-model="occupancyHistoryVisible" :title="`${currentBedPositionLabel} - 入住历史`" width="900px" top="5vh">
    <div class="occupancy-history-container">
      <!-- 搜索栏 -->
      <div class="search-bar" style="margin-bottom: 16px; display: flex; flex-wrap: wrap; gap: 8px; align-items: center;">
        <el-input
          v-model="occupancyHistoryQuery.residentName"
          placeholder="请输入入住人姓名"
          clearable
          style="width: 200px;"
          @keyup.enter="handleSearchOccupancyHistory"
        />
        <el-date-picker
          v-model="occupancyHistoryQuery.checkInTime"
          type="daterange"
          range-separator="至"
          start-placeholder="入住开始"
          end-placeholder="入住结束"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
          style="width: 260px;"
        />
        <el-date-picker
          v-model="occupancyHistoryQuery.checkOutTime"
          type="daterange"
          range-separator="至"
          start-placeholder="退房开始"
          end-placeholder="退房结束"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
          style="width: 260px;"
        />
        <el-button type="primary" @click="handleSearchOccupancyHistory">
          <Icon icon="ep:search" /> 搜索
        </el-button>
        <el-button @click="handleResetOccupancyHistory">
          <Icon icon="ep:refresh" /> 重置
        </el-button>
      </div>
      
      <el-table v-loading="occupancyHistoryLoading" :data="occupancyHistoryList" border stripe>
        <el-table-column label="入住人" prop="residentName" min-width="120" show-overflow-tooltip />
        <el-table-column label="入住时间" min-width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.checkInTime) }}
          </template>
        </el-table-column>
        <el-table-column label="退房时间" min-width="180">
          <template #default="{ row }">
            {{ row.checkOutTime ? formatDateTime(row.checkOutTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'info'" size="small">
              {{ row.status === 0 ? '在住' : '已退' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewResidentDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <Pagination
          v-model:limit="occupancyHistoryQuery.pageSize"
          v-model:page="occupancyHistoryQuery.pageNo"
          :total="occupancyHistoryTotal"
          @pagination="loadOccupancyHistory"
        />
      </div>
    </div>
  </el-dialog>

  <!-- 住宿人员详情弹窗 -->
  <el-dialog v-model="residentDetailVisible" :title="residentDetailTitle" width="700px">
    <!-- 手动建档：显示住宿登记信息 -->
    <template v-if="residentDetailData.sourceType === 'MANUAL' || !residentDetailData.sourceType">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="姓名">{{ residentDetailData.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ residentDetailData.gender === 'MAN' ? '男' : residentDetailData.gender === 'WOMAN' ? '女' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="年龄">{{ residentDetailData.age || '-' }}</el-descriptions-item>
        <el-descriptions-item label="民族">{{ residentDetailData.nation || '-' }}</el-descriptions-item>
        <el-descriptions-item label="身份证号" :span="2">{{ residentDetailData.idCard || '-' }}</el-descriptions-item>
        <el-descriptions-item label="身份证有效期限" :span="2">{{ residentDetailData.idCardValidity || '-' }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ residentDetailData.birthDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="登记日期">{{ residentDetailData.registerDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ residentDetailData.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ getCategoryText(residentDetailData.category) }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ residentDetailData.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收缴火种">{{ residentDetailData.fireSeedCollection || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="residentDetailData.status === 'PENDING'" type="warning" size="small">待审核</el-tag>
          <el-tag v-else-if="residentDetailData.status === 'APPROVED'" type="success" size="small">已通过</el-tag>
          <el-tag v-else-if="residentDetailData.status === 'REJECTED'" type="danger" size="small">已拒绝</el-tag>
          <el-tag v-else-if="residentDetailData.status === 'CHECKED_IN'" type="primary" size="small">已入住</el-tag>
          <el-tag v-else-if="residentDetailData.status === 'CHECKED_OUT'" type="info" size="small">已离开</el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="当前床位" :span="2">{{ residentDetailData.currentBedDesc || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入住开始时间">{{ residentDetailData.liveBeginDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入住离开时间">{{ residentDetailData.liveEndDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="来源">
          {{ residentDetailData.sourceType === 'ACTIVITY' ? '活动报名' : residentDetailData.sourceType === 'MANUAL' ? '手动建档' : '手工录入' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ residentDetailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </template>

    <!-- 活动报名/住宿申请：显示移动端注册信息 -->
    <template v-else>
      <el-alert v-if="residentDetailData.appUserDetail" :title="'来源：' + (residentDetailData.sourceType === 'ACTIVITY' ? '活动报名' : '住宿申请')" type="info" :closable="false" show-icon class="mb-15px" />
      <el-alert v-else title="未找到移动端注册信息" type="warning" :closable="false" show-icon class="mb-15px" />
      
      <template v-if="residentDetailData.appUserDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户ID">{{ residentDetailData.appUserDetail.id || '-' }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ residentDetailData.appUserDetail.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号" :span="2">{{ residentDetailData.appUserDetail.mobile || '-' }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ residentDetailData.appUserDetail.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="性别">
            {{ residentDetailData.appUserDetail.gender === 'male' ? '男' : residentDetailData.appUserDetail.gender === 'female' ? '女' : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="出生年月日">{{ residentDetailData.appUserDetail.birthday || '-' }}</el-descriptions-item>
          <el-descriptions-item label="文化程度">{{ getEducationText(residentDetailData.appUserDetail.education) }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">{{ residentDetailData.appUserDetail.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="学佛经历" :span="2">{{ residentDetailData.appUserDetail.buddhistExperience || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核状态">
            <el-tag v-if="residentDetailData.appUserDetail.auditStatus === 'PENDING'" type="warning" size="small">待审核</el-tag>
            <el-tag v-else-if="residentDetailData.appUserDetail.auditStatus === 'APPROVED'" type="success" size="small">已通过</el-tag>
            <el-tag v-else-if="residentDetailData.appUserDetail.auditStatus === 'REJECTED'" type="danger" size="small">已拒绝</el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="用户状态">
            <el-tag v-if="residentDetailData.appUserDetail.status === 'NORMAL'" type="success" size="small">正常</el-tag>
            <el-tag v-else-if="residentDetailData.appUserDetail.status === 'DISABLED'" type="danger" size="small">禁用</el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间" :span="2">{{ formatDateTime(residentDetailData.appUserDetail.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </template>

    <template #footer>
      <el-button @click="residentDetailVisible = false">关 闭</el-button>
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
              <el-option label="不限" value="NOLIMIT" />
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
            <el-select v-model="addResidentForm.nation" placeholder="请选择民族" filterable style="width: 100%">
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
              v-model="addResidentForm.birthDate"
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
            <el-input v-model="addResidentForm.nativePlace" placeholder="请输入籍贯" />
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="登记日期" prop="registerDate">
            <el-date-picker
              v-model="addResidentForm.registerDate"
              type="date"
              placeholder="选择登记日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分类" prop="category">
            <el-select v-model="addResidentForm.category" placeholder="请选择分类" style="width: 100%">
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
        <el-input v-model="addResidentForm.address" placeholder="请输入地址" type="textarea" :rows="2" />
      </el-form-item>
      
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="身份证有效期限" prop="idCardValidity">
            <el-input v-model="addResidentForm.idCardValidity" placeholder="例：2020.01.01-2030.01.01" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="收缴火种" prop="fireSeedCollection">
            <el-select v-model="addResidentForm.fireSeedCollection" placeholder="请选择" style="width: 100%">
              <el-option label="有" value="有" />
              <el-option label="无" value="无" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <el-form-item label="备注" prop="remark">
        <el-input v-model="addResidentForm.remark" type="textarea" :rows="3" placeholder="请输入备注" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="addResidentVisible = false">取消</el-button>
      <el-button type="primary" @click="handleAddResident">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { DICT_TYPE, getDictLabel } from '@/utils/dict'
import { RoomTypeApi, RoomTypeVO } from '@/api/fabaosi/accommodation/roomtype'
import { BuildingApi, BuildingVO } from '@/api/fabaosi/accommodation/building'
import { UnitApi, UnitVO } from '@/api/fabaosi/accommodation/unit'
import { RoomApi, RoomVO } from '@/api/fabaosi/accommodation/room'
import { BedApi, BedVO, BED_STATUS, BED_POSITION } from '@/api/fabaosi/accommodation/bed'
import { ResidentApi } from '@/api/fabaosi/accommodation/resident'
import { BedOccupancyApi, BedOccupancyVO } from '@/api/fabaosi/accommodation/occupancy'
import { ElMessage, ElMessageBox } from 'element-plus'
import RoomTypeForm from './RoomTypeForm.vue'
import BuildingForm from './BuildingForm.vue'
import UnitForm from './UnitForm.vue'
import RoomForm from './RoomForm.vue'
import BedForm from './BedForm.vue'

defineOptions({ name: 'FabaosiAccommodation' })

const message = useMessage()

// 使用统一枚举（从 bed.ts 导入）
// BED_STATUS, BED_POSITION 已在 API 类型文件中定义

// 铺位位置枚举（从 bed.ts 导入）

// 树形数据
const treeLoading = ref(false)
const treeData = ref<any[]>([])
const treeProps = {
  children: 'children',
  label: 'label'
}

// 当前选中节点
const currentNode = ref<any>(null)
const currentTitle = ref('床位视图')

// 床位列表
const bedList = ref<BedVO[]>([])
const currentBed = ref<BedVO | null>(null)
const currentBedStatus = ref<string>(BED_STATUS.VACANT)
const currentBedGroup = ref<any>(null)
const bedPositionLoading = ref(false)
const previousNode = ref<any>(null) // 保存上一个节点，用于返回

// 统计数据
const statistics = reactive({
  totalBeds: 0,
  occupiedBeds: 0,
  vacantBeds: 0,
  maleCount: 0,
  femaleCount: 0
})

// 床位分组类型
interface BedGroupData {
  bedNo: string
  beds: BedVO[]
  isFullyOccupied: boolean
  hasOccupied: boolean
  hasDirty: boolean
}

// 房间床位数据类型
interface RoomBedData {
  room: any
  roomPath: string
  groupedBeds: BedGroupData[]
}

// 所有房间的床位数据
const allRoomsBedData = ref<RoomBedData[]>([])

// 入住历史相关
const occupancyHistoryVisible = ref(false)
const occupancyHistoryLoading = ref(false)
const occupancyHistoryList = ref<BedOccupancyVO[]>([])
const occupancyHistoryTotal = ref(0)
const currentBedPositionLabel = ref('')
const occupancyHistoryQuery = reactive({
  pageNo: 1,
  pageSize: 10,
  bedId: undefined as number | undefined,
  residentName: undefined as string | undefined,
  checkInTime: undefined as string[] | undefined,
  checkOutTime: undefined as string[] | undefined
})

// 住宿人员详情相关
const residentDetailVisible = ref(false)
const residentDetailTitle = ref('住宿人员信息')
const residentDetailData = ref<any>({})

// 新增住宿人员相关
const addResidentVisible = ref(false)
const addResidentFormRef = ref()
const addResidentForm = reactive({
  name: '',
  gender: 'MAN',
  idCard: '',
  phone: '',
  nation: '',
  nativePlace: '',
  birthDate: '',
  address: '',
  idCardValidity: '',
  fireSeedCollection: '',
  registerDate: '',
  category: 'jushi',
  remark: ''
})
const addResidentRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

// 床位分组（按床号分组）
const groupedBedList = computed(() => {
  const groups: Record<string, { bedNo: string; beds: BedVO[]; isFullyOccupied: boolean; hasOccupied: boolean; hasDirty: boolean }> = {}
  
  bedList.value.forEach(bed => {
    if (!groups[bed.bedNo!]) {
      groups[bed.bedNo!] = {
        bedNo: bed.bedNo!,
        beds: [],
        isFullyOccupied: false,
        hasOccupied: false,
        hasDirty: false
      }
    }
    groups[bed.bedNo!].beds.push(bed)
  })
  
  // 按创建时间升序排序（早的在前）
  const sortedGroups = Object.values(groups).sort((a, b) => {
    const timeA = a.beds[0]?.createTime ? new Date(a.beds[0].createTime).getTime() : 0
    const timeB = b.beds[0]?.createTime ? new Date(b.beds[0].createTime).getTime() : 0
    return timeA - timeB
  })
  
  // 每个床位组内的铺位按position排序（上铺在上，下铺在下）
  sortedGroups.forEach(group => {
    group.beds.sort((a, b) => {
      const posOrder: Record<string, number> = {
        [BED_POSITION.UPPER]: 3,
        [BED_POSITION.MIDDLE]: 2,
        [BED_POSITION.LOWER]: 1,
        [BED_POSITION.DEFAULT]: 0
      }
      const posA = posOrder[String(a.position)] || 0
      const posB = posOrder[String(b.position)] || 0
      return posB - posA // 降序：上铺 > 中铺 > 下铺
    })
  })
  
  // 判断占用状态
  sortedGroups.forEach(group => {
    group.isFullyOccupied = group.beds.every(bed => bed.status === BED_STATUS.OCCUPIED)
    group.hasOccupied = group.beds.some(bed => bed.status === BED_STATUS.OCCUPIED)
    group.hasDirty = group.beds.some(bed => bed.status === BED_STATUS.DIRTY)
  })
  
  return sortedGroups
})

// 表单ref
const roomTypeFormRef = ref()
const buildingFormRef = ref()
const unitFormRef = ref()
const roomFormRef = ref()
const bedFormRef = ref()

// 管理床位相关
const manageBedsVisible = ref(false)
const manageBedList = ref<BedVO[]>([])
const bedsLoading = ref(false)
const currentRoomInfo = ref('')
const currentRoomId = ref<number>(0)

// 加载树形数据
const loadTree = async () => {
  treeLoading.value = true
  try {
    const roomTypes = await RoomTypeApi.getPage({ pageNo: 1, pageSize: 200 })
    treeData.value = await buildTree(roomTypes.list)
  } finally {
    treeLoading.value = false
  }
}

// 构建树形结构（只显示到房间级别）
const buildTree = async (roomTypes: RoomTypeVO[]) => {
  const nodes: any[] = []
  for (const rt of roomTypes) {
    const node: any = {
      id: `rt_${rt.id}`,
      type: 'roomType',
      label: rt.name,
      icon: 'ep:office-building',
      status: rt.status,
      data: rt,
      children: []
    }

    // 加载楼栋
    const buildings = await BuildingApi.getPage({ pageNo: 1, pageSize: 200, roomTypeId: rt.id })
    for (const b of buildings.list) {
      const bNode: any = {
        id: `b_${b.id}`,
        type: 'building',
        label: b.name,
        icon: 'ep:house',
        status: b.status,
        data: b,
        children: []
      }

      // 加载单元
      const units = await UnitApi.getPage({ pageNo: 1, pageSize: 200, buildingId: b.id })
      for (const u of units.list) {
        const uNode: any = {
          id: `u_${u.id}`,
          type: 'unit',
          label: u.name,
          icon: 'ep:menu',
          status: u.status,
          data: u,
          children: []
        }

        // 加载房间（不再加载床位）
        const rooms = await RoomApi.getPage({ pageNo: 1, pageSize: 200, unitId: u.id })
        for (const r of rooms.list) {
          const rNode: any = {
            id: `r_${r.id}`,
            type: 'room',
            label: r.roomNo,
            icon: 'ep:door',
            status: r.status,
            data: r,
            children: []
            // 不再加载床位子节点
          }

          uNode.children.push(rNode)
        }

        bNode.children.push(uNode)
      }

      node.children.push(bNode)
    }

    nodes.push(node)
  }
  return nodes
}

// 点击树节点
const handleNodeClick = async (data: any) => {
  currentNode.value = data

  if (data.type === 'room') {
    currentTitle.value = `房间 ${data.data.roomNo} - 床位视图`
    const beds = await BedApi.getPage({ pageNo: 1, pageSize: 200, roomId: data.data.id })
    bedList.value = beds.list
  } else if (data.type === 'bed') {
    // 床位详情视图（从床位卡片点击进入）
    currentTitle.value = data.label
  } else {
    // 非房间节点：显示统计信息和所有下级房间的床位
    currentTitle.value = data.label
    bedList.value = []
    currentBed.value = null
    
    // 获取该节点下所有房间及其床位数据
    await loadAllRoomsBedData(data)
  }
}

// 点击床位卡片（床位组）
const handleBedGroupClick = async (bedGroup: any) => {
  // 保存当前节点为上一个节点
  previousNode.value = { ...currentNode.value }
  
  // 重新从API获取床位的最新数据，确保包含所有字段
  let roomId = 0
  
  // 尝试从不同来源获取roomId
  if (currentNode.value && currentNode.value.type === 'room') {
    // 从房间节点获取
    roomId = currentNode.value.data.id
  } else if (bedGroup.roomId) {
    // 从床位组对象中获取（allRoomsBedData中的床位组应该包含roomId）
    roomId = bedGroup.roomId
  } else if (currentNode.value && currentNode.value.data && currentNode.value.data.roomId) {
    // 从当前节点数据中获取
    roomId = currentNode.value.data.roomId
  }
  
  if (roomId > 0) {
    const beds = await BedApi.getPage({ pageNo: 1, pageSize: 200, roomId: roomId })
    
    // 过滤出当前床位组的铺位
    const updatedBeds = beds.list.filter(bed => bed.bedNo === bedGroup.bedNo)
    
    // 按position排序
    updatedBeds.sort((a, b) => {
      const posOrder: Record<string, number> = {
        [BED_POSITION.UPPER]: 3,
        [BED_POSITION.MIDDLE]: 2,
        [BED_POSITION.LOWER]: 1,
        [BED_POSITION.DEFAULT]: 0
      }
      const posA = posOrder[String(a.position)] || 0
      const posB = posOrder[String(b.position)] || 0
      return posB - posA
    })
    
    // 更新床位组数据
    currentBedGroup.value = {
      bedNo: bedGroup.bedNo,
      beds: updatedBeds,
      isFullyOccupied: updatedBeds.every(bed => bed.status === BED_STATUS.OCCUPIED),
      hasOccupied: updatedBeds.some(bed => bed.status === BED_STATUS.OCCUPIED),
      roomId: roomId
    }
  } else {
    // 如果无法获取roomId，使用原有数据
    currentBedGroup.value = bedGroup
  }
  
  currentNode.value = { type: 'bed', data: currentBedGroup.value }
  currentTitle.value = `床位 ${bedGroup.bedNo} - 详情`
}

// 返回房间视图
const handleBackToRoom = async () => {
  // 返回到上一个节点（房间视图）
  if (previousNode.value) {
    currentNode.value = previousNode.value
    previousNode.value = null
    currentBedGroup.value = null
    
    // 重新加载房间数据
    if (currentNode.value && currentNode.value.type === 'room') {
      currentTitle.value = `房间 ${currentNode.value.data.roomNo} - 床位视图`
      const beds = await BedApi.getPage({ pageNo: 1, pageSize: 200, roomId: currentNode.value.data.id })
      bedList.value = beds.list
    }
  } else {
    // 如果没有上一个节点，重置
    currentNode.value = null
    currentTitle.value = '床位视图'
    currentBedGroup.value = null
  }
}

// 查看入住历史
const handleViewOccupancyHistory = async (bed: BedVO) => {
  // 设置当前铺位标签
  currentBedPositionLabel.value = getPositionLabel(bed.position)
  
  // 设置查询条件
  occupancyHistoryQuery.bedId = bed.id
  occupancyHistoryQuery.pageNo = 1
  
  // 打开弹窗
  occupancyHistoryVisible.value = true
  
  // 加载数据
  await loadOccupancyHistory()
}

// 查看住宿人员详情
const handleViewResidentDetail = async (row: BedOccupancyVO) => {
  if (!row.residentId) {
    ElMessage.warning('该记录没有关联住宿人员信息')
    return
  }
  
  try {
    const data = await ResidentApi.get(row.residentId)
    residentDetailData.value = data
    
    // 根据来源设置不同的标题
    if (data.sourceType === 'MANUAL' || !data.sourceType) {
      residentDetailTitle.value = '住宿登记信息'
    } else if (data.sourceType === 'ACTIVITY') {
      residentDetailTitle.value = '活动报名用户信息'
    } else {
      residentDetailTitle.value = '住宿申请用户信息'
    }
    
    residentDetailVisible.value = true
  } catch (error) {
    ElMessage.error('获取住宿人员详情失败')
  }
}

// 获取文化程度文本
const getEducationText = (education: string) => {
  if (!education) return '-'
  const educationMap: Record<string, string> = {
    'primary': '小学',
    'junior': '初中',
    'senior': '高中',
    'college': '大专',
    'bachelor': '本科',
    'master': '硕士',
    'doctor': '博士',
    'other': '其他'
  }
  return educationMap[education] || education
}

// 获取分类文本
const getCategoryText = (category: string) => {
  if (!category) return '-'
  const categoryMap: Record<string, string> = {
    'fashi': '法师',
    'jushi': '居士',
    'yigong': '义工',
    'fangke': '访客',
    'qita': '其他'
  }
  return categoryMap[category] || category
}

// 加载入住历史
const loadOccupancyHistory = async () => {
  occupancyHistoryLoading.value = true
  try {
    const data = await BedOccupancyApi.getPage(occupancyHistoryQuery)
    occupancyHistoryList.value = data.list
    occupancyHistoryTotal.value = data.total
  } finally {
    occupancyHistoryLoading.value = false
  }
}

// 搜索入住历史
const handleSearchOccupancyHistory = () => {
  occupancyHistoryQuery.pageNo = 1
  loadOccupancyHistory()
}

// 重置入住历史搜索
const handleResetOccupancyHistory = () => {
  occupancyHistoryQuery.residentName = undefined
  occupancyHistoryQuery.checkInTime = undefined
  occupancyHistoryQuery.checkOutTime = undefined
  occupancyHistoryQuery.pageNo = 1
  loadOccupancyHistory()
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

// 打开新增住宿人员弹窗
const openAddResident = () => {
  // 重置表单
  addResidentForm.name = ''
  
  // 根据当前床位的性别设置默认值
  if (currentBed.value?.gender) {
    // 如果床位有性别限制，使用该性别
    addResidentForm.gender = currentBed.value.gender
  } else {
    // 否则默认为男
    addResidentForm.gender = 'MAN'
  }
  
  addResidentForm.idCard = ''
  addResidentForm.phone = ''
  addResidentForm.nation = ''
  addResidentForm.nativePlace = ''
  addResidentForm.birthDate = ''
  addResidentForm.address = ''
  addResidentForm.idCardValidity = ''
  addResidentForm.fireSeedCollection = ''
  addResidentForm.registerDate = new Date().toISOString().split('T')[0]  // 默认今天
  addResidentForm.category = '居士'
  addResidentForm.remark = ''
  
  // 打开弹窗
  addResidentVisible.value = true
}

// 处理新增住宿人员
const handleAddResident = async () => {
  // 验证表单
  await addResidentFormRef.value.validate()
  
  try {
    // 调用API创建人员
    const result = await ResidentApi.create(addResidentForm)
    ElMessage.success('添加成功')
    
    // 关闭弹窗
    addResidentVisible.value = false
    
    // 回显到入住弹窗的住宿人员字段
    const residentName = addResidentForm.name
    // ResidentApi.create 可能返回 id 或整个对象，兼容处理
    const residentId = typeof result === 'number' ? result : (result as any)?.id
    
    if (residentId) {
      checkInForm.residentId = Number(residentId)
      checkInForm.residentName = residentName
    } else {
      // 如果返回格式不同，通过查询列表来获取新建的ID
      const residents = await ResidentApi.getPage({ pageNo: 1, pageSize: 200 })
      const newResident = residents.list.find(r => r.name === addResidentForm.name)
      if (newResident) {
        checkInForm.residentId = Number(newResident.id)
        checkInForm.residentName = residentName
      }
    }
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 获取铺位图标
const getPositionIcon = (position: number | undefined) => {
  if (position === 1) return 'ep:bottom-left' // 下铺
  if (position === 2) return 'ep:menu' // 中铺
  if (position === 3) return 'ep:top-left' // 上铺
  return 'ep:avatar'
}

// 获取铺位标签
const getPositionLabel = (position: string | undefined) => {
  if (position === BED_POSITION.LOWER) return '下铺'
  if (position === BED_POSITION.MIDDLE) return '中铺'
  if (position === BED_POSITION.UPPER) return '上铺'
  if (position === BED_POSITION.DEFAULT) return '铺位'
  return '铺位'
}

// 获取状态类型
const getStatusType = (status: number | undefined) => {
  if (status === 0) return 'success' // 空闲
  if (status === 1) return 'warning' // 占用
  return 'info' // 停用
}

// 获取状态文本
const getStatusText = (bed: BedVO, status: number | undefined) => {
  if (status === 0) return '空闲'
  if (status === 1) return bed.currentResidentName || '占用'
  return '停用'
}

// 快捷入住
const handleQuickCheckIn = (bedGroup: any) => {
  // 找到第一个空闲的铺位
  const availableBed = bedGroup.beds.find((bed: BedVO) => bed.status === BED_STATUS.VACANT)
  if (availableBed) {
    // 设置当前床位信息，但不触发床位详情显示
    currentBed.value = availableBed
    currentBedStatus.value = BED_STATUS.VACANT
    // 直接打开入住弹窗
    openCheckIn()
  }
}

// 快捷离开
const handleQuickCheckOut = (bedGroup: any) => {
  // 设置当前床位组
  currentBedGroup.value = bedGroup
  
  // 过滤出已入住的铺位
  availableCheckOutBeds.value = bedGroup.beds.filter((bed: BedVO) => bed.status === BED_STATUS.OCCUPIED)
  
  if (availableCheckOutBeds.value.length === 0) {
    ElMessage.warning('该床位没有可离开的铺位')
    return
  }
  
  // 默认选择第一个已入住的铺位
  const firstBed = availableCheckOutBeds.value[0]
  bedPositionCheckOutForm.bedId = firstBed.id!
  bedPositionCheckOutForm.bedDesc = `${firstBed.bedNo} - ${getPositionLabel(firstBed.position)}`
  bedPositionCheckOutForm.residentName = firstBed.currentResidentName || ''
  
  // 设置默认离开时间为当前时间
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  bedPositionCheckOutForm.checkOutTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  bedPositionCheckOutForm.remark = ''
  
  bedPositionCheckOutVisible.value = true
}

// 快捷打扫完成
const handleQuickMarkCleaned = async (bedGroup: any) => {
  // 过滤出待打扫的铺位
  const dirtyBeds = bedGroup.beds.filter((bed: BedVO) => bed.status === BED_STATUS.DIRTY)
  
  if (dirtyBeds.length === 0) {
    ElMessage.warning('该床位没有需要打扫的铺位')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确认将${dirtyBeds.length}个铺位标记为打扫完成？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    // 批量标记打扫完成
    for (const bed of dirtyBeds) {
      await BedApi.markCleaned(bed.id!)
    }
    
    ElMessage.success('打扫完成')
    
    // 刷新床位列表
    await refreshBedListAfterOperation()
  } catch (e) {
    // 用户取消或错误处理
  }
}

// 删除床位组（整个床位）
const handleDeleteBedGroup = async (bedGroup: any) => {
  // 检查是否所有铺位都空闲
  const hasOccupied = bedGroup.beds.some((bed: BedVO) => bed.status === BED_STATUS.OCCUPIED)
  
  if (hasOccupied) {
    ElMessage.warning('该床位有铺位已入住，无法删除')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确认删除"${bedGroup.bedNo}"的所有铺位吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 批量删除所有铺位
    const bedIds = bedGroup.beds.map((bed: BedVO) => bed.id).filter((id: any) => id)
    if (bedIds.length > 0) {
      await BedApi.deleteList(bedIds)
    }
    
    ElMessage.success('删除成功')
    // 刷新床位列表
    await refreshCurrentRoomBeds()
  } catch (e) {
    // 用户取消或错误处理
  }
}

// 刷新当前房间的床位列表
const refreshCurrentRoomBeds = async () => {
  if (currentNode.value && currentNode.value.type === 'room') {
    const beds = await BedApi.getPage({ 
      pageNo: 1, 
      pageSize: 200, 
      roomId: currentNode.value.data.id 
    })
    bedList.value = beds.list
  } else if (currentNode.value && (currentNode.value.type === 'building' || currentNode.value.type === 'unit')) {
    // 楼栋或单元节点：刷新所有房间床位数据
    await loadAllRoomsBedData(currentNode.value)
  }
}

// 操作后刷新床位列表（入住/离开后调用）
const refreshBedListAfterOperation = async () => {
  // 判断当前视图
  if (currentNode.value?.type === 'room') {
    // 床位列表视图：刷新整个房间的床位列表
    await refreshCurrentRoomBeds()
  } else if (currentNode.value?.type === 'bed' && previousNode.value?.type === 'room') {
    // 床位详情视图：刷新当前床位组和床位列表
    const roomId = previousNode.value.data.id
    const beds = await BedApi.getPage({ 
      pageNo: 1, 
      pageSize: 200, 
      roomId: roomId 
    })
    
    // 更新床位列表
    bedList.value = [...beds.list]
    
    // 更新当前床位组数据
    if (currentBedGroup.value) {
      const updatedBedGroup = beds.list.filter(bed => bed.bedNo === currentBedGroup.value?.bedNo)
      if (updatedBedGroup.length > 0) {
        // 重新排序
        updatedBedGroup.sort((a, b) => {
          const posOrder: Record<string, number> = {
            [BED_POSITION.UPPER]: 3,
            [BED_POSITION.MIDDLE]: 2,
            [BED_POSITION.LOWER]: 1,
            [BED_POSITION.DEFAULT]: 0
          }
          const posA = posOrder[String(a.position)] || 0
          const posB = posOrder[String(b.position)] || 0
          return posB - posA
        })
        // 强制更新床位组数据
        currentBedGroup.value.beds = [...updatedBedGroup]
      }
    }
  } else if (currentNode.value && (currentNode.value.type === 'building' || currentNode.value.type === 'unit' || currentNode.value.type === 'roomType')) {
    // 楼栋/单元/房型视图：刷新所有房间的床位数据
    await loadAllRoomsBedData(currentNode.value)
  }
}

// 点击床位卡片
const handleBedClick = async (bed: BedVO) => {
  const bedData = await BedApi.get(bed.id!)
  currentBed.value = bedData
  currentBedStatus.value = bedData.status || 0
  currentNode.value = { type: 'bed', data: bedData }
  currentTitle.value = `床位 ${bed.bedNo} - 详情`
}

// 加载所有房间的床位数据（用于非房间节点）
const loadAllRoomsBedData = async (nodeData: any) => {
  allRoomsBedData.value = []
  
  // 重置统计
  statistics.totalBeds = 0
  statistics.occupiedBeds = 0
  statistics.vacantBeds = 0
  statistics.maleCount = 0
  statistics.femaleCount = 0
  
  // 先查询当前节点本身的直接挂载床位（如果是 building/unit）
  let directBeds: any[] = []
  if (nodeData.type === 'building') {
    const result = await BedApi.getPage({ 
      pageNo: 1, pageSize: 200, 
      parentType: 'BUILDING', parentId: nodeData.data.id 
    })
    directBeds = result.list
    if (directBeds.length > 0) {
      const groupedBeds = groupBedsByBedNo(directBeds)
      allRoomsBedData.value.push({
        room: { id: nodeData.data.id, roomNo: nodeData.data.name || nodeData.label, path: nodeData.label },
        roomPath: nodeData.label,
        groupedBeds: groupedBeds
      })
      // 统计
      directBeds.forEach((bed: any) => {
        statistics.totalBeds++
        if (bed.status === BED_STATUS.OCCUPIED) {
          statistics.occupiedBeds++
        } else if (bed.status === BED_STATUS.VACANT) {
          statistics.vacantBeds++
        }
      })
    }
  } else if (nodeData.type === 'unit') {
    const result = await BedApi.getPage({ 
      pageNo: 1, pageSize: 200, 
      parentType: 'UNIT', parentId: nodeData.data.id 
    })
    directBeds = result.list
    if (directBeds.length > 0) {
      const groupedBeds = groupBedsByBedNo(directBeds)
      allRoomsBedData.value.push({
        room: { id: nodeData.data.id, roomNo: nodeData.data.name || nodeData.label, path: nodeData.label },
        roomPath: nodeData.label,
        groupedBeds: groupedBeds
      })
      // 统计
      directBeds.forEach((bed: any) => {
        statistics.totalBeds++
        if (bed.status === BED_STATUS.OCCUPIED) {
          statistics.occupiedBeds++
        } else if (bed.status === BED_STATUS.VACANT) {
          statistics.vacantBeds++
        }
      })
    }
  }
  
  // 再收集所有子节点的床位
  const nodes = await collectAllNodesWithBeds(nodeData)
  
  for (const node of nodes) {
    if (node.beds && node.beds.length > 0) {
      // 避免重复添加当前节点（已在上面处理过）
      if ((nodeData.type === 'building' && node.type === 'building' && node.id === nodeData.data.id) ||
          (nodeData.type === 'unit' && node.type === 'unit' && node.id === nodeData.data.id)) {
        continue
      }
      
      const groupedBeds = groupBedsByBedNo(node.beds, node.id)
      allRoomsBedData.value.push({
        room: { id: node.id, roomNo: node.label, path: node.path },
        roomPath: node.path,
        groupedBeds: groupedBeds
      })
      
      // 统计
      node.beds.forEach((bed: any) => {
        statistics.totalBeds++
        if (bed.status === BED_STATUS.OCCUPIED) {
          statistics.occupiedBeds++
        } else if (bed.status === BED_STATUS.VACANT) {
          statistics.vacantBeds++
        }
      })
    }
  }
  
  // 统计男女数量
  await countMaleFemale()
}

// 递归收集所有节点及其床位
const collectAllNodesWithBeds = async (nodeData: any): Promise<Array<{
  id: number, 
  label: string, 
  path: string, 
  type: string,
  beds: any[]
}>> => {
  const nodes: Array<{id: number, label: string, path: string, type: string, beds: any[]}> = []
  
  // 获取当前节点的子节点（确保传递正确的path）
  const children = await getNodeChildren(nodeData)
  
  for (const child of children) {
    if (child.type === 'room') {
      // 房间节点：查询该房间的床位（parentType=ROOM）
      const bedsResult = await BedApi.getPage({ 
        pageNo: 1, pageSize: 200, 
        parentType: 'ROOM', parentId: child.data.id 
      })
      nodes.push({
        id: child.data.id,
        label: child.data.roomNo || child.label,
        path: child.path,
        type: 'room',
        beds: bedsResult.list
      })
    } else if (child.type === 'building') {
      // 楼栋节点：查询直接挂载的床位 + 递归子节点
      const childNodes = await collectAllNodesWithBeds(child)
      nodes.push(...childNodes)
      
      // 查询直接挂载到楼栋的床位
      const directBeds = await BedApi.getPage({ 
        pageNo: 1, pageSize: 200, 
        parentType: 'BUILDING', parentId: child.data.id 
      })
      if (directBeds.list.length > 0) {
        nodes.push({
          id: child.data.id,
          label: child.data.name || child.label,
          path: child.path,
          type: 'building',
          beds: directBeds.list
        })
      }
    } else if (child.type === 'unit') {
      // 单元节点：查询直接挂载的床位 + 递归子节点
      const childNodes = await collectAllNodesWithBeds(child)
      nodes.push(...childNodes)
      
      // 查询直接挂载到单元的床位
      const directBeds = await BedApi.getPage({ 
        pageNo: 1, pageSize: 200, 
        parentType: 'UNIT', parentId: child.data.id 
      })
      if (directBeds.list.length > 0) {
        nodes.push({
          id: child.data.id,
          label: child.data.name || child.label,
          path: child.path,
          type: 'unit',
          beds: directBeds.list
        })
      }
    } else {
      // 其他节点（如roomType）：递归子节点
      const childNodes = await collectAllNodesWithBeds(child)
      nodes.push(...childNodes)
    }
  }
  
  return nodes
}

// 获取节点的下级
const getNodeChildren = async (nodeData: any): Promise<any[]> => {
  const children: any[] = []
  
  // 从树形数据中查找该节点的下级
  const findNode = (nodes: any[], targetId: any, targetType: string): any | null => {
    for (const node of nodes) {
      if (node.id === targetId && node.type === targetType) {
        return node
      }
      if (node.children) {
        const found = findNode(node.children, targetId, targetType)
        if (found) return found
      }
    }
    return null
  }
  
  const treeNode = findNode(treeData.value, nodeData.id, nodeData.type)
  
  if (treeNode && treeNode.children) {
    for (const child of treeNode.children) {
      children.push({
        ...child,
        path: nodeData.path ? `${nodeData.path} / ${child.label}` : child.label
      })
    }
  }
  
  return children
}

// 按床号分组床位
const groupBedsByBedNo = (beds: BedVO[], roomId?: number) => {
  const groups: Record<string, {
    bedNo: string,
    beds: BedVO[],
    isFullyOccupied: boolean,
    hasOccupied: boolean,
    hasDirty: boolean,
    roomId?: number
  }> = {}
  
  beds.forEach(bed => {
    if (!groups[bed.bedNo!]) {
      groups[bed.bedNo!] = {
        bedNo: bed.bedNo!,
        beds: [],
        isFullyOccupied: false,
        hasOccupied: false,
        hasDirty: false,
        roomId: roomId
      }
    }
    groups[bed.bedNo!].beds.push(bed)
  })
  
  // 排序和计算状态
  Object.values(groups).forEach(group => {
    group.beds.sort((a, b) => {
      const posOrder: Record<string, number> = {
        [BED_POSITION.UPPER]: 3,
        [BED_POSITION.MIDDLE]: 2,
        [BED_POSITION.LOWER]: 1,
        [BED_POSITION.DEFAULT]: 0
      }
      const posA = posOrder[String(a.position)] || 0
      const posB = posOrder[String(b.position)] || 0
      return posB - posA
    })
    
    group.isFullyOccupied = group.beds.every(bed => bed.status === BED_STATUS.OCCUPIED)
    group.hasOccupied = group.beds.some(bed => bed.status === BED_STATUS.OCCUPIED)
    group.hasDirty = group.beds.some(bed => bed.status === BED_STATUS.DIRTY)
  })
  
  // 按创建时间升序排序（早的在前）
  const sortedGroups = Object.values(groups).sort((a, b) => {
    const timeA = a.beds[0]?.createTime ? new Date(a.beds[0].createTime).getTime() : 0
    const timeB = b.beds[0]?.createTime ? new Date(b.beds[0].createTime).getTime() : 0
    return timeA - timeB
  })
  
  return sortedGroups
}

// 统计男女数量
const countMaleFemale = async () => {
  // 获取所有住宿人员
  const residents = await ResidentApi.getPage({ pageNo: 1, pageSize: 200 })
  
  // 获取所有床位ID（用于过滤）
  const allBedIds = new Set<number>()
  
  // 收集直接挂载的床位ID
  if (allRoomsBedData.value.length > 0) {
    allRoomsBedData.value.forEach(roomData => {
      roomData.groupedBeds.forEach(group => {
        group.beds.forEach(bed => {
          if (bed.id) {
            allBedIds.add(bed.id)
          }
        })
      })
    })
  }
  
  // 统计已入住的人员性别（只统计当前层级下的床位）
  residents.list.forEach(resident => {
    if (resident.currentBedId && allBedIds.has(resident.currentBedId)) {
      // resident.gender: 0=男, 1=女
      if (resident.gender === 0) {
        statistics.maleCount++
      } else if (resident.gender === 1) {
        statistics.femaleCount++
      }
    }
  })
}

// 刷新树
const handleRefreshTree = () => {
  loadTree()
}

// 刷新床位列表（用于新增/编辑床位后）
const handleRefreshBeds = async () => {
  // 刷新树形结构
  await handleRefreshTree()
  
  // 如果当前选中的是房间、楼栋或单元，则刷新当前视图
  if (currentNode.value && (currentNode.value.type === 'room' || currentNode.value.type === 'building' || currentNode.value.type === 'unit')) {
    // 重新触发节点点击，刷新右侧内容
    await handleNodeClick(currentNode.value)
  }
}

// 新增房间类型
const handleAddRoomType = () => {
  roomTypeFormRef.value?.open('create')
}

// 新增楼栋
const handleAddBuilding = (data: any) => {
  buildingFormRef.value?.open('create')
  // 设置默认的房间类型ID
  setTimeout(() => {
    buildingFormRef.value?.setRoomTypeId(data.data.id)
  }, 100)
}

// 新增单元
const handleAddUnit = (data: any) => {
  unitFormRef.value?.open('create')
  // 设置默认的楼栋ID
  setTimeout(() => {
    unitFormRef.value?.setBuildingId(data.data.id)
  }, 100)
}

// 新增房间
const handleAddRoom = (data: any) => {
  roomFormRef.value?.open('create')
  // 设置默认的单元ID
  setTimeout(() => {
    roomFormRef.value?.setUnitId(data.data.id)
  }, 100)
}

// 新增床位
const handleAddBed = (data: any) => {
  bedFormRef.value?.open('create', undefined, 'ROOM')
  // 设置默认的房间ID
  setTimeout(() => {
    bedFormRef.value?.setRoomId(data.data.id)
  }, 100)
}

// 编辑
const handleEdit = (data: any) => {
  const type = data.type
  const id = data.data.id
  
  if (type === 'roomType') {
    roomTypeFormRef.value?.open('update', id)
  } else if (type === 'building') {
    buildingFormRef.value?.open('update', id)
  } else if (type === 'unit') {
    unitFormRef.value?.open('update', id)
  } else if (type === 'room') {
    roomFormRef.value?.open('update', id)
  } else if (type === 'bed') {
    bedFormRef.value?.open('update', id)
  }
}

// 删除
const handleDelete = async (data: any) => {
  const type = data.type
  const id = data.data.id
  const name = data.label
  
  try {
    await ElMessageBox.confirm(`确认删除"${name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    if (type === 'roomType') {
      await RoomTypeApi.delete(id)
    } else if (type === 'building') {
      await BuildingApi.delete(id)
    } else if (type === 'unit') {
      await UnitApi.delete(id)
    } else if (type === 'room') {
      await RoomApi.delete(id)
    } else if (type === 'bed') {
      await BedApi.delete(id)
    }
    
    ElMessage.success('删除成功')
    await handleRefreshTree()
  } catch (e) {
    // 用户取消或错误处理
  }
}

// 管理床位
const openManageBeds = async () => {
  if (!currentNode.value || currentNode.value.type !== 'room') {
    ElMessage.warning('请先选择一个房间')
    return
  }
  
  currentRoomId.value = currentNode.value.data.id
  currentRoomInfo.value = currentNode.value.data.roomNo
  manageBedsVisible.value = true
  
  await loadManageBeds()
}

// 新增床位
const openAddBed = () => {
  if (!currentNode.value || currentNode.value.type === 'bed') {
    ElMessage.warning('请先选择一个房间')
    return
  }
  
  // 根据当前节点类型确定parentType
  let parentType = 'ROOM'
  if (currentNode.value.type === 'building') {
    parentType = 'BUILDING'
  } else if (currentNode.value.type === 'unit') {
    parentType = 'UNIT'
  } else if (currentNode.value.type === 'room') {
    parentType = 'ROOM'
  }
  
  bedFormRef.value?.open('create', undefined, parentType)
  
  // 构建位置路径并设置
  const locationPath = buildLocationPath(currentNode.value)
  if (locationPath) {
    setTimeout(() => {
      bedFormRef.value?.setLocationPath(locationPath)
    }, 100)
  }
  
  // 根据当前节点类型设置默认parentId
  setTimeout(() => {
    bedFormRef.value?.setParentId(currentNode.value.data.id, parentType)
  }, 100)
}

// 构建位置路径
const buildLocationPath = (node: any): string => {
  const pathParts: string[] = []
  
  // 递归向上查找父节点，构建完整路径
  const collectPath = (currentNode: any) => {
    if (!currentNode) return
    
    // 收集非房间类型的节点名称
    if (currentNode.type !== 'room' && currentNode.type !== 'bed') {
      pathParts.unshift(currentNode.label || currentNode.name || currentNode.data?.name || '')
    }
    
    // 递归查找父节点
    if (currentNode.parent) {
      collectPath(currentNode.parent)
    }
  }
  
  collectPath(node)
  
  return pathParts.filter(p => p).join('/')
}

const loadManageBeds = async () => {
  bedsLoading.value = true
  try {
    // 根据当前节点类型查询床位
    let params: any = { pageNo: 1, pageSize: 200 }
    
    if (currentNode.value) {
      if (currentNode.value.type === 'room') {
        // 房间节点：使用roomId查询（兼容旧数据）
        params.roomId = currentNode.value.data.id
      } else if (currentNode.value.type === 'building') {
        // 楼栋节点：查询挂载在楼栋上的床位
        params.parentType = 'BUILDING'
        params.parentId = currentNode.value.data.id
      } else if (currentNode.value.type === 'unit') {
        // 单元节点：查询挂载在单元上的床位
        params.parentType = 'UNIT'
        params.parentId = currentNode.value.data.id
      }
    }
    
    const data = await BedApi.getPage(params)
    manageBedList.value = data.list
  } finally {
    bedsLoading.value = false
  }
}

const handleAddBedInManage = () => {
  bedFormRef.value?.open('create', undefined, 'ROOM')
  // 设置默认的房间ID
  setTimeout(() => {
    bedFormRef.value?.setRoomId(currentRoomId.value)
  }, 100)
  // 表单提交成功后刷新床位列表
  // 需要在BedForm的success事件中处理
}

const handleEditBedInManage = (row: BedVO) => {
  bedFormRef.value?.open('update', row.id)
}

// 查看当前住户详情
const handleViewCurrentResident = async (row: BedVO) => {
  if (!row.currentResidentId) {
    ElMessage.warning('该床位没有住户')
    return
  }
  
  try {
    const data = await ResidentApi.get(row.currentResidentId)
    residentDetailData.value = data
    
    // 根据来源设置不同的标题
    if (data.sourceType === 'MANUAL' || !data.sourceType) {
      residentDetailTitle.value = '住宿登记信息'
    } else if (data.sourceType === 'ACTIVITY') {
      residentDetailTitle.value = '活动报名用户信息'
    } else if (data.sourceType === 'ACCOMMODATION') {
      residentDetailTitle.value = '住宿申请用户信息'
    } else {
      residentDetailTitle.value = '住宿人员信息'
    }
    
    residentDetailVisible.value = true
  } catch (error) {
    console.error('获取住宿人员详情失败:', error)
    ElMessage.error('获取住宿人员详情失败')
  }
}

// 从管理床位弹窗退房
const handleCheckOutFromManage = (row: BedVO) => {
  if (!row.currentResidentId) {
    ElMessage.warning('该床位没有住户')
    return
  }
  
  // 打开退房弹窗
  bedPositionCheckOutForm.bedId = row.id!
  bedPositionCheckOutForm.bedDesc = row.bedNo
  bedPositionCheckOutForm.residentName = row.currentResidentName || ''
  bedPositionCheckOutForm.checkOutTime = formatDateTime(new Date())
  bedPositionCheckOutForm.remark = ''
  bedPositionCheckOutVisible.value = true
}

const handleDeleteBedInManage = async (row: BedVO) => {
  try {
    await ElMessageBox.confirm(`确认删除床位"${row.bedNo}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await BedApi.delete(row.id!)
    ElMessage.success('删除成功')
    await loadManageBeds()
    await handleRefreshTree()
  } catch (e) {
    // 用户取消或错误处理
  }
}

// 入住
const checkInVisible = ref(false)
const checkInFormRef = ref()
const checkInForm = reactive({
  bedId: 0,
  bedDesc: '',
  residentId: undefined as number | undefined,
  residentName: '',  // 显示用的住宿人员姓名
  checkInTime: '',
  expectedCheckOutTime: '',
  remark: ''
})
const checkInRules = {
  residentId: [{ required: true, message: '请点击直接登记添加住宿人员', trigger: 'blur' }],
  checkInTime: [{ required: true, message: '请选择入住时间', trigger: 'change' }]
}

const openCheckIn = () => {
  checkInForm.bedId = currentBed.value!.id!
  checkInForm.bedDesc = `${currentBed.value!.bedNo} - ${getDictLabel(DICT_TYPE.FABAOSI_BED_POSITION, currentBed.value!.position)}`
  checkInForm.residentId = undefined
  checkInForm.residentName = ''  // 清空住宿人员姓名
  
  // 设置默认入住时间为当前时间
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  checkInForm.checkInTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  checkInForm.expectedCheckOutTime = ''
  checkInForm.remark = ''

  checkInVisible.value = true
}

const handleCheckIn = async () => {
  if (!checkInFormRef.value) return
  
  try {
    await checkInFormRef.value.validate()
  } catch (e) {
    return
  }
  
  try {
    await BedApi.checkIn(
      checkInForm.bedId, 
      checkInForm.residentId!, 
      checkInForm.checkInTime || undefined, 
      checkInForm.expectedCheckOutTime || undefined, 
      checkInForm.remark
    )
    ElMessage.success('入住成功')
    checkInVisible.value = false
    
    // 刷新床位列表
    await refreshBedListAfterOperation()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 退房
const checkOutVisible = ref(false)
const checkOutFormRef = ref()
const checkOutForm = reactive({
  bedId: 0,
  bedDesc: '',
  residentName: '',
  checkOutTime: '',
  remark: ''
})

// 铺位离开相关
const bedPositionCheckOutVisible = ref(false)
const bedPositionCheckOutFormRef = ref()
const bedPositionCheckOutForm = reactive({
  bedId: 0,
  bedDesc: '',
  residentName: '',
  checkOutTime: '',
  remark: ''
})

// 可离开的铺位列表（用于下拉选择）
const availableCheckOutBeds = ref<BedVO[]>([])

// 铺位选择变化时更新住户信息
const handleBedPositionChange = (bedId: number) => {
  const selectedBed = availableCheckOutBeds.value.find(b => b.id === bedId)
  if (selectedBed) {
    bedPositionCheckOutForm.bedDesc = `${selectedBed.bedNo} - ${getPositionLabel(selectedBed.position)}`
    bedPositionCheckOutForm.residentName = selectedBed.currentResidentName || ''
  }
}

const openCheckOut = () => {
  checkOutForm.bedId = currentBed.value!.id!
  checkOutForm.bedDesc = `${currentBed.value!.bedNo} - ${getDictLabel(DICT_TYPE.FABAOSI_BED_POSITION, currentBed.value!.position)}`
  checkOutForm.residentName = currentBed.value!.currentResidentName || ''
  
  // 设置默认离开时间为当前时间
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  checkOutForm.checkOutTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  checkOutForm.remark = ''
  checkOutVisible.value = true
}

const handleCheckOut = async () => {
  try {
    await message.confirm('确认办理退房？')
    await BedApi.checkOut(checkOutForm.bedId, checkOutForm.checkOutTime || undefined, checkOutForm.remark)
    ElMessage.success('退房成功')
    checkOutVisible.value = false
    
    // 刷新床位列表
    await refreshBedListAfterOperation()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 铺位入住（复用现有入住逻辑）
const handleBedPositionCheckIn = async (bed: BedVO) => {
  // 设置当前床位信息
  currentBed.value = bed
  currentBedStatus.value = bed.status || BED_STATUS.VACANT
  // 打开入住弹窗
  openCheckIn()
}

// 铺位离开（打开离开弹窗）
const handleBedPositionCheckOut = (bed: BedVO) => {
  bedPositionCheckOutForm.bedId = bed.id!
  bedPositionCheckOutForm.bedDesc = `${currentBedGroup.value?.bedNo} - ${getPositionLabel(bed.position)}`
  bedPositionCheckOutForm.residentName = bed.currentResidentName || ''
  
  // 设置默认离开时间为当前时间
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  bedPositionCheckOutForm.checkOutTime = `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  bedPositionCheckOutForm.remark = ''
  
  bedPositionCheckOutVisible.value = true
}

// 铺位离开提交
const handleBedPositionCheckOutSubmit = async () => {
  try {
    await message.confirm('确认办理离开？')
    await BedApi.checkOut(bedPositionCheckOutForm.bedId, bedPositionCheckOutForm.checkOutTime || undefined, bedPositionCheckOutForm.remark)
    ElMessage.success('离开成功')
    bedPositionCheckOutVisible.value = false
    
    // 刷新床位列表
    await refreshBedListAfterOperation()
  } catch (e) {
    // 错误已由拦截器处理
  }
}

// 床位详情页-打扫完成
const handleBedPositionMarkCleaned = async (bed: BedVO) => {
  try {
    await ElMessageBox.confirm(
      `确认将铺位标记为打扫完成？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    await BedApi.markCleaned(bed.id!)
    ElMessage.success('打扫完成')
    
    // 刷新床位列表
    await refreshBedListAfterOperation()
  } catch (e) {
    // 用户取消或错误处理
  }
}

onMounted(() => {
  loadTree()
})
</script>

<style scoped lang="scss">
.accommodation-container {
  display: flex;
  gap: 16px;
  height: calc(100vh - 120px);

  .left-panel {
    width: 320px;
    flex-shrink: 0;
    overflow-y: auto;
    -webkit-overflow-scrolling: touch; // iOS滚动支持

    .tree-card {
      height: 100%;
      display: flex;
      flex-direction: column;

      :deep(.el-card__header) {
        flex-shrink: 0;
      }

      :deep(.el-card__body) {
        flex: 1;
        overflow-y: auto;
        -webkit-overflow-scrolling: touch;
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .header-actions {
          display: flex;
          gap: 8px;
        }
      }

      .tree-node-wrapper {
        display: flex;
        justify-content: space-between;
        align-items: center;
        width: 100%;
        padding-right: 8px;

        &:hover {
          .tree-node-actions {
            opacity: 1;
          }
        }
      }

      .tree-node {
        display: flex;
        align-items: center;
        flex: 1;
        min-width: 0;
      }

      .tree-node-label {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 200px;
        display: inline-block;
      }

      .tree-node-actions {
        display: flex;
        gap: 0px;
        opacity: 0;
        transition: opacity 0.2s;
        flex-shrink: 0;
      }

      .tree-node-actions .el-button {
        padding: 2px 4px;
        min-height: 20px;
        margin-left: 0;
      }
    }
  }
  
  // 左侧面板滚动条样式
  @media (max-width: 768px) {
    .left-panel {
      width: 100%;
      max-height: 40vh;
      
      &::-webkit-scrollbar {
        width: 6px;
      }
      
      &::-webkit-scrollbar-track {
        background: #f1f1f1;
        border-radius: 3px;
      }
      
      &::-webkit-scrollbar-thumb {
        background: #c1c1c1;
        border-radius: 3px;
        
        &:hover {
          background: #a8a8a8;
        }
      }
    }
  }

  .right-panel {
    flex: 1;
    overflow-y: auto;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-actions {
        display: flex;
        gap: 8px;
      }
    }

    .bed-grid {
      .bed-card {
        margin-bottom: 20px;
      }
    }

    // 床位卡片共享样式（适用于所有区域的床位卡片）
    .bed-card {
      cursor: pointer;
      transition: all 0.3s ease;
      border: 2px solid #e4e7ed;
      border-radius: 8px;
      min-height: 180px;
      position: relative;
      
      &:hover {
        transform: translateY(-6px);
        box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
      }

      &.bed-available {
        border-color: #67C23A;
        background: linear-gradient(135deg, #f0f9ff 0%, #e0f2f1 100%);
      }

      &.bed-fully-occupied {
        border-color: #909399;
        background: linear-gradient(135deg, #f5f7fa 0%, #e9ecef 100%);
      }
    }

    // 统计信息和房间床位区域
    .statistics-and-beds {
      .statistics-card {
        margin-bottom: 24px;
        
        .statistics-content {
          display: flex;
          justify-content: space-around;
          padding: 20px 0;
          
          .stat-item {
            text-align: center;
            
            .stat-label {
              font-size: 14px;
              color: #909399;
              margin-bottom: 8px;
            }
            
            .stat-value {
              font-size: 28px;
              font-weight: bold;
              color: #303133;
              
              &.stat-occupied {
                color: #E6A23C;
              }
              
              &.stat-vacant {
                color: #67C23A;
              }
              
              &.stat-male {
                color: #409EFF;
              }
              
              &.stat-female {
                color: #F56C6C;
              }
            }
          }
        }
      }
      
      .room-beds-section {
        .section-title {
          font-size: 18px;
          font-weight: bold;
          color: #303133;
          margin: 24px 0 16px 0;
          padding-bottom: 8px;
          border-bottom: 2px solid #409EFF;
        }
        
        .room-section {
          margin-bottom: 32px;
          
          .room-title {
            font-size: 16px;
            font-weight: 600;
            color: #606266;
            margin-bottom: 16px;
            padding-left: 12px;
            border-left: 4px solid #409EFF;
          }
        }
      }
    }

    // 床位卡片共享样式
    .bed-card {

        .bed-delete-btn {
          position: absolute;
          top: 12px;
          right: 12px;
          width: 28px;
          height: 28px;
          border-radius: 50%;
          background: #fff;
          border: 1px solid #e4e7ed;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          opacity: 1;
          transition: all 0.3s ease;
          color: #909399;
          z-index: 10;
          
          &:hover {
            background: #fef0f0;
            border-color: #f56c6c;
            color: #f56c6c;
          }
        }

        .bed-card-content {
          padding: 4px 0;
        }

        .bed-header {
          text-align: center;
          margin-bottom: 16px;
          padding-bottom: 12px;
          border-bottom: 1px solid #ebeef5;

          .bed-title {
            .bed-no {
              font-size: 22px;
              font-weight: bold;
              color: #303133;
              margin-bottom: 6px;
              letter-spacing: 2px;
            }

            .bed-subtitle {
              font-size: 13px;
              color: #909399;
              
              &.bed-fully-text {
                color: #f56c6c;
                font-weight: 600;
              }
            }
          }
        }

        .bed-positions {
          .bed-position-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px 16px;
            margin-bottom: 10px;
            background: #f5f7fa;
            border-radius: 6px;
            transition: all 0.2s;

            &:hover {
              background: #ecf5ff;
            }

            &.position-1 {
              // 下铺
              .position-label {
                color: #409eff;
              }
            }

            &.position-2 {
              // 中铺
              .position-label {
                color: #67c23a;
              }
            }

            &.position-3 {
              // 上铺
              .position-label {
                color: #e6a23c;
              }
            }

            .position-info {
              flex: 1;
              display: flex;
              align-items: center;
              justify-content: flex-start;
              min-width: 60px;

              .position-label {
                font-size: 14px;
                font-weight: 500;
                color: #303133 !important;
                white-space: nowrap;
                min-width: 40px;
              }
            }

            .position-status {
              .status-text {
                font-size: 14px;
                font-weight: 500;
                white-space: nowrap;
              }

              .status-available {
                color: #67c23a; // 绿色 - 空闲
                // 纯文字显示，无边框/背景/圆角
              }

              .status-occupied {
                color: #409eff; // 蓝色 - 已入住（显示姓名）
                font-weight: 600;
              }

              .status-dirty {
                color: #f56c6c; // 红色 - 待打扫
                font-weight: 600;
              }

              .status-reserved {
                color: #909399; // 灰色 - 已预订
              }

              .status-disabled {
                color: #909399; // 灰色 - 停用
              }
            }
          }
        }

        .bed-actions {
          margin-top: 12px;
          padding-top: 12px;
          border-top: 1px solid #ebeef5;
          display: flex;
          justify-content: center;

          .el-button {
            width: 100%;
          }

          .el-button.is-disabled {
            background-color: #f5f7fa;
            border-color: #e4e7ed;
            color: #c0c4cc;
            cursor: not-allowed;
          }
        }
    }

    .bed-detail-view {
      .bed-detail-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
        padding-bottom: 15px;
        border-bottom: 2px solid #e4e7ed;

        h2 {
          margin: 0;
          font-size: 24px;
          font-weight: bold;
          color: #303133;
        }
      }

      .bed-position-table {
        margin-top: 10px;
      }
    }

    .bed-detail {
      padding: 20px;
    }
  }
}

.manage-beds-container {
  .toolbar {
    margin-bottom: 16px;
  }
}

.occupancy-history-container {
  display: flex;
  flex-direction: column;
  min-height: 400px;

  .el-table {
    flex: 1;
  }

  .pagination-wrapper {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
