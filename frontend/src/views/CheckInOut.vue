<template>
  <div class="check-in-out">
    <h2 class="page-title">入住退房</h2>

    <el-row :gutter="20">
      <!-- 待入住列表 -->
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>待入住 ({{ checkInList.length }})</span>
              <el-button size="small" @click="loadCheckInList">
                <el-icon><Refresh /></el-icon>
              </el-button>
            </div>
          </template>
          
          <el-table :data="checkInList" stripe style="width: 100%" max-height="600">
            <el-table-column prop="orderNumber" label="订单号" width="150" show-overflow-tooltip />
            <el-table-column prop="customer.name" label="客户" width="100" />
            <el-table-column prop="room.roomNumber" label="房间号" width="90" />
            <el-table-column prop="checkInDate" label="入住日期" width="110" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="handleCheckIn(row)">
                  入住
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 已入住列表 -->
      <el-col :xs="24" :md="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>已入住 ({{ checkOutList.length }})</span>
              <el-button size="small" @click="loadCheckOutList">
                <el-icon><Refresh /></el-icon>
              </el-button>
            </div>
          </template>
          
          <el-table :data="checkOutList" stripe style="width: 100%" max-height="600">
            <el-table-column prop="orderNumber" label="订单号" width="150" show-overflow-tooltip />
            <el-table-column prop="customer.name" label="客户" width="100" />
            <el-table-column prop="room.roomNumber" label="房间号" width="90" />
            <el-table-column prop="checkOutDate" label="退房日期" width="110" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="success" size="small" @click="handleCheckOut(row)">
                  退房
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 入住对话框 -->
    <el-dialog v-model="checkInDialogVisible" title="办理入住" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ currentBooking.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="客户姓名">{{ currentBooking.customer?.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentBooking.customer?.phone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ currentBooking.customer?.idCard }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentBooking.room?.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="房型">{{ currentBooking.room?.roomType?.typeName }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ currentBooking.checkInDate }}</el-descriptions-item>
        <el-descriptions-item label="退房日期">{{ currentBooking.checkOutDate }}</el-descriptions-item>
        <el-descriptions-item label="入住天数">{{ currentBooking.nights }}天</el-descriptions-item>
        <el-descriptions-item label="入住人数">{{ currentBooking.guests }}人</el-descriptions-item>
        <el-descriptions-item label="总价">¥{{ currentBooking.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="押金">¥{{ currentBooking.deposit }}</el-descriptions-item>
        <el-descriptions-item label="已付金额">¥{{ currentBooking.paidAmount }}</el-descriptions-item>
      </el-descriptions>
      
      <el-alert 
        title="请确认客户信息无误，并收取押金后办理入住" 
        type="info" 
        :closable="false"
        style="margin-top: 20px;"
      />
      
      <template #footer>
        <el-button @click="checkInDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckIn">确认入住</el-button>
      </template>
    </el-dialog>

    <!-- 退房对话框 -->
    <el-dialog v-model="checkOutDialogVisible" title="办理退房" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ currentBooking.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="客户姓名">{{ currentBooking.customer?.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentBooking.customer?.phone }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentBooking.room?.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="房型">{{ currentBooking.room?.roomType?.typeName }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ currentBooking.checkInDate }}</el-descriptions-item>
        <el-descriptions-item label="退房日期">{{ currentBooking.checkOutDate }}</el-descriptions-item>
        <el-descriptions-item label="实际入住时间">{{ currentBooking.checkInTime }}</el-descriptions-item>
        <el-descriptions-item label="入住天数">{{ currentBooking.nights }}天</el-descriptions-item>
        <el-descriptions-item label="总价">¥{{ currentBooking.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="押金">¥{{ currentBooking.deposit }}</el-descriptions-item>
        <el-descriptions-item label="已付金额">¥{{ currentBooking.paidAmount }}</el-descriptions-item>
        <el-descriptions-item label="应退押金">
          <span style="color: #67c23a; font-weight: bold;">¥{{ currentBooking.deposit }}</span>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-form :model="checkOutForm" style="margin-top: 20px;">
        <el-form-item label="其他费用">
          <el-input-number v-model="checkOutForm.extraCharge" :min="0" :precision="2" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">
            如有额外消费请填写
          </span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input 
            v-model="checkOutForm.remarks" 
            type="textarea" 
            :rows="2"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      
      <el-alert 
        :title="`应退金额: ¥${(currentBooking.deposit || 0) - checkOutForm.extraCharge}`" 
        type="success" 
        :closable="false"
      />
      
      <template #footer>
        <el-button @click="checkOutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckOut">确认退房</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { bookingApi } from '@/api'
import { ElMessage } from 'element-plus'

const checkInList = ref([])
const checkOutList = ref([])
const checkInDialogVisible = ref(false)
const checkOutDialogVisible = ref(false)
const currentBooking = ref({})
const checkOutForm = ref({
  extraCharge: 0,
  remarks: ''
})

const loadCheckInList = async () => {
  try {
    const data = await bookingApi.getByStatus('CONFIRMED')
    checkInList.value = data
  } catch (error) {
    ElMessage.error('加载待入住列表失败')
  }
}

const loadCheckOutList = async () => {
  try {
    const data = await bookingApi.getByStatus('CHECKED_IN')
    checkOutList.value = data
  } catch (error) {
    ElMessage.error('加载已入住列表失败')
  }
}

const handleCheckIn = (row) => {
  currentBooking.value = row
  checkInDialogVisible.value = true
}

const confirmCheckIn = async () => {
  try {
    await bookingApi.checkIn(currentBooking.value.id)
    ElMessage.success('入住办理成功')
    checkInDialogVisible.value = false
    loadCheckInList()
    loadCheckOutList()
  } catch (error) {
    ElMessage.error('入住办理失败')
  }
}

const handleCheckOut = (row) => {
  currentBooking.value = row
  checkOutForm.value = {
    extraCharge: 0,
    remarks: ''
  }
  checkOutDialogVisible.value = true
}

const confirmCheckOut = async () => {
  try {
    // 可以在这里更新订单的备注信息
    if (checkOutForm.value.remarks) {
      currentBooking.value.remarks = checkOutForm.value.remarks
    }
    
    await bookingApi.checkOut(currentBooking.value.id)
    ElMessage.success('退房办理成功')
    checkOutDialogVisible.value = false
    loadCheckInList()
    loadCheckOutList()
  } catch (error) {
    ElMessage.error('退房办理失败')
  }
}

onMounted(() => {
  loadCheckInList()
  loadCheckOutList()
})
</script>

<style scoped>
.check-in-out {
  padding: 0;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

