<template>
  <div class="admin-panel">
    <div class="toolbar">
      <el-button type="primary" @click="openStaffDialog">
        <el-icon><Plus /></el-icon> 新增员工
      </el-button>
      <el-button type="success" icon="Refresh" @click="loadStaff">刷新数据</el-button>
    </div>
    <el-table :data="staffList" border stripe class="admin-table">
      <el-table-column prop="sourceId" label="员工ID" width="100" />
      <el-table-column prop="account" label="账号" min-width="120" />
      <el-table-column label="姓名" width="100">
        <template #default="scope">
          {{ scope.row.staffName || scope.row.staff_name || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="手机号" width="130">
        <template #default="scope">
          {{ scope.row.staffPhone || scope.row.staff_phone || scope.row.phone || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="role" label="职位" width="100">
        <template #default="scope">
          <el-tag size="small" :type="getRoleTagType(scope.row.role)">
            {{ getRoleText(scope.row.role) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="levelId" label="等级" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
            {{ scope.row.status === 1 ? '在职' : '离职' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="入职时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button
              type="danger"
              size="small"
              @click="handleDeleteStaff(scope.row)"
              :disabled="scope.row.status === 0"
          >
            注销
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="staffDialogVisible" title="新增员工" width="400px">
      <el-form :model="staffForm" label-width="80px">
        <el-form-item label="账号">
          <el-input v-model="staffForm.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="staffForm.staffName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="staffForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="staffForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="staffForm.role" style="width: 100%;" placeholder="请选择角色">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="厨师" value="KITCHEN" />
            <el-option label="收银员" value="CASHIER" />
            <el-option label="服务员" value="WAITER" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="staffDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddStaff">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStaffList, addStaff, deleteStaff } from '@/api/staff'
import { formatChinaDateTime } from '@/utils/datetime'

const staffList = ref([])
const staffDialogVisible = ref(false)
const formatDateTime = (value) => formatChinaDateTime(value)

const staffForm = reactive({ username: '', staffName: '', phone: '', password: '', role: 'WAITER' })

const getRoleText = (role) => {
  const roleMap = {
    'ADMIN': '管理员',
    'CASHIER': '收银员',
    'WAITER': '服务员',
    'KITCHEN': '厨师'
  }
  return roleMap[role] || role || '-'
}

const getRoleTagType = (role) => {
  const typeMap = {
    'ADMIN': 'danger',
    'CASHIER': 'warning',
    'WAITER': 'success',
    'KITCHEN': 'info'
  }
  return typeMap[role] || undefined
}

const loadStaff = async () => {
  try {
    const res = await getStaffList()
    staffList.value = (res || []).filter(item => item.userType === 'STAFF')
  } catch (e) {
    console.error('加载员工失败:', e.message)
    staffList.value = []
  }
}

const openStaffDialog = () => {
  staffForm.username = ''
  staffForm.staffName = ''
  staffForm.phone = ''
  staffForm.password = ''
  staffForm.role = 'WAITER'
  staffDialogVisible.value = true
}

const handleAddStaff = async () => {
  if (!staffForm.username || !staffForm.staffName || !staffForm.phone || !staffForm.password) {
    return ElMessage.warning('请填写完整信息')
  }
  try {
    await addStaff(staffForm)
    ElMessage.success('员工添加成功')
    staffDialogVisible.value = false
    loadStaff()
  } catch (e) {
    console.error(e)
    const errorMsg = e.response?.data?.message || e.message
    if (errorMsg.includes('Duplicate entry')) {
      ElMessage.error('账号已存在,请使用其他账号')
    } else {
      ElMessage.error('添加员工失败: ' + errorMsg)
    }
  }
}

const handleDeleteStaff = (row) => {
  const displayName = row.staffName || row.staff_name || row.account || '该员工'
  ElMessageBox.confirm(`确定要注销员工 ${displayName} 吗？`, '提示', { type: 'warning' })
      .then(async () => {
        try {
          await deleteStaff(row.account)
          ElMessage.success('注销成功')
          loadStaff()
        } catch (e) {
          console.error(e)
          ElMessage.error('注销失败')
        }
      })
      .catch(() => {})
}

onMounted(() => {
  loadStaff()
})

defineExpose({ loadStaff })
</script>

<style scoped>
.admin-panel {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.toolbar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 18px;
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(79, 124, 255, 0.05);
}

.toolbar .el-button {
  border-radius: 12px;
  font-weight: 700;
}

.admin-table {
  width: 100%;
}
</style>
