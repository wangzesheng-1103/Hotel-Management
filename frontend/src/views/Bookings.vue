<template>
  <div class="bookings">
    <h2 class="page-title">预订管理</h2>

    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增预订
        </el-button>
        <div class="filter-group">
          <el-select v-model="statusFilter" placeholder="订单状态" clearable @change="handleFilterChange">
            <el-option label="全部" value="" />
            <el-option label="待确认" value="PENDING" />
            <el-option label="已确认" value="CONFIRMED" />
            <el-option label="已入住" value="CHECKED_IN" />
            <el-option label="已退房" value="CHECKED_OUT" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </div>
      </div>

      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="orderNumber" label="订单号" width="180" />
        <el-table-column prop="customer.name" label="客户姓名" width="120" />
        <el-table-column prop="customer.phone" label="联系电话" width="130" />
        <el-table-column prop="room.roomNumber" label="房间号" width="100" />
        <el-table-column prop="room.roomType.typeName" label="房型" width="130" />
        <el-table-column prop="checkInDate" label="入住日期" width="120" />
        <el-table-column prop="checkOutDate" label="退房日期" width="120" />
        <el-table-column prop="nights" label="天数" width="80" />
        <el-table-column prop="totalPrice" label="总价" width="100">
          <template #default="{ row }">
            ¥{{ row.totalPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'PENDING'" 
              type="success" 
              size="small" 
              @click="handleConfirm(row)"
            >
              确认
            </el-button>
            <el-button 
              v-if="row.status === 'CONFIRMED'" 
              type="primary" 
              size="small" 
              @click="handleCheckIn(row)"
            >
              入住
            </el-button>
            <el-button type="warning" size="small" @click="handleView(row)">详情</el-button>
            <el-button 
              v-if="['PENDING', 'CONFIRMED'].includes(row.status)" 
              type="danger" 
              size="small" 
              @click="handleCancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加预订对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="客户信息" prop="customerId">
          <el-select 
            v-model="form.customerId" 
            filterable 
            placeholder="请选择客户"
            style="width: 100%"
            @change="handleCustomerChange"
          >
            <el-option 
              v-for="customer in customers" 
              :key="customer.id" 
              :label="`${customer.name} - ${customer.phone}`" 
              :value="customer.id"
            />
          </el-select>
          <el-link type="primary" :underline="false" @click="handleAddCustomer" style="margin-left: 10px;">
            新增客户
          </el-link>
        </el-form-item>
        
        <el-form-item label="房间" prop="roomId">
          <el-select 
            v-model="form.roomId" 
            placeholder="请选择房间"
            style="width: 100%"
            @change="handleRoomChange"
          >
            <el-option 
              v-for="room in availableRooms" 
              :key="room.id" 
              :label="`${room.roomNumber} - ${room.roomType.typeName} (¥${room.roomType.basePrice})`" 
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入住日期" prop="checkInDate">
              <el-date-picker 
                v-model="form.checkInDate" 
                type="date" 
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
                @change="calculateNights"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="退房日期" prop="checkOutDate">
              <el-date-picker 
                v-model="form.checkOutDate" 
                type="date" 
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
                @change="calculateNights"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入住天数">
              <el-input v-model="form.nights" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入住人数" prop="guests">
              <el-input-number v-model="form.guests" :min="1" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总价" prop="totalPrice">
              <el-input-number v-model="form.totalPrice" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="押金" prop="deposit">
              <el-input-number v-model="form.deposit" :precision="2" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="已付金额" prop="paidAmount">
          <el-input-number v-model="form.paidAmount" :precision="2" />
        </el-form-item>
        
        <el-form-item label="备注" prop="remarks">
          <el-input 
            v-model="form.remarks" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ currentBooking.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentBooking.status)">
            {{ getStatusText(currentBooking.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="客户姓名">{{ currentBooking.customer?.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentBooking.customer?.phone }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentBooking.room?.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="房型">{{ currentBooking.room?.roomType?.typeName }}</el-descriptions-item>
        <el-descriptions-item label="入住日期">{{ currentBooking.checkInDate }}</el-descriptions-item>
        <el-descriptions-item label="退房日期">{{ currentBooking.checkOutDate }}</el-descriptions-item>
        <el-descriptions-item label="入住天数">{{ currentBooking.nights }}天</el-descriptions-item>
        <el-descriptions-item label="入住人数">{{ currentBooking.guests }}人</el-descriptions-item>
        <el-descriptions-item label="总价">¥{{ currentBooking.totalPrice }}</el-descriptions-item>
        <el-descriptions-item label="押金">¥{{ currentBooking.deposit }}</el-descriptions-item>
        <el-descriptions-item label="已付金额">¥{{ currentBooking.paidAmount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentBooking.createTime }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentBooking.remarks || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { bookingApi, customerApi, roomApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const customers = ref([])
const availableRooms = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const statusFilter = ref('')
const currentBooking = ref({})

const form = ref({
  customerId: null,
  roomId: null,
  checkInDate: '',
  checkOutDate: '',
  nights: 0,
  guests: 1,
  totalPrice: 0,
  deposit: 0,
  paidAmount: 0,
  remarks: ''
})

const rules = {
  customerId: [{ required: true, message: '请选择客户', trigger: 'change' }],
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
  checkInDate: [{ required: true, message: '请选择入住日期', trigger: 'change' }],
  checkOutDate: [{ required: true, message: '请选择退房日期', trigger: 'change' }]
}

const statusMap = {
  PENDING: { text: '待确认', type: 'info' },
  CONFIRMED: { text: '已确认', type: 'primary' },
  CHECKED_IN: { text: '已入住', type: 'success' },
  CHECKED_OUT: { text: '已退房', type: '' },
  CANCELLED: { text: '已取消', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || ''

const loadData = async () => {
  try {
    const data = statusFilter.value 
      ? await bookingApi.getByStatus(statusFilter.value)
      : await bookingApi.getList()
    tableData.value = data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadCustomers = async () => {
  try {
    const data = await customerApi.getList()
    customers.value = data
  } catch (error) {
    ElMessage.error('加载客户失败')
  }
}

const loadAvailableRooms = async () => {
  try {
    const data = await roomApi.getByStatus('AVAILABLE')
    availableRooms.value = data
  } catch (error) {
    ElMessage.error('加载可用房间失败')
  }
}

const handleFilterChange = () => {
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增预订'
  form.value = {
    customerId: null,
    roomId: null,
    checkInDate: '',
    checkOutDate: '',
    nights: 0,
    guests: 1,
    totalPrice: 0,
    deposit: 0,
    paidAmount: 0,
    remarks: ''
  }
  dialogVisible.value = true
}

const handleCustomerChange = (customerId) => {
  const customer = customers.value.find(c => c.id === customerId)
  if (customer) {
    // 可以在这里设置一些默认值
  }
}

const handleRoomChange = (roomId) => {
  const room = availableRooms.value.find(r => r.id === roomId)
  if (room && form.value.nights > 0) {
    form.value.totalPrice = room.roomType.basePrice * form.value.nights
    form.value.deposit = room.roomType.basePrice
  }
}

const calculateNights = () => {
  if (form.value.checkInDate && form.value.checkOutDate) {
    const checkIn = new Date(form.value.checkInDate)
    const checkOut = new Date(form.value.checkOutDate)
    const nights = Math.ceil((checkOut - checkIn) / (1000 * 60 * 60 * 24))
    form.value.nights = nights > 0 ? nights : 0
    
    // 重新计算总价
    if (form.value.roomId) {
      const room = availableRooms.value.find(r => r.id === form.value.roomId)
      if (room) {
        form.value.totalPrice = room.roomType.basePrice * form.value.nights
      }
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const submitData = {
          customer: { id: form.value.customerId },
          room: { id: form.value.roomId },
          checkInDate: form.value.checkInDate,
          checkOutDate: form.value.checkOutDate,
          nights: form.value.nights,
          guests: form.value.guests,
          totalPrice: form.value.totalPrice,
          deposit: form.value.deposit,
          paidAmount: form.value.paidAmount,
          remarks: form.value.remarks
        }
        
        await bookingApi.create(submitData)
        ElMessage.success('预订成功')
        dialogVisible.value = false
        loadData()
        loadAvailableRooms()
      } catch (error) {
        ElMessage.error('预订失败')
      }
    }
  })
}

const handleConfirm = async (row) => {
  try {
    await bookingApi.confirm(row.id)
    ElMessage.success('确认成功')
    loadData()
  } catch (error) {
    ElMessage.error('确认失败')
  }
}

const handleCheckIn = async (row) => {
  try {
    await bookingApi.checkIn(row.id)
    ElMessage.success('入住成功')
    loadData()
  } catch (error) {
    ElMessage.error('入住失败')
  }
}

const handleView = (row) => {
  currentBooking.value = row
  detailVisible.value = true
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await bookingApi.cancel(row.id)
    ElMessage.success('取消成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const handleAddCustomer = () => {
  // 这里可以打开客户管理页面或弹出新增客户对话框
  ElMessage.info('请到客户管理页面添加新客户')
}

onMounted(() => {
  loadData()
  loadCustomers()
  loadAvailableRooms()
})
</script>

<style scoped>
.bookings {
  padding: 0;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  color: #303133;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.filter-group {
  display: flex;
  gap: 10px;
}
</style>

