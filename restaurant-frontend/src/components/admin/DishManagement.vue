<template>
  <div class="admin-panel">
    <div class="toolbar">
      <el-button type="primary" @click="openDishDialog">
        <el-icon><Plus /></el-icon> 新增菜品
      </el-button>
      <el-button type="success" icon="Refresh" @click="loadDishes">刷新数据</el-button>
    </div>
    <el-table :data="dishList" border stripe class="admin-table">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="菜品图片" width="120">
        <template #default="scope">
          <el-image
              style="width: 80px; height: 80px; border-radius: 4px;"
              :src="scope.row.imageUrl || scope.row.image"
              fit="cover"
              :preview-src-list="[scope.row.imageUrl || scope.row.image]"
          />
        </template>
      </el-table-column>
      <el-table-column prop="dishName" label="菜品名称" />
      <el-table-column prop="price" label="价格" width="120">
        <template #default="scope">
          <span class="money">¥{{ scope.row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="categoryId" label="分类" width="100">
        <template #default="scope">
          {{ getCategoryName(scope.row.categoryId) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" size="small" @click="openEditDishDialog(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteDish(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dishDialogVisible" title="新增菜品" width="400px">
      <el-form :model="dishForm" label-width="80px">
        <el-form-item label="菜品名称">
          <el-input v-model="dishForm.dishName" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="dishForm.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="dishForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
                v-for="category in categoryList"
                :key="category.id"
                :label="category.name"
                :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="图片">
          <input type="file" @change="handleFileChange" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddDish">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDishDialogVisible" title="编辑菜品" width="400px">
      <el-form :model="editDishForm" label-width="80px">
        <el-form-item label="菜品名称">
          <el-input v-model="editDishForm.dishName" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="editDishForm.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="editDishForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
                v-for="category in categoryList"
                :key="category.id"
                :label="category.name"
                :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="图片">
          <input type="file" @change="handleEditFileChange" style="width: 100%;" />
          <div v-if="editDishForm.imageUrl" style="margin-top: 10px;">
            <el-image :src="editDishForm.imageUrl" style="width: 100px; height: 100px;" fit="cover" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateDish">更新</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDishList, addDish, deleteDish, updateDish, getCategoryList } from '@/api/dish'

const dishList = ref([])
const categoryList = ref([])
const dishDialogVisible = ref(false)
const editDishDialogVisible = ref(false)
const selectedFile = ref(null)
const editSelectedFile = ref(null)

const dishForm = reactive({ dishName: '', price: 0, categoryId: 1, status: 1 })
const editDishForm = reactive({ id: null, dishName: '', price: 0, categoryId: 1, imageUrl: '', managerId: 1 })

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = categoryList.value.find(cat => cat.id === categoryId)
  return category ? category.name : `分类${categoryId}`
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categoryList.value = res || []
    console.log('菜品分类列表:', categoryList.value)
  } catch (e) {
    console.error('加载分类失败:', e.message)
    // 如果API不存在，使用默认分类数据
    categoryList.value = [
      { id: 1, name: '热菜' },
      { id: 2, name: '凉菜' },
      { id: 3, name: '汤类' },
      { id: 4, name: '饮品' },
      { id: 5, name: '主食' }
    ]
  }
}

const loadDishes = async () => {
  try {
    const res = await getDishList()
    dishList.value = res || []
  } catch (e) {
    console.error('加载菜品失败:', e.message)
    dishList.value = []
  }
}

const openDishDialog = () => {
  dishForm.dishName = ''
  dishForm.price = 0
  dishForm.categoryId = 1
  dishForm.status = 1
  selectedFile.value = null
  dishDialogVisible.value = true
}

const handleFileChange = (e) => {
  selectedFile.value = e.target.files[0]
  console.log('选择的文件:', selectedFile.value)
}

const handleAddDish = async () => {
  if (!dishForm.dishName || !selectedFile.value) {
    return ElMessage.warning('请填写完整并上传图片')
  }

  console.log('=== 准备新增菜品 ===')
  console.log('表单数据:', {
    dishName: dishForm.dishName,
    price: dishForm.price,
    categoryId: dishForm.categoryId,
    status: dishForm.status
  })
  console.log('文件:', selectedFile.value)

  try {
    const result = await addDish(dishForm, selectedFile.value)
    console.log('=== 添加成功，返回结果 ===')
    console.log(result)
    ElMessage.success('添加成功')
    dishDialogVisible.value = false
    loadDishes()
  } catch (e) {
    console.error('=== 捕获到错误 ===')
    console.error('错误消息:', e.message)

    // 尝试重新加载列表，确认是否实际成功
    try {
      await loadDishes()
      console.log('重新加载后的菜品列表:', dishList.value.length, '个菜品')

      // 检查是否有新添加的菜品
      const hasNewDish = dishList.value.some(dish =>
          dish.dishName === dishForm.dishName &&
          dish.price == dishForm.price
      )

      if (hasNewDish) {
        console.log('检测到新菜品已添加，可能是误报错误')
        ElMessage.success('操作成功')
        dishDialogVisible.value = false
      } else {
        ElMessage.error('添加失败，请重试')
      }
    } catch (loadError) {
      ElMessage.error('添加失败: ' + (e.message || '未知错误'))
    }
  }
}

const openEditDishDialog = (row) => {
  console.log('=== 编辑菜品 ===')
  console.log('原始数据:', row)
  console.log('row.id:', row.id)
  console.log('row.dishName:', row.dishName)
  console.log('row.price:', row.price)
  console.log('row.categoryId:', row.categoryId)

  editDishForm.id = row.id
  editDishForm.dishName = row.dishName
  editDishForm.price = row.price
  editDishForm.categoryId = row.categoryId
  editDishForm.imageUrl = row.imageUrl || row.image
  editDishForm.managerId = 1
  editSelectedFile.value = null
  editDishDialogVisible.value = true

  console.log('表单数据已设置:', {
    id: editDishForm.id,
    dishName: editDishForm.dishName,
    price: editDishForm.price,
    categoryId: editDishForm.categoryId
  })
}

const handleEditFileChange = (e) => {
  editSelectedFile.value = e.target.files[0]
}

const handleUpdateDish = async () => {
  if (!editDishForm.dishName) {
    return ElMessage.warning('请填写菜品名称')
  }
  if (!editDishForm.id) {
    return ElMessage.error('菜品ID缺失,请重新打开编辑窗口')
  }

  console.log('=== 准备更新菜品 ===')
  console.log('表单数据:', {
    id: editDishForm.id,
    dishName: editDishForm.dishName,
    price: editDishForm.price,
    categoryId: editDishForm.categoryId,
    managerId: editDishForm.managerId
  })
  console.log('是否有新图片:', !!editSelectedFile.value)

  try {
    await updateDish(editDishForm, editSelectedFile.value)
    ElMessage.success('更新成功')
    editDishDialogVisible.value = false
    loadDishes()
  } catch (e) {
    console.error('=== 更新失败 ===')
    console.error('错误详情:', e)
    console.error('响应数据:', e.response)
    ElMessage.error('更新失败: ' + (e.response?.data?.message || e.message))
  }
}

const handleDeleteDish = (id) => {
  ElMessageBox.confirm('确定删除该菜品？', '提示', { type: 'warning' })
      .then(async () => {
        await deleteDish(id)
        ElMessage.success('删除成功')
        loadDishes()
      })
      .catch(() => {})
}

onMounted(() => {
  loadCategories()
  loadDishes()
})

defineExpose({ loadDishes })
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
</style>
