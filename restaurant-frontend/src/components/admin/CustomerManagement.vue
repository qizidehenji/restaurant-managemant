<template>
  <div class="admin-panel">
    <div class="toolbar">
      <el-button type="primary" @click="openCustomerDialog">
        <el-icon><Plus /></el-icon> 新增顾客
      </el-button>
      <el-button type="success" icon="Refresh" @click="loadCustomers">刷新数据</el-button>
    </div>
    <el-table :data="customerList" border stripe class="admin-table">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="account" label="会员账号" min-width="150" />
      <el-table-column label="顾客姓名" width="120">
        <template #default="scope">
          {{ scope.row.customerName || scope.row.customer_name || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="levelName" label="会员等级" width="120">
        <template #default="scope">
          <el-tag size="small" type="success">
            {{ scope.row.levelName || scope.row.level_name || '普通会员' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="discountRate" label="折扣率" width="100">
        <template #default="scope">
          {{ scope.row.discountRate || scope.row.discount_rate ? ((scope.row.discountRate || scope.row.discount_rate) * 10).toFixed(1) + '折' : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="balance" label="余额" width="120">
        <template #default="scope">
          <span class="money">¥{{ (scope.row.balance || 0).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
            {{ scope.row.status === 1 ? '正常' : '已注销' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button
              type="danger"
              size="small"
              @click="handleDeleteCustomer(scope.row)"
              :disabled="scope.row.status === 0"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        class="pagination"
    />

    <el-dialog v-model="customerDialogVisible" title="新增顾客" width="400px">
      <el-form :model="customerForm" label-width="80px">
        <el-form-item label="姓名">
          <el-input v-model="customerForm.customerName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="customerForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="customerForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-input-number v-model="customerForm.levelId" :min="1" :max="10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="customerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddCustomer">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getCustomerList, addCustomer, deleteCustomer } from '@/api/customer'
import { formatChinaDateTime } from '@/utils/datetime'

const customerList = ref([])
const customerDialogVisible = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const formatDateTime = (value) => formatChinaDateTime(value)

const customerForm = reactive({ customerName: '', phone: '', password: '', levelId: 1 })

const loadCustomers = async () => {
  try {
    const res = await getCustomerList({
      page: currentPage.value,
      size: pageSize.value
    })

    if (res && res.records) {
      customerList.value = res.records
      total.value = res.total || 0
    } else {
      customerList.value = res || []
      total.value = customerList.value.length
    }

    console.log('顾客列表数据:', customerList.value)
    console.log('总数:', total.value)
  } catch (e) {
    console.error('加载顾客失败:', e.message)
    customerList.value = []
    total.value = 0
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  loadCustomers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadCustomers()
}

const openCustomerDialog = () => {
  customerForm.customerName = ''
  customerForm.phone = ''
  customerForm.password = ''
  customerForm.levelId = 1
  customerDialogVisible.value = true
}

const handleAddCustomer = async () => {
  if (!customerForm.customerName || !customerForm.phone || !customerForm.password) {
    return ElMessage.warning('请填写完整信息')
  }
  try {
    await addCustomer(customerForm)
    ElMessage.success('顾客添加成功')
    customerDialogVisible.value = false
    loadCustomers()
  } catch (e) {
    console.error(e)
    ElMessage.error('添加顾客失败: ' + (e.response?.data?.message || e.message))
  }
}

const handleDeleteCustomer = (row) => {
  const displayName = row.customerName || row.customer_name || row.account || '该顾客'
  ElMessageBox.confirm(`确定要删除顾客 ${displayName} 吗？此操作将同步更新会员表和顾客表的状态。`, '提示', {
    type: 'warning',
    confirmButtonText: '确定删除',
    cancelButtonText: '取消'
  })
      .then(async () => {
        try {
          await deleteCustomer(row.account)
          ElMessage.success('删除成功，会员表和顾客表状态已同步更新')
          loadCustomers()
        } catch (e) {
          console.error(e)
          const errorMsg = e.response?.data?.message || e.message || '删除失败'
          ElMessage.error('删除失败: ' + errorMsg)
        }
      })
      .catch(() => {})
}

onMounted(() => {
  loadCustomers()
})

defineExpose({ loadCustomers })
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

.money {
  color: #f56c6c;
  font-weight: 800;
}

.admin-table {
  width: 100%;
}

.pagination {
  margin-top: 4px;
  justify-content: flex-end;
}
</style>
