<template>
  <div class="rooms">
    <h2 class="page-title">客房管理</h2>

    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增客房
        </el-button>
        <div class="filter-group">
          <el-select v-model="statusFilter" placeholder="房间状态" clearable @change="handleFilterChange">
            <el-option label="全部" value="" />
            <el-option label="空闲" value="AVAILABLE" />
            <el-option label="已预订" value="RESERVED" />
            <el-option label="已入住" value="OCCUPIED" />
            <el-option label="打扫中" value="CLEANING" />
            <el-option label="维修中" value="MAINTENANCE" />
          </el-select>
        </div>
      </div>

      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roomNumber" label="房间号" width="120" />
        <el-table-column prop="roomType.typeName" label="房型" width="150" />
        <el-table-column prop="floor" label="楼层" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="roomType.basePrice" label="基础价格" width="120">
          <template #default="{ row }">
            ¥{{ row.roomType?.basePrice }}
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" show-overflow-tooltip />
        <el-table-column prop="active" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.active ? 'success' : 'danger'">
              {{ row.active ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="form.roomNumber" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="房型" prop="roomTypeId">
          <el-select v-model="form.roomTypeId" placeholder="请选择房型" style="width: 100%">
            <el-option 
              v-for="type in roomTypes" 
              :key="type.id" 
              :label="type.typeName" 
              :value="type.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="form.floor" :min="1" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="空闲" value="AVAILABLE" />
            <el-option label="打扫中" value="CLEANING" />
            <el-option label="维修中" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input 
            v-model="form.remarks" 
            type="textarea" 
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
        <el-form-item label="启用" prop="active">
          <el-switch v-model="form.active" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { roomApi, roomTypeApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const roomTypes = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const isEdit = ref(false)
const statusFilter = ref('')

const form = ref({
  roomNumber: '',
  roomTypeId: null,
  floor: 1,
  status: 'AVAILABLE',
  remarks: '',
  active: true
})

const rules = {
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  roomTypeId: [{ required: true, message: '请选择房型', trigger: 'change' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }]
}

const statusMap = {
  AVAILABLE: { text: '空闲', type: 'success' },
  RESERVED: { text: '已预订', type: 'warning' },
  OCCUPIED: { text: '已入住', type: 'danger' },
  CLEANING: { text: '打扫中', type: 'info' },
  MAINTENANCE: { text: '维修中', type: '' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || ''

const loadData = async () => {
  try {
    const data = statusFilter.value 
      ? await roomApi.getByStatus(statusFilter.value)
      : await roomApi.getList()
    tableData.value = data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadRoomTypes = async () => {
  try {
    const data = await roomTypeApi.getActive()
    roomTypes.value = data
  } catch (error) {
    ElMessage.error('加载房型失败')
  }
}

const handleFilterChange = () => {
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增客房'
  form.value = {
    roomNumber: '',
    roomTypeId: null,
    floor: 1,
    status: 'AVAILABLE',
    remarks: '',
    active: true
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑客房'
  form.value = {
    id: row.id,
    roomNumber: row.roomNumber,
    roomTypeId: row.roomType.id,
    floor: row.floor,
    status: row.status,
    remarks: row.remarks,
    active: row.active
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const submitData = {
          ...form.value,
          roomType: { id: form.value.roomTypeId }
        }
        
        if (isEdit.value) {
          await roomApi.update(form.value.id, submitData)
          ElMessage.success('更新成功')
        } else {
          await roomApi.create(submitData)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '添加失败')
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该客房吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await roomApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadData()
  loadRoomTypes()
})
</script>

<style scoped>
.rooms {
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

