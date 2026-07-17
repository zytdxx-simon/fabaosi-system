<template>
  <div class="mobile-profile">
    <main class="scroll-container" v-loading="loading">
      <section class="user-card">
        <div class="user-info">
          <div class="avatar-wrap">
            <van-image
              v-if="userInfo.avatar"
              :src="userInfo.avatar"
              fit="cover"
              round
              width="56"
              height="56"
            />
            <span v-else class="avatar-symbol">🙏</span>
          </div>
          <div class="user-detail">
            <div class="user-name">{{ userInfo.name || '张居士' }}</div>
            <div class="user-dharma">法名：{{ userInfo.nickname || '' }}</div>
            <div class="user-phone">{{ maskMobile(userInfo.mobile) || '138****8888' }}</div>
          </div>
          <div class="action-buttons">
            <button class="edit-btn" type="button" @click="goToEdit">编辑</button>
            <button class="edit-btn" type="button" @click="openPasswordDialog">密码</button>
          </div>
        </div>

        <div class="stats-row">
          <div class="stat-item" @click="openMessages" style="cursor: pointer;">
            <span class="stat-num">{{ unreadCount }}/{{ totalCount }}</span>
            <span class="stat-label">消息</span>
          </div>
          <div class="stat-item" @click="openZhunianList" style="cursor: pointer;">
            <span class="stat-num">{{ displayStats.zhunianCount }}</span>
            <span class="stat-label">助念申请记录</span>
          </div>
          <div class="stat-item" v-if="isActiveResident" @click="openFeedbackList" style="cursor: pointer;">
            <span class="stat-num">{{ displayStats.feedbackCount }}</span>
            <span class="stat-label">事务上报记录</span>
          </div>
        </div>
      </section>
    <!-- 
      <section class="feature-card" aria-label="个人功能">
        <button
          v-for="item in featureItems"
          :key="item.label"
          class="feature-item"
          type="button"
          @click="onFeatureClick(item)"
        >
          <van-icon class="feature-icon" :class="item.className" :name="item.icon" />
          <span class="feature-label">{{ item.label }}</span>
        </button>
      </section>-->
      <section class="feature-card feature-card-row3" aria-label="个人功能">
        <button
          class="feature-item"
          type="button"
          @click="onFeatureClick({ label: '住宿申请', icon: '', className: '' })"
        >
          <van-icon class="feature-icon home" name="wap-home-o" />
          <span class="feature-label">住宿申请</span>
        </button>
        <button
          class="feature-item"
          type="button"
          @click="onFeatureClick({ label: '助念申请', icon: '', className: '' })"
        >
          <van-icon class="feature-icon pray" name="friends-o" />
          <span class="feature-label">助念申请</span>
        </button>
        <button
          v-if="isActiveResident"
          class="feature-item"
          type="button"
          @click="onFeatureClick({ label: '事务上报', icon: '', className: '' })"
        >
          <van-icon class="feature-icon clipboard" name="edit" />
          <span class="feature-label">事务上报</span>
        </button>
      </section>
      <section class="content-card">
        <div class="section-header">
          <h2 class="section-title">我的报名</h2>
          <button class="section-action" type="button" @click="viewAllRegistrations">查看全部</button>
        </div>
        <div class="record-list">
          <button
            v-for="item in displayRegistrations"
            :key="item.id"
            class="record-item"
            type="button"
            @click="viewSubmissionDetail(item)"
          >
            <span class="record-main">
              <strong class="record-title">{{ item.title }}</strong>
              <span class="record-desc">{{ item.time }}</span>
            </span>
            <span class="status-pill" :class="item.statusType">{{ item.statusLabel }}</span>
          </button>
        </div>
      </section>

      <section class="content-card">
        <div class="section-header">
          <h2 class="section-title">住宿申请</h2>
          <button class="section-action" type="button" @click="viewAllAccommodations">查看全部</button>
        </div>
        <div class="record-list compact">
          <button
            v-for="item in myAccommodations.slice(0, 5)"
            :key="item.id"
            class="record-item"
            type="button"
            @click="applyAccommodation(item)"
          >
            <span class="record-main">
              <strong class="record-title">{{ item.activityName }} - {{ item.guestName }}</strong>
              <span class="record-desc">
                入住：{{ formatDate(item.checkInDate) }}
                <span class="inline-gap">离寺：{{ formatDate(item.checkOutDate) }}</span>
              </span>
              <span v-if="item.bedPath" class="record-desc bed-path">床位：{{ item.bedPath }}</span>
            </span>
            <span class="status-pill" :class="getAccommodationStatusType(item.status)">{{ getAccommodationStatusLabel(item.status) }}</span>
          </button>
        </div>
      </section>

      <!-- 学修反馈已隐藏 -->
      <!--
      <section class="content-card feedback-card">
        <div class="section-header">
          <h2 class="section-title">学修反馈</h2>
        </div>
        <div class="feedback-panel">
          <div class="feedback-top">
            <strong class="record-title">净缘学修班</strong>
            <span class="status-group">
              <span class="status-pill excellent">优秀</span>
              <span class="status-pill finished">已结业</span>
            </span>
          </div>
          <div class="record-desc">结业时间：2024年12月</div>
          <p class="feedback-text">法师评语：学习认真，积极参与课堂讨论，修行态度端正。</p>
        </div>
      </section>
      -->

      <div class="logout-section">
        <button class="logout-btn" type="button" @click="onLogout">退出登录</button>
      </div>

      <div class="bottom-spacer"></div>
    </main>

    <transition name="logout-fade">
      <div v-if="showLogoutConfirm" class="logout-mask" @click.self="cancelLogout">
        <section
          class="logout-dialog"
          role="dialog"
          aria-modal="true"
          aria-labelledby="logoutDialogTitle"
        >
          <div class="logout-dialog-icon">
            <van-icon name="warning-o" />
          </div>
          <h2 id="logoutDialogTitle" class="logout-dialog-title">确认退出登录？</h2>
          <p class="logout-dialog-text">退出后需要重新登录，才能查看个人报名和资料。</p>
          <div class="logout-dialog-actions">
            <button
              class="logout-dialog-btn cancel"
              type="button"
              :disabled="logoutLoading"
              @click="cancelLogout"
            >
              取消
            </button>
            <button
              class="logout-dialog-btn confirm"
              type="button"
              :disabled="logoutLoading"
              @click="confirmLogout"
            >
              {{ logoutLoading ? '退出中...' : '确认退出' }}
            </button>
          </div>
        </section>
      </div>
    </transition>

    <!-- 报名详情弹层 -->
    <transition name="logout-fade">
      <div v-if="showDetailDialog" class="logout-mask" @click.self="closeDetailDialog">
        <section
          class="logout-dialog detail-dialog"
          role="dialog"
          aria-modal="true"
          aria-labelledby="detailDialogTitle"
        >
          <div class="detail-dialog-header">
            <h2 id="detailDialogTitle" class="detail-dialog-title">{{ detailData.activityTitle }}</h2>
            <span class="status-pill" :class="detailData.statusType">{{ detailData.statusLabel }}</span>
          </div>
          
          <div class="detail-dialog-content">
            <div v-if="detailData.fieldValues && detailData.fieldValues.length > 0" class="detail-fields">
              <div v-for="field in detailData.fieldValues" :key="field.fieldCode" class="detail-field-item">
                <div class="detail-field-label">{{ field.fieldName }}</div>
                <div class="detail-field-value">{{ formatFieldDisplayValue(field) || '-' }}</div>
              </div>
            </div>
            <div v-else class="detail-empty">暂无报名信息</div>
            
            <div v-if="detailData.rejectReason" class="detail-reject-reason">
              <div class="detail-field-label">拒绝原因</div>
              <div class="detail-field-value reject">{{ detailData.rejectReason }}</div>
            </div>
          </div>

          <div class="detail-dialog-actions">
            <button
              class="logout-dialog-btn confirm"
              type="button"
              @click="closeDetailDialog"
            >
              关闭
            </button>
          </div>
        </section>
      </div>
    </transition>

    <!-- 住宿申请弹层 -->
    <van-popup
      v-model:show="accommodationVisible"
      class="accommodation-popup-shell"
      position="bottom"
      round
      :close-on-click-overlay="false"
      @click-overlay="onAccommodationCancel"
    >
      <div class="accommodation-popup">
        <div class="popup-header">
          <h2 class="popup-title">申请住宿</h2>
          <button class="popup-close" type="button" @click="onAccommodationCancel" :disabled="accommodationSubmitLoading">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        
        <div class="popup-body" v-if="!accommodationSubmitted">
          <div v-if="formLoading" class="form-loading">
            <van-loading size="24" color="#a64d08" />
            <span>加载住宿表单...</span>
          </div>
          
          <!-- 表单字段 -->
          <div v-else-if="accommodationForm && accommodationForm.fields">
            <!-- 错误提示 -->
            <div v-if="accommodationError" class="form-error-message">
              <van-icon name="warning-o" size="16" />
              <span>{{ accommodationError }}</span>
            </div>
            
            <div class="form-body">
            <div v-for="field in accommodationForm.fields" :key="field.fieldCode" class="form-field">
              <div class="form-field-header">
                <label class="form-field-label">
                  {{ field.label }}
                  <span v-if="field.required" class="form-field-required">*</span>
                </label>
              </div>
              
              <!-- 文本输入 -->
              <van-field
                v-if="field.widgetType === 'TEXT' || field.widgetType === 'TEXTAREA'"
                v-model="accommodationFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                :type="field.widgetType === 'TEXTAREA' ? 'textarea' : 'text'"
                :rows="field.widgetType === 'TEXTAREA' ? 3 : 1"
                :required="field.required"
              />
              
              <!-- 数字输入 -->
              <van-field
                v-else-if="field.widgetType === 'NUMBER'"
                v-model="accommodationFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="number"
                :required="field.required"
              />
              
              <!-- 日期选择 -->
              <van-field
                v-else-if="field.widgetType === 'DATE' || field.widgetType === 'DATETIME'"
                v-model="accommodationFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openAccommodationDatePicker(field)"
              />
              
              <!-- 选择器 -->
              <van-field
                v-else-if="field.widgetType === 'SELECT'"
                :model-value="getAccommodationDisplayLabel(field, accommodationFormData['field_' + field.fieldCode])"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openAccommodationPicker(field)"
              />
              
              <!-- 单选框 -->
              <div v-else-if="field.widgetType === 'RADIO'" class="radio-group">
                <van-radio-group v-model="accommodationFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-radio v-for="opt in parseAccommodationOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-radio>
                </van-radio-group>
              </div>
              
              <!-- 复选框 -->
              <div v-else-if="field.widgetType === 'CHECKBOX'" class="checkbox-group">
                <van-checkbox-group v-model="accommodationFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-checkbox v-for="opt in parseAccommodationOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-checkbox>
                </van-checkbox-group>
              </div>
              
              <!-- 其他类型：默认文本输入 -->
              <van-field
                v-else
                v-model="accommodationFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="text"
                :required="field.required"
              />
            </div>
          </div>
          </div>
        </div>
        
        <!-- 提交成功 -->
        <div v-else class="form-success">
          <van-icon name="checked" size="48" color="#07c160" />
          <p>住宿申请已提交!</p>
        </div>
        
        <div class="popup-footer" v-if="accommodationForm && !accommodationSubmitted">
          <button class="submit-btn" type="button" :disabled="accommodationSubmitLoading || formLoading" @click="onAccommodationSubmit">
            {{ accommodationSubmitLoading ? '提交中...' : '提交申请' }}
          </button>
        </div>
        <div class="popup-footer" v-else-if="accommodationSubmitted">
          <button class="submit-btn" type="button" @click="onAccommodationClose">关闭</button>
        </div>
      </div>
    </van-popup>

    <!-- 住宿申请选择器 -->
    <van-popup v-model:show="accommodationPickerVisible" position="bottom" round>
      <van-picker
        :columns="accommodationPickerOptions"
        @confirm="onAccommodationPickerConfirm"
        @cancel="accommodationPickerVisible = false"
      />
    </van-popup>

    <!-- 住宿申请日期选择器 -->
    <van-popup v-model:show="accommodationDatePickerVisible" position="bottom" round>
      <van-date-picker
        v-model="accommodationSelectedDate"
        @confirm="onAccommodationDateConfirm"
        @cancel="accommodationDatePickerVisible = false"
      />
    </van-popup>

    <!-- 助念申请弹层 -->
    <van-popup
      v-model:show="zhunianVisible"
      class="accommodation-popup-shell"
      position="bottom"
      round
      :close-on-click-overlay="false"
      @click-overlay="onZhunianCancel"
    >
      <div class="accommodation-popup">
        <div class="popup-header">
          <h2 class="popup-title">申请助念</h2>
          <button class="popup-close" type="button" @click="onZhunianCancel" :disabled="zhunianSubmitLoading">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        
        <div class="popup-body" v-if="!zhunianSubmitted">
          <div v-if="formLoading" class="form-loading">
            <van-loading size="24" color="#a64d08" />
            <span>加载助念表单...</span>
          </div>
          
          <!-- 表单字段 -->
          <div v-else-if="zhunianForm && zhunianForm.fields">
            <!-- 错误提示 -->
            <div v-if="zhunianError" class="form-error-message">
              <van-icon name="warning-o" size="16" />
              <span>{{ zhunianError }}</span>
            </div>
            
            <div class="form-body">
            <div v-for="field in zhunianForm.fields" :key="field.fieldCode" class="form-field">
              <div class="form-field-header">
                <label class="form-field-label">
                  {{ field.label }}
                  <span v-if="field.required" class="form-field-required">*</span>
                </label>
              </div>
              
              <!-- 文本输入 -->
              <van-field
                v-if="field.widgetType === 'TEXT' || field.widgetType === 'TEXTAREA'"
                v-model="zhunianFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                :type="field.widgetType === 'TEXTAREA' ? 'textarea' : 'text'"
                :rows="field.widgetType === 'TEXTAREA' ? 3 : 1"
                :required="field.required"
              />
              
              <!-- 数字输入 -->
              <van-field
                v-else-if="field.widgetType === 'NUMBER'"
                v-model="zhunianFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="number"
                :required="field.required"
              />
              
              <!-- 日期选择 -->
              <van-field
                v-else-if="field.widgetType === 'DATE' || field.widgetType === 'DATETIME'"
                v-model="zhunianFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openZhunianDatePicker(field)"
              />
              
              <!-- 选择器 -->
              <van-field
                v-else-if="field.widgetType === 'SELECT'"
                :model-value="getZhunianDisplayLabel(field, zhunianFormData['field_' + field.fieldCode])"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openZhunianPicker(field)"
              />
              
              <!-- 单选框 -->
              <div v-else-if="field.widgetType === 'RADIO'" class="radio-group">
                <van-radio-group v-model="zhunianFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-radio v-for="opt in parseZhunianOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-radio>
                </van-radio-group>
              </div>
              
              <!-- 复选框 -->
              <div v-else-if="field.widgetType === 'CHECKBOX'" class="checkbox-group">
                <van-checkbox-group v-model="zhunianFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-checkbox v-for="opt in parseZhunianOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-checkbox>
                </van-checkbox-group>
              </div>
              
              <!-- 其他类型：默认文本输入 -->
              <van-field
                v-else
                v-model="zhunianFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="text"
                :required="field.required"
              />
            </div>
          </div>
          </div>
        </div>
        
        <!-- 提交成功 -->
        <div v-else class="form-success">
          <van-icon name="checked" size="48" color="#07c160" />
          <p>助念申请已提交!</p>
        </div>
        
        <div class="popup-footer" v-if="zhunianForm && !zhunianSubmitted">
          <button class="submit-btn" type="button" :disabled="zhunianSubmitLoading || formLoading" @click="onZhunianSubmit">
            {{ zhunianSubmitLoading ? '提交中...' : '提交申请' }}
          </button>
        </div>
        <div class="popup-footer" v-else-if="zhunianSubmitted">
          <button class="submit-btn" type="button" @click="onZhunianClose">关闭</button>
        </div>
      </div>
    </van-popup>

    <!-- 助念申请选择器 -->
    <van-popup v-model:show="zhunianPickerVisible" position="bottom" round>
      <van-picker
        :columns="zhunianPickerOptions"
        @confirm="onZhunianPickerConfirm"
        @cancel="zhunianPickerVisible = false"
      />
    </van-popup>

    <!-- 助念申请日期选择器 -->
    <van-popup v-model:show="zhunianDatePickerVisible" position="bottom" round>
      <van-date-picker
        v-model="zhunianSelectedDate"
        @confirm="onZhunianDateConfirm"
        @cancel="zhunianDatePickerVisible = false"
      />
    </van-popup>

    <!-- 寺务上报弹层 -->
    <van-popup
      v-model:show="feedbackVisible"
      class="accommodation-popup-shell"
      position="bottom"
      round
      :close-on-click-overlay="false"
      @click-overlay="onFeedbackCancel"
    >
      <div class="accommodation-popup">
        <div class="popup-header">
          <h2 class="popup-title">事务上报</h2>
          <button class="popup-close" type="button" @click="onFeedbackCancel" :disabled="feedbackSubmitLoading">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        
        <div class="popup-body" v-if="!feedbackSubmitted">
          <div v-if="formLoading" class="form-loading">
            <van-loading size="24" color="#a64d08" />
            <span>加载事务上报表单...</span>
          </div>
          
          <div v-else-if="feedbackForm && feedbackForm.fields">
            <div v-if="feedbackError" class="form-error-message">
              <van-icon name="warning-o" size="16" />
              <span>{{ feedbackError }}</span>
            </div>
            
            <div class="form-body">
            <div v-for="field in feedbackForm.fields" :key="field.fieldCode" class="form-field">
              <div class="form-field-header">
                <label class="form-field-label">
                  {{ field.label }}
                  <span v-if="field.required" class="form-field-required">*</span>
                </label>
              </div>
              
              <van-field
                v-if="field.widgetType === 'TEXT' || field.widgetType === 'TEXTAREA'"
                v-model="feedbackFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                :type="field.widgetType === 'TEXTAREA' ? 'textarea' : 'text'"
                :rows="field.widgetType === 'TEXTAREA' ? 3 : 1"
                :required="field.required"
              />
              
              <van-field
                v-else-if="field.widgetType === 'NUMBER'"
                v-model="feedbackFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="number"
                :required="field.required"
              />
              
              <van-field
                v-else-if="field.widgetType === 'DATE' || field.widgetType === 'DATETIME'"
                v-model="feedbackFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openFeedbackDatePicker(field)"
              />
              
              <van-field
                v-else-if="field.widgetType === 'SELECT'"
                :model-value="getFeedbackDisplayLabel(field, feedbackFormData['field_' + field.fieldCode])"
                :placeholder="field.placeholder || '请选择' + field.label"
                readonly
                clickable
                is-link
                :required="field.required"
                @click="openFeedbackPicker(field)"
              />
              
              <div v-else-if="field.widgetType === 'RADIO'" class="radio-group">
                <van-radio-group v-model="feedbackFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-radio v-for="opt in parseFeedbackOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-radio>
                </van-radio-group>
              </div>
              
              <div v-else-if="field.widgetType === 'CHECKBOX'" class="checkbox-group">
                <van-checkbox-group v-model="feedbackFormData['field_' + field.fieldCode]" direction="horizontal">
                  <van-checkbox v-for="opt in parseFeedbackOptions(field)" :key="opt.value" :name="opt.value">
                    {{ opt.text }}
                  </van-checkbox>
                </van-checkbox-group>
              </div>
              
              <van-field
                v-else
                v-model="feedbackFormData['field_' + field.fieldCode]"
                :placeholder="field.placeholder || '请输入' + field.label"
                type="text"
                :required="field.required"
              />
            </div>
          </div>
          </div>
        </div>
        
        <div v-else class="form-success">
          <van-icon name="checked" size="48" color="#07c160" />
          <p>事务上报已提交!</p>
        </div>
        
        <div class="popup-footer" v-if="feedbackForm && !feedbackSubmitted">
          <button class="submit-btn" type="button" :disabled="feedbackSubmitLoading || formLoading" @click="onFeedbackSubmit">
            {{ feedbackSubmitLoading ? '提交中...' : '提交' }}
          </button>
        </div>
        <div class="popup-footer" v-else-if="feedbackSubmitted">
          <button class="submit-btn" type="button" @click="onFeedbackClose">关闭</button>
        </div>
      </div>
    </van-popup>

    <!-- 寺务上报选择器 -->
    <van-popup v-model:show="feedbackPickerVisible" position="bottom" round>
      <van-picker
        :columns="feedbackPickerOptions"
        @confirm="onFeedbackPickerConfirm"
        @cancel="feedbackPickerVisible = false"
      />
    </van-popup>

    <!-- 寺务上报日期选择器 -->
    <van-popup v-model:show="feedbackDatePickerVisible" position="bottom" round>
      <van-date-picker
        v-model="feedbackSelectedDate"
        @confirm="onFeedbackDateConfirm"
        @cancel="feedbackDatePickerVisible = false"
      />
    </van-popup>

    <!-- 查看全部住宿申请弹层 -->
    <van-popup
      v-model:show="accommodationListVisible"
      class="accommodation-popup-shell"
      position="bottom"
      round
      :style="{ height: '75%' }"
    >
      <div class="accommodation-list-popup">
        <div class="popup-header">
          <h2 class="popup-title">住宿申请记录</h2>
          <button class="popup-close" type="button" @click="accommodationListVisible = false">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        <div class="accommodation-list-body">
          <div v-if="myAccommodations.length === 0" class="accommodation-list-empty">
            <van-icon name="wap-home-o" size="40" color="#d4c5b0" />
            <p>暂无住宿申请记录</p>
          </div>
          <div v-else class="accommodation-list-items">
            <button
              v-for="item in myAccommodations"
              :key="item.id"
              class="accommodation-list-item"
              type="button"
              @click="onAccommodationListItemClick(item)"
            >
              <div class="accommodation-item-main">
                <div class="accommodation-item-name">{{ item.activityName }} - {{ item.guestName }}</div>
                <div class="accommodation-item-info">
                  <span>入住：{{ formatDate(item.checkInDate) }}</span>
                  <span class="inline-gap">离寺：{{ formatDate(item.checkOutDate) }}</span>
                </div>
                <div v-if="item.bedPath" class="accommodation-item-info">床位：{{ item.bedPath }}</div>
              </div>
              <span class="status-pill" :class="getAccommodationStatusType(item.status)">{{ getAccommodationStatusLabel(item.status) }}</span>
            </button>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 消息列表弹层 -->
    <van-popup v-model:show="messageVisible" class="accommodation-popup-shell" position="bottom" round :style="{ height: '80%' }">
      <div v-if="!showMessageDetail" class="accommodation-list-popup">
        <div class="popup-header">
          <h2 class="popup-title">消息中心</h2>
          <button class="popup-close" type="button" @click="messageVisible = false">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        <div class="accommodation-list-body">
          <div v-if="messageList.length === 0" class="accommodation-list-empty">
            <van-icon name="envelope-o" size="48" color="#c2b28f" />
            <p>暂无消息</p>
          </div>
          <div v-else class="message-list-items">
            <button
              v-for="msg in messageList"
              :key="msg.id"
              class="message-list-item"
              :class="{ unread: !msg.isRead }"
              type="button"
              @click="viewMessage(msg)"
            >
              <div class="message-item-main">
                <div class="message-item-header">
                  <span class="message-item-title">{{ msg.title }}</span>
                  <span v-if="!msg.isRead" class="message-unread-dot"></span>
                </div>
                <div class="message-item-meta">
                  <span class="message-item-sender">{{ msg.senderNickname }}</span>
                  <span class="message-item-time">{{ formatDateTime(msg.createTime) }}</span>
                </div>
              </div>
              <van-icon name="arrow" size="14" color="#c2b28f" />
            </button>
          </div>
        </div>
      </div>
      <!-- 消息详情 -->
      <div v-else class="accommodation-list-popup">
        <div class="popup-header">
          <button class="message-back-btn" type="button" @click="showMessageDetail = false">
            <van-icon name="arrow-left" size="18" />
          </button>
          <h2 class="popup-title">消息详情</h2>
          <div style="width: 32px;"></div>
        </div>
        <div class="message-detail-body">
          <h2 class="message-detail-title">{{ messageDetail.title }}</h2>
          <div class="message-detail-meta">
            <span class="message-detail-sender">发布人：{{ messageDetail.senderNickname }}</span>
            <span class="message-detail-time">{{ formatDateTime(messageDetail.createTime) }}</span>
          </div>
          <div class="message-detail-content" v-html="messageDetail.content"></div>
        </div>
      </div>
    </van-popup>

    <!-- 助念申请记录列表弹层 -->
    <van-popup v-model:show="zhunianListVisible" class="accommodation-popup-shell" position="bottom" round :style="{ height: '80%' }">
      <div v-if="!showZhunianDetail" class="accommodation-list-popup">
        <div class="popup-header">
          <h2 class="popup-title">助念申请记录</h2>
          <button class="popup-close" type="button" @click="zhunianListVisible = false">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        <div class="accommodation-list-body">
          <div v-if="zhunianList.length === 0" class="accommodation-list-empty">
            <van-icon name="clock-o" size="48" color="#c2b28f" />
            <p>暂无助念申请记录</p>
          </div>
          <div v-else class="message-list-items">
            <button
              v-for="item in zhunianList"
              :key="item.id"
              class="message-list-item"
              type="button"
              @click="viewZhunianDetail(item)"
            >
              <div class="message-item-main">
                <div class="message-item-header">
                  <span class="message-item-title">{{ item.activityName }}</span>
                  <span class="status-pill" :class="getZhunianStatusType(item.status)">{{ getZhunianStatusLabel(item.status) }}</span>
                </div>
                <div class="message-item-meta">
                  <span class="message-item-sender">{{ item.applicantName }}</span>
                  <span class="message-item-time">{{ formatDateTime(item.submitTime) }}</span>
                </div>
              </div>
              <van-icon name="arrow" size="14" color="#c2b28f" />
            </button>
          </div>
        </div>
      </div>
      <!-- 助念申请详情 -->
      <div v-else class="accommodation-list-popup">
        <div class="popup-header">
          <button class="message-back-btn" type="button" @click="showZhunianDetail = false">
            <van-icon name="arrow-left" size="18" />
          </button>
          <h2 class="popup-title">助念申请详情</h2>
          <div style="width: 32px;"></div>
        </div>
        <div class="message-detail-body">
          <h2 class="message-detail-title">{{ zhunianDetail.activityName }}</h2>
          <div class="message-detail-meta">
            <span class="message-detail-sender">申请人：{{ zhunianDetail.applicantName }}</span>
            <span class="status-pill" :class="getZhunianStatusType(zhunianDetail.status)">{{ zhunianDetail.statusText }}</span>
          </div>
          <div class="message-detail-meta" v-if="zhunianDetail.applyDate">
            <span class="message-detail-time">申请日期：{{ formatDateTime(zhunianDetail.applyDate) }}</span>
          </div>
          <div class="message-detail-meta" v-if="zhunianDetail.rejectReason">
            <span class="message-detail-reason">拒绝原因：{{ zhunianDetail.rejectReason }}</span>
          </div>
          <div class="message-detail-meta" v-if="zhunianDetail.remark && zhunianDetail.status !== 'REJECTED'">
            <span class="message-detail-remark">备注：{{ zhunianDetail.remark }}</span>
          </div>
          <!-- 字段值列表 -->
          <div v-if="zhunianDetail.fieldValues && zhunianDetail.fieldValues.length > 0" class="field-values-list">
            <div v-for="fv in zhunianDetail.fieldValues" :key="fv.fieldCode" class="field-value-item">
              <span class="field-label">{{ fv.fieldName }}：</span>
              <span class="field-value">{{ fv.fieldValue }}</span>
            </div>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 寺务上报记录列表弹层 -->
    <van-popup v-model:show="feedbackListVisible" class="accommodation-popup-shell" position="bottom" round :style="{ height: '80%' }">
      <div v-if="!showFeedbackDetail" class="accommodation-list-popup">
        <div class="popup-header">
          <h2 class="popup-title">事务上报记录</h2>
          <button class="popup-close" type="button" @click="feedbackListVisible = false">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        <div class="accommodation-list-body">
          <div v-if="feedbackList.length === 0" class="accommodation-list-empty">
            <van-icon name="records" size="48" color="#c2b28f" />
            <p>暂无事务上报记录</p>
          </div>
          <div v-else class="message-list-items">
            <button
              v-for="item in feedbackList"
              :key="item.id"
              class="message-list-item"
              type="button"
              @click="viewFeedbackDetail(item)"
            >
              <div class="message-item-main">
                <div class="message-item-header">
                  <span class="message-item-title">{{ item.activityName }}</span>
                  <span class="status-pill" :class="getFeedbackStatusType(item.status)">{{ getFeedbackStatusLabel(item.status) }}</span>
                </div>
                <div class="message-item-meta">
                  <span class="message-item-sender">{{ item.reporterName }}</span>
                  <span class="message-item-time">{{ formatDateTime(item.submitTime) }}</span>
                </div>
              </div>
              <van-icon name="arrow" size="14" color="#c2b28f" />
            </button>
          </div>
        </div>
      </div>
      <!-- 寺务上报详情 -->
      <div v-else class="accommodation-list-popup">
        <div class="popup-header">
          <button class="message-back-btn" type="button" @click="showFeedbackDetail = false">
            <van-icon name="arrow-left" size="18" />
          </button>
          <h2 class="popup-title">事务上报详情</h2>
          <div style="width: 32px;"></div>
        </div>
        <div class="message-detail-body">
          <h2 class="message-detail-title">{{ feedbackDetail.activityName }}</h2>
          <div class="message-detail-meta">
            <span class="message-detail-sender">上报人：{{ feedbackDetail.reporterName }}</span>
            <span class="status-pill" :class="getFeedbackStatusType(feedbackDetail.status)">{{ feedbackDetail.statusText }}</span>
          </div>
          <div class="message-detail-meta" v-if="feedbackDetail.reportDate">
            <span class="message-detail-time">上报日期：{{ formatDateTime(feedbackDetail.reportDate) }}</span>
          </div>
          <div class="message-detail-meta" v-if="feedbackDetail.rejectReason">
            <span class="message-detail-reason">拒绝原因：{{ feedbackDetail.rejectReason }}</span>
          </div>
          <div class="message-detail-meta" v-if="feedbackDetail.remark && feedbackDetail.status !== 'REJECTED'">
            <span class="message-detail-remark">备注：{{ feedbackDetail.remark }}</span>
          </div>
          <!-- 字段值列表 -->
          <div v-if="feedbackDetail.fieldValues && feedbackDetail.fieldValues.length > 0" class="field-values-list">
            <div v-for="fv in feedbackDetail.fieldValues" :key="fv.fieldCode" class="field-value-item">
              <span class="field-label">{{ fv.fieldName }}：</span>
              <span class="field-value">{{ fv.fieldValue }}</span>
            </div>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 报名列表弹层 -->
    <van-popup
      v-model:show="registrationListVisible"
      class="accommodation-popup-shell"
      position="bottom"
      round
      :style="{ height: '75%' }"
    >
      <div class="accommodation-list-popup">
        <div class="popup-header">
          <h2 class="popup-title">我的报名记录</h2>
          <button class="popup-close" type="button" @click="registrationListVisible = false">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        <div class="accommodation-list-body">
          <div v-if="mySubmissions.length === 0" class="accommodation-list-empty">
            <van-icon name="records" size="40" color="#d4c5b0" />
            <p>暂无报名记录</p>
          </div>
          <div v-else class="accommodation-list-items">
            <button
              v-for="item in mySubmissions"
              :key="item.id"
              class="accommodation-list-item"
              type="button"
              @click="onRegistrationListItemClick(item)"
            >
              <div class="accommodation-item-main">
                <div class="accommodation-item-name">{{ item.activityTitle }}</div>
                <div class="accommodation-item-info">
                  <span>{{ formatTimeRange(item.startTime, item.endTime) }}</span>
                </div>
              </div>
              <span class="status-pill" :class="getStatusType(item.status)">{{ getStatusLabel(item.status) }}</span>
            </button>
          </div>
        </div>
      </div>
    </van-popup>

    <!-- 修改密码弹层 -->
    <van-popup
      v-model:show="passwordVisible"
      class="accommodation-popup-shell"
      position="bottom"
      round
      :close-on-click-overlay="false"
      @click-overlay="onPasswordCancel"
    >
      <div class="accommodation-popup">
        <div class="popup-header">
          <h2 class="popup-title">修改密码</h2>
          <button class="popup-close" type="button" @click="onPasswordCancel" :disabled="passwordSubmitLoading">
            <van-icon name="cross" size="20" />
          </button>
        </div>
        
        <div class="popup-body" v-if="!passwordSubmitted">
          <!-- 错误提示 -->
          <div v-if="passwordError" class="form-error-message">
            <van-icon name="warning-o" size="16" />
            <span>{{ passwordError }}</span>
          </div>
          
          <div class="form-body">
            <div class="form-field">
              <div class="form-field-header">
                <label class="form-field-label">
                  旧密码
                  <span class="form-field-required">*</span>
                </label>
              </div>
              <van-field
                v-model="passwordForm.oldPassword"
                placeholder="请输入旧密码"
                type="password"
                required
              />
            </div>
            
            <div class="form-field">
              <div class="form-field-header">
                <label class="form-field-label">
                  新密码
                  <span class="form-field-required">*</span>
                </label>
              </div>
              <van-field
                v-model="passwordForm.newPassword"
                placeholder="请输入新密码（至少6位）"
                type="password"
                required
              />
            </div>
            
            <div class="form-field">
              <div class="form-field-header">
                <label class="form-field-label">
                  重复新密码
                  <span class="form-field-required">*</span>
                </label>
              </div>
              <van-field
                v-model="passwordForm.confirmPassword"
                placeholder="请再次输入新密码"
                type="password"
                required
              />
            </div>
          </div>
        </div>
        
        <!-- 提交成功 -->
        <div v-else class="form-success">
          <van-icon name="checked" size="48" color="#07c160" />
          <p>密码修改成功!</p>
        </div>
        
        <div class="popup-footer" v-if="!passwordSubmitted">
          <button
            class="submit-btn"
            type="button"
            :disabled="passwordSubmitLoading"
            @click="onPasswordSubmit"
          >
            {{ passwordSubmitLoading ? '提交中...' : '确认修改' }}
          </button>
        </div>
      </div>
    </van-popup>

    <MobileTabbar active="/mobile/profile" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, onActivated, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showLoadingToast, closeToast } from 'vant'
import { MobileProfileApi, type MySubmissionVO, type UserProfileVO, type MySubmissionDetailVO, type MyAccommodationVO, type FormDetailVO, type FormDetailFieldVO } from '@/api/fabaosi/mobile-profile'
import MobileTabbar from './components/MobileTabbar.vue'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'
import { MobileDictApi } from '@/api/fabaosi/mobile-dict'
import { getCurrentUser, isMobileTokenValid, removeMobileToken } from '@/utils/mobile-auth'
import { autoFillFormFields } from '@/utils/user-profile-mapping'

defineOptions({ name: 'MobileProfile' })

interface FeatureItem {
  label: string
  icon: string
  className: string
  path?: string
}

interface RegistrationDisplay {
  id: string | number
  activityId: number
  title: string
  time: string
  statusLabel: string
  statusType: string
}

const router = useRouter()
const loading = ref(false)
const logoutLoading = ref(false)
const showLogoutConfirm = ref(false)
const isActiveResident = ref(false)

// 报名详情弹层
const showDetailDialog = ref(false)
const detailData = reactive({
  id: 0,
  activityTitle: '',
  statusLabel: '',
  statusType: '',
  rejectReason: '',
  fieldValues: [] as Array<{ fieldCode: string; fieldName: string; fieldValue: string }>
})
const userInfo = ref<UserProfileVO>({
  userId: 0,
  name: '',
  mobile: '',
  nickname: '',
  gender: '',
  birthday: '',
  education: '',
  address: '',
  buddhistExperience: '',
  avatar: ''
})
const mySubmissions = ref<MySubmissionVO[]>([])
const myAccommodations = ref<MyAccommodationVO[]>([])

// 住宿申请弹层相关
const accommodationVisible = ref(false)
const accommodationSubmitted = ref(false)
const accommodationSubmitLoading = ref(false)
const formLoading = ref(false)
const accommodationError = ref('') // 错误提示信息
const accommodationForm = ref<FormDetailVO | null>(null)
const accommodationFormData = reactive<Record<string, any>>({})
// 住宿申请选择器
const accommodationPickerVisible = ref(false)
const accommodationCurrentPickerField = ref('')
const accommodationPickerOptions = ref<{ text: string; value: string }[]>([])
// 住宿申请日期选择器
const accommodationDatePickerVisible = ref(false)
const accommodationCurrentDateField = ref('')
const accommodationSelectedDate = ref<string[]>([])
// 字典缓存
const dictOptionsCache = reactive<Record<string, { label: string; value: string }[]>>({})

// 助念申请弹层相关
const zhunianVisible = ref(false)
const zhunianSubmitted = ref(false)
const zhunianSubmitLoading = ref(false)
const zhunianError = ref('') // 错误提示信息
const zhunianForm = ref<FormDetailVO | null>(null)
const zhunianFormData = reactive<Record<string, any>>({})
// 助念申请选择器
const zhunianPickerVisible = ref(false)
const zhunianCurrentPickerField = ref('')
const zhunianPickerOptions = ref<{ text: string; value: string }[]>([])
// 助念申请日期选择器
const zhunianDatePickerVisible = ref(false)
const zhunianCurrentDateField = ref('')
const zhunianSelectedDate = ref<string[]>([])

// 寺务上报弹层相关
const feedbackVisible = ref(false)
const feedbackSubmitted = ref(false)
const feedbackSubmitLoading = ref(false)
const feedbackError = ref('')
const feedbackForm = ref<FormDetailVO | null>(null)
const feedbackFormData = reactive<Record<string, any>>({})
// 寺务上报选择器
const feedbackPickerVisible = ref(false)
const feedbackCurrentPickerField = ref('')
const feedbackPickerOptions = ref<{ text: string; value: string }[]>([])
// 寺务上报日期选择器
const feedbackDatePickerVisible = ref(false)
const feedbackCurrentDateField = ref('')
const feedbackSelectedDate = ref<string[]>([])

// 消息相关
const unreadCount = ref(0)
const totalCount = ref(0)
const messageVisible = ref(false)
const messageList = ref<any[]>([])
const showMessageDetail = ref(false)
const messageDetail = ref<any>({})

// 助念申请记录列表相关
const zhunianListVisible = ref(false)
const zhunianList = ref<any[]>([])
const showZhunianDetail = ref(false)
const zhunianDetail = ref<any>({})

// 寺务上报记录列表相关
const feedbackListVisible = ref(false)
const feedbackList = ref<any[]>([])
const showFeedbackDetail = ref(false)
const feedbackDetail = ref<any>({})

// 修改密码弹层相关
const passwordVisible = ref(false)
const passwordSubmitted = ref(false)
const passwordSubmitLoading = ref(false)
const passwordError = ref('')
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const stats = reactive({
  activityCount: 0,
  trainingCount: 0,
  accommodationCount: 0,
  zhunianCount: 0,
  feedbackCount: 0
})

// featureItems no longer used - buttons are hardcoded in template

const accommodationRecords = computed(() => {
  if (!myAccommodations.value.length) {
    return []
  }
  
  return myAccommodations.value.slice(0, 5).map(item => ({
    id: item.id,
    title: `${item.activityName} - ${item.guestName}`,
    checkIn: formatDate(item.checkInDate),
    checkOut: formatDate(item.checkOutDate),
    status: getAccommodationStatusLabel(item.status),
    bedPath: item.bedPath
  }))
})

const displayStats = computed(() => ({
  activityCount: stats.activityCount || 0,
  trainingCount: stats.trainingCount || 0,
  accommodationCount: stats.accommodationCount || 0,
  zhunianCount: stats.zhunianCount || 0,
  feedbackCount: stats.feedbackCount || 0
}))

const displayRegistrations = computed<RegistrationDisplay[]>(() => {
  if (!mySubmissions.value.length) {
    return []
  }

  return mySubmissions.value.slice(0, 5).map((item) => ({
    id: item.id,
    activityId: item.activityId,
    title: item.activityTitle,
    time: formatTimeRange(item.startTime, item.endTime),
    statusLabel: getStatusLabel(item.status),
    statusType: getStatusType(item.status)
  }))
})

const loadUserInfo = async () => {
  try {
    userInfo.value = await MobileProfileApi.getProfile()
    const currentUser = getCurrentUser()
    if (currentUser && !userInfo.value.name) {
      userInfo.value.name = currentUser.name || ''
      userInfo.value.mobile = currentUser.mobile || ''
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    const currentUser = getCurrentUser()
    if (currentUser) {
      userInfo.value.name = currentUser.name || ''
      userInfo.value.mobile = currentUser.mobile || ''
    }
  }
}

const loadMySubmissions = async () => {
  try {
    mySubmissions.value = await MobileProfileApi.getMySubmissions(20)
    stats.activityCount = mySubmissions.value.length
  } catch (error) {
    console.error('加载报名列表失败:', error)
  }
}

const loadMyAccommodations = async () => {
  try {
    myAccommodations.value = await MobileProfileApi.getMyAccommodations(20)
    stats.accommodationCount = myAccommodations.value.length
  } catch (error) {
    console.error('加载住宿申请列表失败:', error)
  }
}

const loadMyZhunianList = async () => {
  try {
    const list = await MobileProfileApi.getMyZhunianList(200)
    stats.zhunianCount = list.length
  } catch (error) {
    console.error('加载助念申请列表失败:', error)
  }
}

const loadMyFeedbackList = async () => {
  try {
    const list = await MobileProfileApi.getMyFeedbackList(200)
    stats.feedbackCount = list.length
  } catch (error) {
    console.error('加载寺务上报列表失败:', error)
  }
}

const loadUnreadCount = async () => {
  try {
    const userId = userInfo.value.userId
    if (userId) {
      const count = await MobileProfileApi.getUnreadMessageCount(userId)
      unreadCount.value = count
    }
  } catch (error) {
    console.error('加载未读消息数失败:', error)
  }
}

const loadTotalMessageCount = async () => {
  try {
    const userId = userInfo.value.userId
    if (userId) {
      const count = await MobileProfileApi.getTotalMessageCount(userId)
      totalCount.value = count
    }
  } catch (error) {
    console.error('加载总消息数失败:', error)
  }
}

const openMessages = async () => {
  const userId = userInfo.value.userId
  if (!userId) return
  try {
    console.log('[消息] 加载消息列表, userId:', userId)
    messageList.value = await MobileProfileApi.getMyMessages(userId, 1, 50)
    console.log('[消息] 消息列表:', messageList.value)
    messageVisible.value = true
    await loadUnreadCount()
  } catch (error) {
    console.error('加载消息列表失败:', error)
  }
}

const viewMessage = async (msg: any) => {
  const userId = userInfo.value.userId
  if (!userId) return
  try {
    const detail = await MobileProfileApi.getMessageDetail(msg.id, userId)
    messageDetail.value = detail
    showMessageDetail.value = true
    await loadUnreadCount()
  } catch (error) {
    console.error('加载消息详情失败:', error)
  }
}

const openZhunianList = async () => {
  try {
    console.log('[助念申请] 加载助念申请记录列表')
    zhunianList.value = await MobileProfileApi.getMyZhunianList(200)
    console.log('[助念申请] 记录列表:', zhunianList.value)
    zhunianListVisible.value = true
  } catch (error) {
    console.error('加载助念申请记录列表失败:', error)
  }
}

const viewZhunianDetail = async (item: any) => {
  try {
    const detail = await MobileProfileApi.getZhunianDetail(item.id)
    zhunianDetail.value = detail
    showZhunianDetail.value = true
  } catch (error) {
    console.error('加载助念申请详情失败:', error)
  }
}

const openFeedbackList = async () => {
  try {
    console.log('[寺务上报] 加载寺务上报记录列表')
    feedbackList.value = await MobileProfileApi.getMyFeedbackList(200)
    console.log('[寺务上报] 记录列表:', feedbackList.value)
    feedbackListVisible.value = true
  } catch (error) {
    console.error('加载寺务上报记录列表失败:', error)
  }
}

const viewFeedbackDetail = async (item: any) => {
  try {
    const detail = await MobileProfileApi.getFeedbackDetail(item.id)
    feedbackDetail.value = detail
    showFeedbackDetail.value = true
  } catch (error) {
    console.error('加载寺务上报详情失败:', error)
  }
}

const formatDate = (dateStr?: string | number): string => {
  if (!dateStr) return ''
  // 数字时间戳直接解析
  if (typeof dateStr === 'number') {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return String(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
  const str = String(dateStr).replace('T', ' ').replace(/-/g, '/')
  const date = new Date(str)
  if (Number.isNaN(date.getTime())) {
    const parts = String(dateStr).split(/[-\s:]/)
    const y = Number(parts[0])
    const m = Number(parts[1])
    const d = Number(parts[2])
    if (!isNaN(y) && !isNaN(m) && !isNaN(d)) {
      return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    }
    return String(dateStr).split(' ')[0] || String(dateStr)
  }
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 格式化时间为 YYYY-MM-DD HH:mm:ss 格式
const formatDateTime = (dateStr?: string | number): string => {
  if (!dateStr) return ''
  // 数字时间戳直接解析
  if (typeof dateStr === 'number') {
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) return String(dateStr)
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  const str = String(dateStr).replace('T', ' ').replace(/-/g, '/')
  const date = new Date(str)
  if (Number.isNaN(date.getTime())) {
    const parts = String(dateStr).split(/[-\s:]/)
    const y = Number(parts[0])
    const m = Number(parts[1])
    const d = Number(parts[2])
    const h = Number(parts[3] || '0')
    const min = Number(parts[4] || '0')
    const s = Number(parts[5] || '0')
    if (!isNaN(y) && !isNaN(m) && !isNaN(d)) {
      return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')} ${String(h).padStart(2, '0')}:${String(min).padStart(2, '0')}:${String(s).padStart(2, '0')}`
    }
    return String(dateStr).split(' ')[0] || String(dateStr)
  }
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const getAccommodationStatusLabel = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: '待审核',
    APPROVED: '已审核',
    REJECTED: '已拒绝',
    ARRANGED: '已安排'
  }
  return map[status] || '待审核'
}

const getAccommodationStatusType = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: 'pending',
    APPROVED: 'confirmed',
    REJECTED: 'rejected',
    ARRANGED: 'confirmed'
  }
  return map[status] || 'pending'
}

const getZhunianStatusLabel = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: '待审核',
    APPROVED: '已审核',
    REJECTED: '已拒绝'
  }
  return map[status] || '待审核'
}

const getZhunianStatusType = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: 'pending',
    APPROVED: 'confirmed',
    REJECTED: 'rejected'
  }
  return map[status] || 'pending'
}

const getFeedbackStatusLabel = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: '待处理',
    APPROVED: '已处理',
    REJECTED: '已拒绝'
  }
  return map[status] || '待处理'
}

const getFeedbackStatusType = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: 'pending',
    APPROVED: 'confirmed',
    REJECTED: 'rejected'
  }
  return map[status] || 'pending'
}

onMounted(async () => {
  if (!isMobileTokenValid()) {
    router.push('/mobile/user/login?redirect=' + encodeURIComponent('/mobile/profile'))
    return
  }

  loading.value = true
  await Promise.all([loadUserInfo(), loadMySubmissions(), loadMyAccommodations(), loadMyZhunianList(), loadMyFeedbackList()])
  await Promise.all([loadUnreadCount(), loadTotalMessageCount()])
  // 最后检查是否为在住人员
  try {
    isActiveResident.value = await MobileProfileApi.checkActiveResident()
  } catch {
    isActiveResident.value = false
  }
  loading.value = false
})

// 页面激活时刷新数据（从编辑页面返回时）
onActivated(async () => {
  if (isMobileTokenValid()) {
    loading.value = true
    await Promise.all([loadUserInfo(), loadMySubmissions(), loadMyAccommodations()])
    await Promise.all([loadUnreadCount(), loadTotalMessageCount()])
    loading.value = false
  }
})

const maskMobile = (mobile?: string): string => {
  if (!mobile) return ''
  return mobile.replace(/^(\d{3})\d{4}(\d{4})$/, '$1****$2')
}

const getStatusLabel = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: '待确认',
    APPROVED: '已通过',
    REJECTED: '已拒绝'
  }
  return map[status] || '待确认'
}

const getStatusType = (status: string): string => {
  const map: Record<string, string> = {
    PENDING: 'pending',
    APPROVED: 'confirmed',
    REJECTED: 'rejected'
  }
  return map[status] || 'pending'
}

const formatTimeRange = (startTime?: string | number, endTime?: string | number): string => {
  if (!startTime && !endTime) return ''

  const formatDate = (dateStr?: string | number, omitYear = false): string => {
    if (!dateStr) return ''
    // 数字时间戳直接解析
    if (typeof dateStr === 'number') {
      const date = new Date(dateStr)
      if (isNaN(date.getTime())) return String(dateStr)
      const year = date.getFullYear()
      const month = date.getMonth() + 1
      const day = date.getDate()
      return omitYear ? `${month}月${day}日` : `${year}年${month}月${day}日`
    }
    const str = String(dateStr).replace('T', ' ').replace(/-/g, '/')
    const date = new Date(str)
    if (Number.isNaN(date.getTime())) {
      const parts = String(dateStr).split(/[-\s:]/)
      const y = Number(parts[0])
      const m = Number(parts[1])
      const d = Number(parts[2])
      if (!isNaN(y) && !isNaN(m) && !isNaN(d)) {
        return omitYear ? `${m}月${d}日` : `${y}年${m}月${d}日`
      }
      return String(dateStr).split(' ')[0] || String(dateStr)
    }
    const year = date.getFullYear()
    const month = date.getMonth() + 1
    const day = date.getDate()
    return omitYear ? `${month}月${day}日` : `${year}年${month}月${day}日`
  }

  const parseDate = (val?: string | number): Date | null => {
    if (!val) return null
    if (typeof val === 'number') return new Date(val)
    return new Date(String(val).replace('T', ' ').replace(/-/g, '/'))
  }
  const startDate = parseDate(startTime)
  const endDate = parseDate(endTime)
  const sameYear =
    startDate &&
    endDate &&
    !Number.isNaN(startDate.getTime()) &&
    !Number.isNaN(endDate.getTime()) &&
    startDate.getFullYear() === endDate.getFullYear()

  const startStr = formatDate(startTime)
  const endStr = formatDate(endTime, Boolean(sameYear))

  if (startStr && endStr) {
    return `${startStr} - ${endStr}`
  }
  return startStr || endStr || ''
}

const onFeatureClick = (item: FeatureItem) => {
  if (item.label === '我的报名') {
    document.querySelector('.content-card')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
    return
  }

  if (item.label === '住宿申请') {
    openAccommodationForm()
    return
  }

  if (item.label === '助念申请') {
    openZhunianForm()
    return
  }

  if (item.label === '事务上报') {
    openFeedbackForm()
    return
  }

  if (item.label === '账号设置') {
    goToSettings()
    return
  }

  if (item.path) {
    router.push(item.path)
    return
  }

  showToast(`${item.label}功能开发中`)
}

const goToSettings = () => {
  showToast('设置功能开发中')
}

const goToEdit = () => {
  router.push('/mobile/profile/edit')
}

const viewAllRegistrations = () => {
  registrationListVisible.value = true
}

const viewAllAccommodations = () => {
  accommodationListVisible.value = true
}

// 报名列表弹层
const registrationListVisible = ref(false)

// 住宿申请列表弹层
const accommodationListVisible = ref(false)

const onRegistrationListItemClick = (item: MySubmissionVO) => {
  registrationListVisible.value = false
  viewSubmissionDetailFromList(item)
}

const onAccommodationListItemClick = (item: MyAccommodationVO) => {
  accommodationListVisible.value = false
  viewAccommodationDetail(item)
}

// 从列表查看报名详情
const viewSubmissionDetailFromList = async (item: MySubmissionVO) => {
  showLoadingToast({ message: '加载中...', forbidClick: true, duration: 0 })
  
  try {
    const detail = await MobileProfileApi.getSubmissionDetail(Number(item.id))
    
    detailData.id = detail.id
    detailData.activityTitle = detail.activityTitle
    detailData.rejectReason = detail.rejectReason || ''
    detailData.fieldValues = detail.fieldValues || []
    
    // 转换状态显示
    const statusMap: Record<string, { label: string; type: string }> = {
      'PENDING': { label: '待确认', type: 'pending' },
      'APPROVED': { label: '已通过', type: 'confirmed' },
      'REJECTED': { label: '已拒绝', type: 'rejected' }
    }
    const statusInfo = statusMap[detail.status] || { label: detail.status, type: 'pending' }
    detailData.statusLabel = statusInfo.label
    detailData.statusType = statusInfo.type
    
    showDetailDialog.value = true
  } catch (error) {
    console.error('获取报名详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    closeToast()
  }
}

// 查看报名详情
const viewSubmissionDetail = async (item: RegistrationDisplay) => {
  showLoadingToast({ message: '加载中...', forbidClick: true, duration: 0 })
  
  try {
    const detail = await MobileProfileApi.getSubmissionDetail(Number(item.id))
    
    detailData.id = detail.id
    detailData.activityTitle = detail.activityTitle
    detailData.rejectReason = detail.rejectReason || ''
    detailData.fieldValues = detail.fieldValues || []
    
    // 转换状态显示
    const statusMap: Record<string, { label: string; type: string }> = {
      'PENDING': { label: '待确认', type: 'pending' },
      'APPROVED': { label: '已通过', type: 'confirmed' },
      'REJECTED': { label: '已拒绝', type: 'rejected' }
    }
    const statusInfo = statusMap[detail.status] || { label: detail.status, type: 'pending' }
    detailData.statusLabel = statusInfo.label
    detailData.statusType = statusInfo.type
    
    showDetailDialog.value = true
  } catch (error) {
    console.error('获取报名详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    closeToast()
  }
}

// 关闭详情弹层
const closeDetailDialog = () => {
  showDetailDialog.value = false
}

// 格式化字段显示值（处理性别、日期等特殊字段的显示转换）
const formatFieldDisplayValue = (field: { fieldCode: string; fieldValue: string }): string => {
  if (!field.fieldValue) return ''
  const code = (field.fieldCode || '').toLowerCase()
  const value = field.fieldValue

  // 性别字段转换
  if (code === 'gender' || code === 'sex' || code === 'xingbie' || code === '性别') {
    const val = value.toLowerCase()
    if (val === 'man' || val === 'male' || val === 'm' || val === '男') return '男'
    if (val === 'woman' || val === 'female' || val === 'f' || val === '女') return '女'
    if (value === '男' || value === '女') return value
  }

  // 日期字段：去掉 T 后面的时间部分，只显示 YYYY-MM-DD
  if (code === 'birthday' || code === 'csrq' || code === 'birth' || code === 'birthdate' || code === '出生年月日' || code === '生日') {
    if (value.includes('T')) {
      return value.split('T')[0]
    }
  }

  return value
}

const applyAccommodation = (item?: MyAccommodationVO) => {
  if (item) {
    // 如果传入了item，显示详情
    viewAccommodationDetail(item)
  } else {
    // 否则打开住宿申请弹层
    openAccommodationForm()
  }
}

// 加载住宿申请表单
const openAccommodationForm = async () => {
  accommodationSubmitted.value = false
  accommodationError.value = '' // 清空错误提示
  accommodationVisible.value = true
  formLoading.value = true
  
  try {
    // 根据form_type='accommodation'动态获取表单
    accommodationForm.value = await MobileProfileApi.getAccommodationForm()
    
    // 清空表单数据
    Object.keys(accommodationFormData).forEach(key => delete accommodationFormData[key])
    
    // 自动填充当前用户信息（使用统一映射配置）
    const currentUser = getCurrentUser()
    if (currentUser && accommodationForm.value?.fields) {
      autoFillFormFields(accommodationForm.value.fields, currentUser, accommodationFormData)
    }
  } catch (error) {
    console.error('加载住宿表单失败:', error)
    showToast('加载住宿表单失败')
    accommodationVisible.value = false
  } finally {
    formLoading.value = false
  }
}

// 关闭住宿申请弹层
const onAccommodationCancel = () => {
  if (accommodationSubmitLoading.value) return
  accommodationVisible.value = false
}

// 提交后关闭
const onAccommodationClose = () => {
  accommodationVisible.value = false
  accommodationSubmitted.value = false
}

// 解析选择项（手动或字典）
const parseAccommodationOptions = (field: FormDetailFieldVO): { text: string; value: string }[] => {
  if (field.optionSource === 'DICT' && field.optionDictType) {
    const cacheKey = field.optionDictType
    const options = (dictOptionsCache[cacheKey] || []).map(item => ({ text: item.label, value: item.value }))
    
    // 性别字段特殊处理：将选项中的英文值转换为中文标签
    if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
      return options.map(opt => {
        const v = (opt.value || '').toLowerCase()
        if (v === 'man' || v === 'male' || v === 'm') return { ...opt, text: '男' }
        if (v === 'woman' || v === 'female' || v === 'f') return { ...opt, text: '女' }
        return opt
      })
    }
    
    return options
  }
  if (field.optionSource === 'MANUAL' && field.optionItems) {
    try {
      const options = JSON.parse(field.optionItems).map((item: any) => ({ text: item.label, value: item.value }))
      
      // 性别字段特殊处理：将选项中的英文值转换为中文标签
      if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
        return options.map(opt => {
          const v = (opt.value || '').toLowerCase()
          if (v === 'man' || v === 'male' || v === 'm') return { ...opt, text: '男' }
          if (v === 'woman' || v === 'female' || v === 'f') return { ...opt, text: '女' }
          return opt
        })
      }
      
      return options
    } catch {
      return []
    }
  }
  return []
}

// 获取选项显示标签
const getAccommodationDisplayLabel = (field: FormDetailFieldVO, value: any): string => {
  if (!value && value !== 0) return ''
  
  // 性别字段特殊处理：兼容所有英文性别值（MAN/WOMAN/man/woman/male/female）
  if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
    const v = String(value).toLowerCase()
    if (v === 'man' || v === 'male' || v === 'm' || value === '男') return '男'
    if (v === 'woman' || v === 'female' || v === 'f' || value === '女') return '女'
  }
  
  const options = parseAccommodationOptions(field)
  const option = options.find(item => item.value === value || item.value === String(value))
  return option ? option.text : String(value)
}

// 打开选择器
const openAccommodationPicker = (field: FormDetailFieldVO) => {
  accommodationCurrentPickerField.value = 'field_' + field.fieldCode
  accommodationPickerOptions.value = parseAccommodationOptions(field)
  accommodationPickerVisible.value = true
}

// 确认选择
const onAccommodationPickerConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    accommodationFormData[accommodationCurrentPickerField.value] = selectedOptions[0].value
  }
  accommodationPickerVisible.value = false
}

// 打开日期选择器
const openAccommodationDatePicker = (field: FormDetailFieldVO) => {
  accommodationCurrentDateField.value = 'field_' + field.fieldCode
  const existingValue = accommodationFormData[accommodationCurrentDateField.value] || ''
  if (existingValue && typeof existingValue === 'string' && existingValue.includes('-')) {
    const parts = existingValue.split('-')
    accommodationSelectedDate.value = parts
  } else {
    const now = new Date()
    accommodationSelectedDate.value = [
      String(now.getFullYear()),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0')
    ]
  }
  accommodationDatePickerVisible.value = true
}

// 确认日期选择
const onAccommodationDateConfirm = ({ selectedValues }: any) => {
  const [year, month, day] = selectedValues
  const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  accommodationFormData[accommodationCurrentDateField.value] = dateStr
  accommodationDatePickerVisible.value = false
}

// 提交住宿申请
const onAccommodationSubmit = async () => {
  if (!accommodationForm.value) return

  // 清空之前的错误提示
  accommodationError.value = ''

  // 验证必填字段
  for (const field of accommodationForm.value.fields) {
    if (field.required) {
      const value = accommodationFormData['field_' + field.fieldCode]
      if (!value || (typeof value === 'string' && value.trim() === '')) {
        accommodationError.value = `请填写${field.label}`
        return
      }
    }
  }

  // 验证手机号
  const phoneRegex = /^1[3-9]\d{9}$/
  for (const field of accommodationForm.value.fields) {
    const fieldCode = field.fieldCode.toLowerCase()
    if (fieldCode.includes('phone') || fieldCode.includes('mobile')) {
      const fieldKey = 'field_' + field.fieldCode
      const value = accommodationFormData[fieldKey]
      if (value && !phoneRegex.test(value)) {
        accommodationError.value = '请输入正确的11位手机号'
        return
      }
    }
  }

  accommodationSubmitLoading.value = true

  try {
    const values = accommodationForm.value.fields.map(field => ({
      fieldCode: field.fieldCode,
      value: String(accommodationFormData['field_' + field.fieldCode] || '')
    }))

    await MobileProfileApi.submitAccommodation({
      formId: accommodationForm.value.id,
      bizType: 'accommodation',
      bizId: null,
      values
    })

    accommodationSubmitted.value = true
    // 刷新住宿申请列表
    await loadMyAccommodations()
  } catch (error: any) {
    console.error('住宿申请失败:', error)
    const errorStr = error?.errorCode || error?.response?.data?.errorCode || ''
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    
    // 设置错误提示信息，不使用toast
    if (errorStr === 'FORM_SUBMISSION_DUPLICATE' || errorCodeStr(error, '1200004003')) {
      accommodationError.value = '您已经申请过住宿，请勿重复申请'
    } else if (errorMsg.includes('重复')) {
      accommodationError.value = errorMsg
    } else if (errorStr === 'FORM_SUBMISSION_BLACKLIST' || errorCodeStr(error, '1200004004')) {
      // 黑名单错误
      accommodationError.value = errorMsg
    } else {
      accommodationError.value = errorMsg || '申请失败，请重试'
    }
  } finally {
    accommodationSubmitLoading.value = false
  }
}

// 检查错误码
const errorCodeStr = (error: any, expected: string): boolean => {
  try {
    const data = error?.response?.data || error
    return String(data.code) === expected || data.errorCode === expected
  } catch {
    return false
  }
}

// ==================== 助念申请相关函数 ====================

// 加载助念申请表单
const openZhunianForm = async () => {
  zhunianSubmitted.value = false
  zhunianError.value = '' // 清空错误提示
  zhunianVisible.value = true
  formLoading.value = true
  
  try {
    // 根据form_type='zhunian'动态获取表单
    zhunianForm.value = await MobileProfileApi.getZhunianForm()
    
    // 清空表单数据
    Object.keys(zhunianFormData).forEach(key => delete zhunianFormData[key])
    
    // 自动填充当前用户信息（使用统一映射配置）
    const currentUser = getCurrentUser()
    if (currentUser && zhunianForm.value?.fields) {
      autoFillFormFields(zhunianForm.value.fields, currentUser, zhunianFormData)
    }
  } catch (error) {
    console.error('加载助念表单失败:', error)
    showToast('加载助念表单失败')
    zhunianVisible.value = false
  } finally {
    formLoading.value = false
  }
}

// 关闭助念申请弹层
const onZhunianCancel = () => {
  if (zhunianSubmitLoading.value) return
  zhunianVisible.value = false
}

// 提交后关闭
const onZhunianClose = () => {
  zhunianVisible.value = false
  zhunianSubmitted.value = false
}

// 解析选择项（手动或字典）
const parseZhunianOptions = (field: FormDetailFieldVO): { text: string; value: string }[] => {
  if (field.optionSource === 'DICT' && field.optionDictType) {
    const cacheKey = field.optionDictType
    const options = (dictOptionsCache[cacheKey] || []).map(item => ({ text: item.label, value: item.value }))
    
    // 性别字段特殊处理：将选项中的英文值转换为中文标签
    if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
      return options.map(opt => {
        const v = (opt.value || '').toLowerCase()
        if (v === 'man' || v === 'male' || v === 'm') return { ...opt, text: '男' }
        if (v === 'woman' || v === 'female' || v === 'f') return { ...opt, text: '女' }
        return opt
      })
    }
    
    return options
  }
  if (field.optionSource === 'MANUAL' && field.optionItems) {
    try {
      const options = JSON.parse(field.optionItems).map((item: any) => ({ text: item.label, value: item.value }))
      
      // 性别字段特殊处理：将选项中的英文值转换为中文标签
      if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
        return options.map(opt => {
          const v = (opt.value || '').toLowerCase()
          if (v === 'man' || v === 'male' || v === 'm') return { ...opt, text: '男' }
          if (v === 'woman' || v === 'female' || v === 'f') return { ...opt, text: '女' }
          return opt
        })
      }
      
      return options
    } catch {
      return []
    }
  }
  return []
}

// 获取选项显示标签
const getZhunianDisplayLabel = (field: FormDetailFieldVO, value: any): string => {
  if (!value && value !== 0) return ''
  
  // 性别字段特殊处理：兼容所有英文性别值（MAN/WOMAN/man/woman/male/female）
  if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
    const v = String(value).toLowerCase()
    if (v === 'man' || v === 'male' || v === 'm' || value === '男') return '男'
    if (v === 'woman' || v === 'female' || v === 'f' || value === '女') return '女'
  }
  
  const options = parseZhunianOptions(field)
  const option = options.find(item => item.value === value || item.value === String(value))
  return option ? option.text : String(value)
}

// 打开选择器
const openZhunianPicker = (field: FormDetailFieldVO) => {
  zhunianCurrentPickerField.value = 'field_' + field.fieldCode
  zhunianPickerOptions.value = parseZhunianOptions(field)
  zhunianPickerVisible.value = true
}

// 确认选择
const onZhunianPickerConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    zhunianFormData[zhunianCurrentPickerField.value] = selectedOptions[0].value
  }
  zhunianPickerVisible.value = false
}

// 打开日期选择器
const openZhunianDatePicker = (field: FormDetailFieldVO) => {
  zhunianCurrentDateField.value = 'field_' + field.fieldCode
  const existingValue = zhunianFormData[zhunianCurrentDateField.value] || ''
  if (existingValue && typeof existingValue === 'string' && existingValue.includes('-')) {
    const parts = existingValue.split('-')
    zhunianSelectedDate.value = parts
  } else {
    const now = new Date()
    zhunianSelectedDate.value = [
      String(now.getFullYear()),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0')
    ]
  }
  zhunianDatePickerVisible.value = true
}

// 确认日期选择
const onZhunianDateConfirm = ({ selectedValues }: any) => {
  const [year, month, day] = selectedValues
  const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  zhunianFormData[zhunianCurrentDateField.value] = dateStr
  zhunianDatePickerVisible.value = false
}

// 提交助念申请
const onZhunianSubmit = async () => {
  if (!zhunianForm.value) return

  // 清空之前的错误提示
  zhunianError.value = ''

  // 验证必填字段
  for (const field of zhunianForm.value.fields) {
    if (field.required) {
      const value = zhunianFormData['field_' + field.fieldCode]
      if (!value || (typeof value === 'string' && value.trim() === '')) {
        zhunianError.value = `请填写${field.label}`
        return
      }
    }
  }

  // 验证手机号
  const phoneRegex = /^1[3-9]\d{9}$/
  for (const field of zhunianForm.value.fields) {
    const fieldCode = field.fieldCode.toLowerCase()
    if (fieldCode.includes('phone') || fieldCode.includes('mobile')) {
      const fieldKey = 'field_' + field.fieldCode
      const value = zhunianFormData[fieldKey]
      if (value && !phoneRegex.test(value)) {
        zhunianError.value = '请输入正确的11位手机号'
        return
      }
    }
  }

  zhunianSubmitLoading.value = true

  try {
    const values = zhunianForm.value.fields.map(field => ({
      fieldCode: field.fieldCode,
      value: String(zhunianFormData['field_' + field.fieldCode] || '')
    }))

    await MobileProfileApi.submitAccommodation({
      formId: zhunianForm.value.id,
      bizType: 'zhunian',
      bizId: null,
      values
    })

    zhunianSubmitted.value = true
  } catch (error: any) {
    console.error('助念申请失败:', error)
    const errorStr = error?.errorCode || error?.response?.data?.errorCode || ''
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    
    // 设置错误提示信息，不使用toast
    if (errorStr === 'FORM_SUBMISSION_DUPLICATE' || errorCodeStr(error, '1200004003')) {
      zhunianError.value = '您已经申请过助念，请勿重复申请'
    } else if (errorMsg.includes('重复')) {
      zhunianError.value = errorMsg
    } else if (errorStr === 'FORM_SUBMISSION_BLACKLIST' || errorCodeStr(error, '1200004004')) {
      // 黑名单错误
      zhunianError.value = errorMsg
    } else {
      zhunianError.value = errorMsg || '申请失败，请重试'
    }
  } finally {
    zhunianSubmitLoading.value = false
  }
}

// ========== 寺务上报相关 ==========

const openFeedbackForm = async () => {
  feedbackSubmitted.value = false
  feedbackError.value = ''
  feedbackVisible.value = true
  formLoading.value = true
  
  try {
    feedbackForm.value = await MobileProfileApi.getFeedbackForm()
    
    // 加载字典选项：遍历所有使用DICT来源的字段，预加载字典数据
    if (feedbackForm.value?.fields) {
      const dictTypes = new Set<string>()
      for (const field of feedbackForm.value.fields) {
        if (field.optionSource === 'DICT' && field.optionDictType) {
          dictTypes.add(field.optionDictType)
        }
      }
      // 并行加载所有字典数据
      await Promise.all(
        Array.from(dictTypes).map(async (type) => {
          if (!dictOptionsCache[type]) {
            try {
              const data = await MobileDictApi.getDictDataByType(type)
              dictOptionsCache[type] = data
            } catch (e) {
              console.error(`加载字典${type}失败:`, e)
            }
          }
        })
      )
    }
    
    Object.keys(feedbackFormData).forEach(key => delete feedbackFormData[key])
    
    const currentUser = getCurrentUser()
    if (currentUser && feedbackForm.value?.fields) {
      autoFillFormFields(feedbackForm.value.fields, currentUser, feedbackFormData)
      // 性别智能匹配
      const gfs = feedbackForm.value.fields.filter(f => f.fieldCode === 'gender' || f.fieldCode === 'sex' || f.fieldCode === '性别')
      for (const gf of gfs) {
        const raw = currentUser.gender
        if (raw) {
          const opts = parseFeedbackOptions(gf)
          let mv = ''
          if (raw === 'male') mv = opts.find(o => o.value === 'male' || o.value === 'MAN' || o.value === 'man' || o.value === '男' || o.value === '1')?.value || ''
          else if (raw === 'female') mv = opts.find(o => o.value === 'female' || o.value === 'WOMAN' || o.value === 'woman' || o.value === '女' || o.value === '2')?.value || ''
          if (mv) { feedbackFormData['field_' + gf.fieldCode] = mv }
        }
      }
      // 法名调试
      console.log('法名填充:', feedbackFormData['field_faming'], feedbackFormData['field_法名'], getCurrentUser()?.nickname)
    }
  } catch (error) {
    console.error('加载寺务上报表单失败:', error)
    showToast('加载寺务上报表单失败')
    feedbackVisible.value = false
  } finally {
    formLoading.value = false
  }
}

const onFeedbackCancel = () => {
  if (feedbackSubmitLoading.value) return
  feedbackVisible.value = false
  feedbackSubmitted.value = false
  feedbackError.value = ''
}

const onFeedbackClose = () => {
  feedbackVisible.value = false
  feedbackSubmitted.value = false
}

const getFeedbackDisplayLabel = (field: FormDetailFieldVO, value: any): string => {
  if (!value && value !== 0) return ''
  
  // 性别字段特殊处理：兼容所有英文性别值
  if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
    const v = String(value).toLowerCase()
    if (v === 'man' || v === 'male' || v === 'm' || value === '男') return '男'
    if (v === 'woman' || v === 'female' || v === 'f' || value === '女') return '女'
  }
  
  const options = parseFeedbackOptions(field)
  const option = options.find((item: any) => item.value === value || item.value === String(value))
  return option ? option.text : value
}

const parseFeedbackOptions = (field: FormDetailFieldVO): { text: string; value: string }[] => {
  if (field.optionSource === 'DICT' && field.optionDictType) {
    const cacheKey = field.optionDictType
    const options = (dictOptionsCache[cacheKey] || []).map(item => ({ text: item.label, value: item.value }))
    if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
      return options.map(opt => {
        const v = (opt.value || '').toLowerCase()
        if (v === 'man' || v === 'male' || v === 'm') return { ...opt, text: '男' }
        if (v === 'woman' || v === 'female' || v === 'f') return { ...opt, text: '女' }
        return opt
      })
    }
    return options
  }
  if (field.optionSource === 'MANUAL' && field.optionItems) {
    try {
      return JSON.parse(field.optionItems).map((item: any) => ({ text: item.label, value: item.value }))
    } catch {
      return []
    }
  }
  return []
}

const openFeedbackPicker = (field: FormDetailFieldVO) => {
  feedbackCurrentPickerField.value = field.fieldCode
  feedbackPickerOptions.value = parseFeedbackOptions(field).map(item => ({ text: item.text, value: item.value }))
  feedbackPickerVisible.value = true
}

const onFeedbackPickerConfirm = ({ selectedOptions }: any) => {
  if (selectedOptions && selectedOptions[0]) {
    feedbackFormData['field_' + feedbackCurrentPickerField.value] = selectedOptions[0].value
  }
  feedbackPickerVisible.value = false
}

const openFeedbackDatePicker = (field: FormDetailFieldVO) => {
  feedbackCurrentDateField.value = field.fieldCode
  const currentValue = feedbackFormData['field_' + field.fieldCode] || ''
  if (currentValue && typeof currentValue === 'string' && currentValue.includes('-')) {
    const parts = currentValue.split(/[\sT]/)[0].split('-')
    feedbackSelectedDate.value = parts
  } else {
    const now = new Date()
    feedbackSelectedDate.value = [
      String(now.getFullYear()),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0')
    ]
  }
  feedbackDatePickerVisible.value = true
}

const onFeedbackDateConfirm = ({ selectedValues }: any) => {
  if (selectedValues && selectedValues.length >= 3) {
    const [year, month, day] = selectedValues
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
    feedbackFormData['field_' + feedbackCurrentDateField.value] = dateStr
  }
  feedbackDatePickerVisible.value = false
}

const onFeedbackSubmit = async () => {
  if (!feedbackForm.value) return

  feedbackError.value = ''

  for (const field of feedbackForm.value.fields) {
    if (field.required) {
      const value = feedbackFormData['field_' + field.fieldCode]
      if (!value || (typeof value === 'string' && value.trim() === '')) {
        feedbackError.value = `请填写${field.label}`
        return
      }
    }
  }

  feedbackSubmitLoading.value = true

  try {
    const values = feedbackForm.value.fields.map(field => ({
      fieldCode: field.fieldCode,
      value: String(feedbackFormData['field_' + field.fieldCode] || '')
    }))

    await MobileProfileApi.submitAccommodation({
      formId: feedbackForm.value.id,
      bizType: 'feedback',
      bizId: null,
      values
    })

    feedbackSubmitted.value = true
  } catch (error: any) {
    console.error('寺务上报失败:', error)
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    feedbackError.value = errorMsg || '上报失败，请重试'
  } finally {
    feedbackSubmitLoading.value = false
  }
}

// 打开密码修改弹层
const openPasswordDialog = () => {
  // 清空表单
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordError.value = ''
  passwordSubmitted.value = false
  passwordVisible.value = true
}

// 关闭密码修改弹层
const onPasswordCancel = () => {
  if (passwordSubmitLoading.value) return
  passwordVisible.value = false
}

// 提交密码修改
const onPasswordSubmit = async () => {
  // 清空之前的错误提示
  passwordError.value = ''
  
  // 验证表单
  if (!passwordForm.oldPassword) {
    passwordError.value = '请输入旧密码'
    return
  }
  if (!passwordForm.newPassword) {
    passwordError.value = '请输入新密码'
    return
  }
  if (passwordForm.newPassword.length < 6) {
    passwordError.value = '新密码至少需要6位'
    return
  }
  if (!passwordForm.confirmPassword) {
    passwordError.value = '请再次输入新密码'
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    passwordError.value = '两次输入的新密码不一致'
    return
  }
  
  passwordSubmitLoading.value = true
  
  try {
    await MobileProfileApi.updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    
    passwordSubmitted.value = true
  } catch (error: any) {
    console.error('修改密码失败:', error)
    const errorStr = error?.errorCode || error?.response?.data?.errorCode || ''
    const errorMsg = error?.message || error?.response?.data?.msg || ''
    
    // 设置错误提示信息
    if (errorStr === 'APP_USER_PASSWORD_ERROR' || errorCodeStr(error, '1200002002')) {
      passwordError.value = '旧密码错误，请重新输入'
    } else {
      passwordError.value = errorMsg || '修改密码失败，请重试'
    }
  } finally {
    passwordSubmitLoading.value = false
  }
}

// 查看住宿申请详情
const viewAccommodationDetail = async (item: MyAccommodationVO) => {
  showLoadingToast({ message: '加载中...', forbidClick: true, duration: 0 })
  
  try {
    const detail = await MobileProfileApi.getAccommodationDetail(item.id)
    
    // 复用报名详情弹层的数据结构
    detailData.id = detail.id
    detailData.activityTitle = detail.activityName || '自主申请'
    detailData.rejectReason = detail.rejectReason || ''
    
    // 处理表单字段值
    // 如果审核通过且有审核后的时间，过滤掉表单中的入住/离开时间字段避免重复显示
    const hasAuditTimes = (detail.status === 'APPROVED' || detail.status === 'ARRANGED') && (detail.checkInDate || detail.checkOutDate)
    const excludeFieldCodes = hasAuditTimes 
      ? ['zhurtime', 'zhustime', 'checkInDate', 'livebegindate', 'ruzhuenddate', 'livebegindate', 'liveenddate', 
         'churtime', 'checkOutDate', 'livebegindate', 'liveenddate',
         'zhuriqi', 'likaishijian', 'ruzhuenddate', 'checkInDate', 'checkOutDate']
      : []
    
    const processedFieldValues = (detail.fieldValues || [])
      .filter(field => !excludeFieldCodes.includes(field.fieldCode.toLowerCase()))
      .map(field => {
      let value = field.fieldValue || ''
      
      // 手机号格式化：去掉小数点后面的0
      if (field.fieldCode === 'mobile' && value.includes('.')) {
        value = value.split('.')[0]
      }
      
      // 年龄格式化：去掉小数点后面的0
      if (field.fieldCode === 'age' && value.includes('.')) {
        value = value.split('.')[0]
      }
      
      // 性别格式化（支持gender和sex两种字段名，兼容多种英文值）
      if (field.fieldCode === 'gender' || field.fieldCode === 'sex') {
        const v = value.toLowerCase()
        if (v === 'man' || v === 'male' || v === 'm' || value === '男') value = '男'
        else if (v === 'woman' || v === 'female' || v === 'f' || value === '女') value = '女'
      }
      
      return {
        fieldCode: field.fieldCode,
        fieldName: field.fieldName, // 直接使用后端返回的fieldName（来自数据库label）
        fieldValue: value
      }
    })
    
    // 添加基本信息到fieldValues
    const basicFields: Array<{ fieldCode: string; fieldName: string; fieldValue: string }> = []
    
    // 添加性别（如果表单字段中没有）
    const hasGenderInForm = processedFieldValues.some(f => f.fieldCode === 'gender' || f.fieldCode === 'sex')
    const detailGender = detail.gender || (detail as any).sex
    if (!hasGenderInForm && detailGender) {
      let genderText = detailGender
      const dg = detailGender.toLowerCase()
      if (dg === 'man' || dg === 'male' || dg === 'm' || detailGender === '男') genderText = '男'
      else if (dg === 'woman' || dg === 'female' || dg === 'f' || detailGender === '女') genderText = '女'
      
      basicFields.push({
        fieldCode: 'gender',
        fieldName: '性别',
        fieldValue: genderText
      })
    }
    
    // 已审核或已安排状态：添加入住时间、离开时间、床位、备注
    if (detail.status === 'APPROVED' || detail.status === 'ARRANGED') {
      // 添加入住时间
      if (detail.checkInDate) {
        basicFields.push({
          fieldCode: 'checkInDate',
          fieldName: '入住开始时间',
          fieldValue: formatDateTime(detail.checkInDate)
        })
      }
      
      // 添加离开时间
      if (detail.checkOutDate) {
        basicFields.push({
          fieldCode: 'checkOutDate',
          fieldName: '预计离开时间',
          fieldValue: formatDateTime(detail.checkOutDate)
        })
      }
      
      // 添加床位信息（完整地址）
      if (detail.bedPath) {
        basicFields.push({
          fieldCode: 'bedPath',
          fieldName: '分配床位',
          fieldValue: detail.bedPath
        })
      }
      
      // 添加备注
      if (detail.remark) {
        basicFields.push({
          fieldCode: 'remark',
          fieldName: '备注',
          fieldValue: detail.remark
        })
      }
    }
    
    // 合并基本信息和表单字段
    detailData.fieldValues = [...basicFields, ...processedFieldValues]
    
    // 转换状态显示
    const statusMap: Record<string, { label: string; type: string }> = {
      'PENDING': { label: '待审核', type: 'pending' },
      'APPROVED': { label: '已审核', type: 'confirmed' },
      'REJECTED': { label: '已拒绝', type: 'rejected' },
      'ARRANGED': { label: '已安排', type: 'confirmed' }
    }
    const statusInfo = statusMap[detail.status] || { label: detail.statusText || '待审核', type: 'pending' }
    detailData.statusLabel = statusInfo.label
    detailData.statusType = statusInfo.type
    
    showDetailDialog.value = true
  } catch (error) {
    console.error('获取住宿申请详情失败:', error)
    showToast('加载失败，请重试')
  } finally {
    closeToast()
  }
}

const goToActivityDetail = (activityId: number) => {
  if (activityId) {
    router.push(`/mobile/activity/detail/${activityId}`)
  }
}

const onLogout = () => {
  showLogoutConfirm.value = true
}

const cancelLogout = () => {
  if (logoutLoading.value) return
  showLogoutConfirm.value = false
}

const confirmLogout = async () => {
  if (logoutLoading.value) return
  logoutLoading.value = true
  try {
    await MobileAuthApi.logout()
  } catch (error) {
    console.error('退出登录失败:', error)
  }

  removeMobileToken()
  showLogoutConfirm.value = false
  showToast({
    message: '已退出登录',
    duration: 1000
  })
  setTimeout(() => {
    window.location.href = '/mobile/user/login'
  }, 1000)
  logoutLoading.value = false
}
</script>

<style scoped lang="scss">
.mobile-profile {
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  background: #fbfaf5;
  color: #17130f;
}

.scroll-container {
  flex: 1;
  padding: 14px 16px 0;
  overflow-y: auto;
  overflow-x: hidden;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }
}

.user-card {
  padding: 18px 14px 16px;
  overflow: hidden;
  background:
    radial-gradient(circle at 18% 8%, rgba(255, 255, 255, 0.68), transparent 38%),
    linear-gradient(135deg, #eadcc7 0%, #f6ebdc 54%, #ebe4d6 100%);
  border-radius: 12px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.5);
}

.user-info {
  display: flex;
  align-items: center;
  min-height: 72px;
}

.avatar-wrap {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 58px;
  height: 58px;
  background: #fff;
  border-radius: 50%;
}

.avatar-symbol {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  font-size: 24px;
  line-height: 1;
}

.user-detail {
  flex: 1;
  min-width: 0;
  margin-left: 14px;
}

.user-name {
  margin-bottom: 4px;
  overflow: hidden;
  color: #111;
  font-size: 17px;
  font-weight: 700;
  line-height: 1.2;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-dharma,
.user-phone {
  color: #614f40;
  font-size: 12px;
  line-height: 1.45;
}

.action-buttons {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.edit-btn {
  flex: 0 0 auto;
  min-width: 47px;
  height: 28px;
  padding: 0 13px;
  color: #86521b;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.9);
  border: 0;
  border-radius: 15px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  margin-top: 16px;
  padding-top: 15px;
  border-top: 1px solid rgba(215, 198, 176, 0.52);
}

.stat-item {
  display: flex;
  align-items: center;
  flex-direction: column;
  justify-content: center;
}

.stat-num {
  color: #080706;
  font-size: 16px;
  font-weight: 800;
  line-height: 1.1;
}

.stat-label {
  margin-top: 5px;
  color: #6e5b4d;
  font-size: 12px;
  line-height: 1.2;
}

.feature-card,
.content-card,
.logout-btn {
  border: 1px solid #eee4d5;
  box-shadow: 0 1px 5px rgba(70, 49, 24, 0.13);
}

.feature-card {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px 8px;
  margin-top: 14px;
  padding: 24px 16px 22px;
  background: #fffefb;
  border-radius: 12px;
}

.feature-item {
  position: relative;
  display: flex;
  align-items: center;
  flex-direction: column;
  min-width: 0;
  padding: 0;
  color: inherit;
  background: transparent;
  border: 0;

  &:active {
    opacity: 0.72;
  }
}

.feature-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  font-size: 20px;
  line-height: 1;
  color: #17130f;
}

.feature-label {
  margin-top: 8px;
  color: #4b4036;
  font-size: 12px;
  line-height: 1.2;
  white-space: nowrap;
}

.content-card {
  margin-top: 14px;
  padding: 15px 12px 14px;
  background: #fffefb;
  border-radius: 12px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-title {
  position: relative;
  margin: 0;
  padding-left: 12px;
  color: #17120c;
  font-size: 15px;
  font-weight: 800;
  line-height: 1.2;

  &::before {
    position: absolute;
    top: 1px;
    bottom: 1px;
    left: 0;
    width: 4px;
    content: '';
    background: #d46f14;
    border-radius: 2px;
  }
}

.section-action {
  padding: 0;
  color: #9a5a07;
  font-size: 12px;
  background: transparent;
  border: 0;
}

.record-list {
  display: grid;
  gap: 9px;
}

.record-list.compact {
  gap: 0;
}

.record-item,
.feedback-panel {
  width: 100%;
  min-height: 56px;
  padding: 11px 12px;
  text-align: left;
  background: #f7f3ea;
  border: 0;
  border-radius: 13px;
}

.record-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;

  &:active {
    background: #f1eadf;
  }
}

.record-main {
  display: grid;
  min-width: 0;
  gap: 4px;
}

.record-title {
  overflow: hidden;
  color: #18120b;
  font-size: 13px;
  font-weight: 800;
  line-height: 1.25;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.record-desc {
  overflow: hidden;
  color: #6f5f50;
  font-size: 12px;
  line-height: 1.4;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.inline-gap {
  margin-left: 4px;
}

.status-pill {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  min-width: 48px;
  height: 24px;
  padding: 0 9px;
  font-size: 12px;
  line-height: 1;
  border-radius: 999px;
}

.confirmed,
.excellent {
  color: #009b45;
  background: #d9ffeb;
}

.learning {
  color: #2678e5;
  background: #ddecff;
}

.pending {
  color: #c77400;
  background: #fff0cc;
}

.rejected {
  color: #be3131;
  background: #ffe0de;
}

.finished {
  color: #a65c2a;
  background: #eee1d0;
}

.feedback-card {
  padding-bottom: 14px;
}

.feedback-panel {
  padding: 16px 14px 17px;
}

.feedback-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 8px;
}

.status-group {
  display: inline-flex;
  flex: 0 0 auto;
  gap: 7px;
}

.feedback-text {
  margin: 16px 6px 0 8px;
  color: #765d49;
  font-size: 13px;
  line-height: 1.65;
}

.logout-section {
  margin-top: 14px;
}

.logout-btn {
  width: 100%;
  height: 33px;
  color: #8a520f;
  font-size: 13px;
  background: #fffdf9;
  border-radius: 9px;
}

.logout-mask {
  position: fixed;
  inset: 0;
  z-index: 300;
  display: flex;
  padding: 22px;
  background: rgb(20 16 12 / 46%);
  backdrop-filter: blur(2px);
  align-items: center;
  justify-content: center;
}

.logout-dialog {
  width: min(310px, 100%);
  padding: 24px 18px 18px;
  overflow: hidden;
  text-align: center;
  background:
    radial-gradient(circle at 18% 8%, rgb(255 255 255 / 72%), transparent 38%),
    linear-gradient(135deg, #fffefb 0%, #f6ecdd 100%);
  border: 1px solid #eadcca;
  border-radius: 16px;
  box-shadow: 0 18px 42px rgb(70 49 24 / 24%);
}

.logout-dialog-icon {
  display: inline-flex;
  width: 50px;
  height: 50px;
  margin-bottom: 14px;
  font-size: 28px;
  color: #c96510;
  background: #fff3df;
  border-radius: 50%;
  align-items: center;
  justify-content: center;
}

.logout-dialog-title {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.25;
  color: #17120c;
}

.logout-dialog-text {
  margin: 9px 8px 0;
  font-size: 13px;
  line-height: 1.55;
  color: #6f5f50;
}

.logout-dialog-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-top: 22px;
}

.logout-dialog-btn {
  height: 42px;
  padding: 0 12px;
  font-size: 15px;
  font-weight: 700;
  border: 0;
  border-radius: 999px;

  &:disabled {
    opacity: 0.72;
  }
}

.logout-dialog-btn.cancel {
  color: #6f5f52;
  background: #f7f3ea;
  border: 1px solid #eadcca;
}

.logout-dialog-btn.confirm {
  color: #fffdf9;
  background: linear-gradient(135deg, #f2992d 0%, #c96510 100%);
  box-shadow: 0 8px 18px rgb(201 101 16 / 22%);
}

.logout-fade-enter-active,
.logout-fade-leave-active {
  transition: opacity 0.18s ease;

  .logout-dialog {
    transition:
      transform 0.18s ease,
      opacity 0.18s ease;
  }
}

.logout-fade-enter-from,
.logout-fade-leave-to {
  opacity: 0;

  .logout-dialog {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
}

// 报名详情弹层样式
.detail-dialog {
  width: min(360px, 90%);
  max-height: 75vh;
  padding: 0;
  overflow: hidden;
  text-align: left;
  display: flex;
  flex-direction: column;
}

.detail-dialog-header {
  padding: 20px 18px 14px;
  border-bottom: 1px solid #e8dcc8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.detail-dialog-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.3;
  color: #17120c;
  flex: 1;
}

.detail-dialog-content {
  padding: 16px 18px;
  overflow-y: auto;
  flex: 1;
  max-height: 50vh;
}

.detail-fields {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-field-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-field-label {
  font-size: 12px;
  color: #8a7a6a;
  font-weight: 600;
}

.detail-field-value {
  font-size: 14px;
  color: #17120c;
  line-height: 1.5;
  word-break: break-word;

  &.reject {
    color: #c96510;
    font-weight: 600;
  }
}

.detail-empty {
  text-align: center;
  padding: 24px 0;
  font-size: 14px;
  color: #8a7a6a;
}

.detail-reject-reason {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #e8dcc8;
}

.detail-dialog-actions {
  padding: 14px 18px 18px;
  border-top: 1px solid #e8dcc8;
}

.detail-dialog-actions .logout-dialog-btn {
  width: 100%;
}

.accommodation-popup-shell {
  overflow: hidden;
  background: #fffdf9;
  border-radius: 20px 20px 0 0;
}

.feature-card-row3 {
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px 8px;
  padding: 18px 16px;
}

.accommodation-list-popup {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 24px 22px 0;
  color: #17130f;
  background: #fffdf9;
}

.accommodation-list-body {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
}

.accommodation-list-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #8a7a6a;
  font-size: 14px;
  gap: 16px;

  p {
    margin: 0;
  }
}

.accommodation-list-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-bottom: 24px;
}

.accommodation-list-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #fffefb;
  border: 1px solid #eee4d5;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgb(70 49 24 / 8%);
  text-align: left;
  color: inherit;
  cursor: pointer;
  transition: all 0.15s ease;

  &:active {
    transform: scale(0.98);
    opacity: 0.85;
  }
}

.accommodation-item-main {
  flex: 1;
  min-width: 0;
}

.accommodation-item-name {
  font-size: 14px;
  font-weight: 700;
  color: #17120c;
  line-height: 1.3;
  margin-bottom: 6px;
}

.accommodation-item-info {
  font-size: 12px;
  color: #8a7a6a;
  line-height: 1.5;
}

.accommodation-list-item .status-pill {
  flex-shrink: 0;
}

.accommodation-popup {
  display: flex;
  flex-direction: column;
  max-height: min(78vh, 620px);
  padding: 24px 22px 0;
  color: #17120c;
  background: #fffdf9;
}

.popup-header {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-bottom: 22px;
}

.popup-title {
  margin: 0;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.25;
  color: #17120c;
}

.popup-close {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  color: #4f463e;
  background: #f4eee5;
  border: 0;
  border-radius: 50%;

  &:disabled {
    opacity: 0.56;
  }
}

.popup-body {
  flex: 1 1 auto;
  min-height: 0;
  padding-right: 1px;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }
}

// 错误提示信息
.form-error-message {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 14px;
  margin-bottom: 14px;
  color: #ee0a24;
  font-size: 14px;
  line-height: 1.5;
  background: #fff2f3;
  border: 1px solid #ffcccc;
  border-radius: 8px;
  
  .van-icon {
    flex-shrink: 0;
  }
}

.form-body {
  display: grid;
  gap: 15px;
}

.form-field {
  min-width: 0;
}

.form-field-header {
  margin-bottom: 7px;
}

.form-field-label {
  display: inline-flex;
  align-items: center;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.2;
  color: #17120c;
}

.form-field-required {
  margin-left: 4px;
}

.radio-group,
.checkbox-group {
  min-height: 24px;
  padding: 1px 0 0;
}

.popup-footer {
  flex: 0 0 auto;
  padding: 20px 0 calc(18px + env(safe-area-inset-bottom));
  background: #fffdf9;
}

.submit-btn {
  width: 100%;
  height: 42px;
  padding: 0 12px;
  font-size: 15px;
  font-weight: 700;
  line-height: 1;
  color: #fffdf9;
  background: linear-gradient(135deg, #f2992d 0%, #c96510 100%);
  border: 0;
  border-radius: 999px;
  box-shadow: 0 8px 18px rgb(201 101 16 / 22%);

  &:disabled {
    opacity: 0.72;
  }
}

.form-loading,
.form-success {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  font-size: 14px;
  color: #806c5b;
  text-align: center;
}

.form-loading {
  gap: 10px;
}

.form-success {
  flex-direction: column;
  gap: 12px;
  padding: 24px 0;

  p {
    margin: 0;
    font-size: 15px;
    font-weight: 700;
    color: #17120c;
  }
}

:deep(.accommodation-popup-shell.van-popup--bottom) {
  left: 50%;
  width: min(420px, 100vw);
  transform: translateX(-50%);
}

:deep(.accommodation-popup .van-cell) {
  align-items: center;
  min-height: 34px;
  padding: 0 12px;
  overflow: hidden;
  background: #fffdf9;
  border: 1px solid #eee4d7;
  border-radius: 8px;
  box-shadow: 0 2px 7px rgb(73 50 22 / 5%);
}

:deep(.accommodation-popup .van-cell::after) {
  display: none;
}

:deep(.accommodation-popup .van-field__control) {
  min-height: 32px;
  font-size: 14px;
  line-height: 1.45;
  color: #17120c;
}

:deep(.accommodation-popup .van-field__control::placeholder) {
  color: #9d9389;
}

:deep(.accommodation-popup textarea.van-field__control) {
  min-height: 58px;
  padding: 9px 0;
  resize: none;
}

:deep(.accommodation-popup .van-field__right-icon) {
  color: #a9a19a;
}

:deep(.accommodation-popup .van-radio-group--horizontal),
:deep(.accommodation-popup .van-checkbox-group--horizontal) {
  flex-wrap: wrap;
  gap: 12px 18px;
}

:deep(.accommodation-popup .van-radio),
:deep(.accommodation-popup .van-checkbox) {
  margin: 0;
  overflow: visible;
}

:deep(.accommodation-popup .van-radio__label),
:deep(.accommodation-popup .van-checkbox__label) {
  margin-left: 7px;
  font-size: 14px;
  line-height: 1.3;
  color: #2a231d;
}

:deep(.accommodation-popup .van-radio__icon),
:deep(.accommodation-popup .van-checkbox__icon) {
  font-size: 16px;
}

:deep(.accommodation-popup .van-radio__icon--checked .van-icon),
:deep(.accommodation-popup .van-checkbox__icon--checked .van-icon) {
  color: #fff;
  background-color: #a64d08;
  border-color: #a64d08;
}

// ========== 消息相关样式 ==========
.msg-badge {
  position: absolute;
  top: 1px;
  right: 0;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  font-size: 11px;
  font-weight: 700;
  line-height: 18px;
  color: #fff;
  text-align: center;
  background: #e74c3c;
  border-radius: 999px;
  box-shadow: 0 0 0 2px #fffefb;
  pointer-events: none;
}

.message-list-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-bottom: 24px;
}

.message-list-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: #fffefb;
  border: 1px solid #eee4d5;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgb(70 49 24 / 8%);
  text-align: left;
  color: inherit;
  cursor: pointer;
  transition: all 0.15s ease;

  &:active {
    transform: scale(0.98);
    opacity: 0.85;
  }

  &.unread {
    border-left: 3px solid #a64d08;
    background: #fefaf5;
  }
}

.message-item-main {
  flex: 1;
  min-width: 0;
}

.message-item-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.message-item-title {
  font-size: 14px;
  font-weight: 700;
  color: #17120c;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.message-unread-dot {
  flex-shrink: 0;
  width: 8px;
  height: 8px;
  background: #e74c3c;
  border-radius: 50%;
}

.message-item-time {
  font-size: 12px;
  color: #8a7a6a;
  line-height: 1.5;
}

.message-item-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  line-height: 1.5;
}

.message-item-sender {
  color: #a64d08;
  font-weight: 500;
}

.message-detail-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee4d5;
}

.message-detail-sender {
  font-size: 13px;
  color: #a64d08;
  font-weight: 600;
}

.message-detail-time {
  font-size: 12px;
  color: #8a7a6a;
}

.message-detail-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.message-back-btn {
  display: inline-flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  color: #4f463e;
  background: #f4eee5;
  border: 0;
  border-radius: 50%;
  cursor: pointer;

  &:active {
    opacity: 0.75;
  }
}

.message-detail-body {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 24px;
}

.message-detail-title {
  margin: 0 0 10px;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.3;
  color: #17120c;
}

.message-detail-content {
  font-size: 14px;
  line-height: 1.8;
  color: #2a231d;
  word-break: break-word;

  :deep(img) {
    max-width: 100%;
    height: auto;
    border-radius: 8px;
  }
}

.bottom-spacer {
  height: 70px;
}

:deep(.van-tabbar) {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 100;
  height: 56px;
  background: #fffdfa;
  border-top: 1px solid #eee5d8;
  box-shadow: none;
}

:deep(.van-tabbar-item) {
  color: #6f5f52;
  font-size: 11px;
}

:deep(.van-tabbar-item__icon) {
  margin-bottom: 3px;
  font-size: 20px;
}

:deep(.van-tabbar-item--active) {
  color: #a64d08;
  background: transparent;

  .van-tabbar-item__text {
    font-weight: 700;
  }
}

@media (min-width: 480px) {
  .mobile-profile {
    max-width: 420px;
    margin: 0 auto;
    border-right: 1px solid #eee5d8;
    border-left: 1px solid #eee5d8;
  }

  :deep(.van-tabbar) {
    right: 50%;
    left: 50%;
    width: min(420px, 100vw);
    transform: translateX(-50%);
  }
}
</style>
