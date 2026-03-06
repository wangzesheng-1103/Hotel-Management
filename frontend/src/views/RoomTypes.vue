<template>
  <div class="room-types">
    <h2 class="page-title">房型管理</h2>

    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增房型
        </el-button>
      </div>

      <el-table :data="tableData" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="typeName" label="房型名称" width="150" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="basePrice" label="基础价格" width="120">
          <template #default="{ row }">
            ¥{{ row.basePrice }}
          </template>
        </el-table-column>
        <el-table-column prop="weekendPrice" label="周末价格" width="120">
          <template #default="{ row }">
            ¥{{ row.weekendPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="holidayPrice" label="节假日价格" width="130">
          <template #default="{ row }">
            ¥{{ row.holidayPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="maxOccupancy" label="最大人数" width="100" />
        <el-table-column prop="area" label="面积(㎡)" width="100" />
        <el-table-column prop="bedType" label="床型" width="120" />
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
      width="600px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="房型名称" prop="typeName">
          <el-input v-model="form.typeName" placeholder="请输入房型名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="form.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入房型描述"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="基础价格" prop="basePrice">
              <el-input-number v-model="form.basePrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="周末价格" prop="weekendPrice">
              <el-input-number v-model="form.weekendPrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="节假日价格" prop="holidayPrice">
              <el-input-number v-model="form.holidayPrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最大人数" prop="maxOccupancy">
              <el-input-number v-model="form.maxOccupancy" :min="1" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面积(㎡)" prop="area">
              <el-input-number v-model="form.area" :min="0" :precision="1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="床型" prop="bedType">
              <el-input v-model="form.bedType" placeholder="如：大床、双床" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="设施" prop="facilities">
          <el-input 
            v-model="form.facilities" 
            type="textarea" 
            :rows="2"
            placeholder='如：["免费WiFi", "空调", "电视"]'
          />
        </el-form-item>
        <el-form-item label="图片URL" prop="imageUrl">
          <el-input v-model="form.imageUrl" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="状态" prop="active">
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
import { roomTypeApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const isEdit = ref(false)

const form = ref({
  typeName: '',
  description: '',
  basePrice: 0,
  weekendPrice: 0,
  holidayPrice: 0,
  maxOccupancy: 1,
  area: 0,
  bedType: '',
  facilities: '',
  imageUrl: '',
  active: true
})

const rules = {
  typeName: [{ required: true, message: '请输入房型名称', trigger: 'blur' }],
  basePrice: [{ required: true, message: '请输入基础价格', trigger: 'blur' }],
  maxOccupancy: [{ required: true, message: '请输入最大人数', trigger: 'blur' }],
  area: [{ required: true, message: '请输入面积', trigger: 'blur' }]
}

const loadData = async () => {
  try {
    const data = await roomTypeApi.getList()
    tableData.value = data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增房型'
  form.value = {
    typeName: '',
    description: '',
    basePrice: 0,
    weekendPrice: 0,
    holidayPrice: 0,
    maxOccupancy: 1,
    area: 0,
    bedType: '',
    facilities: '',
    imageUrl: '',
    active: true
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑房型'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await roomTypeApi.update(form.value.id, form.value)
          ElMessage.success('更新成功')
        } else {
          await roomTypeApi.create(form.value)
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
    await ElMessageBox.confirm('确定要删除该房型吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await roomTypeApi.delete(row.id)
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
})
</script>

<style scoped>
.room-types {
  padding: 0;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  color: #303133;
}

.toolbar {
  margin-bottom: 20px;
}
</style>

