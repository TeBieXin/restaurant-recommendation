<template>
    <div class="category-manage">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>分类管理</span>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加分类
            </el-button>
          </div>
        </template>
  
        <!-- 分类列表 -->
        <el-table :data="categoryList" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="分类名称" />
          <el-table-column prop="sort" label="排序" width="100" align="center" />
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(row.id)">
                删除
              </el-button>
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
        <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
          <el-form-item label="分类名称" prop="name">
            <el-input v-model="formData.name" placeholder="请输入分类名称" />
          </el-form-item>
          
          <el-form-item label="排序" prop="sort">
            <el-input-number 
              v-model="formData.sort" 
              :min="0" 
              :max="999"
              placeholder="数字越小越靠前"
            />
          </el-form-item>
          
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
  
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            确定
          </el-button>
        </template>
      </el-dialog>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Plus } from '@element-plus/icons-vue'
  import { 
    getAdminCategoryList, 
    addCategory, 
    updateCategory, 
    deleteCategory 
  } from '@/api/admin/category'
  
  const categoryList = ref([])
  const dialogVisible = ref(false)
  const dialogTitle = ref('添加分类')
  const submitting = ref(false)
  const formRef = ref()
  
  const formData = ref({
    id: null,
    name: '',
    sort: 0,
    status: 1
  })
  
  const formRules = {
    name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
    sort: [{ required: true, message: '请输入排序', trigger: 'blur' }],
    status: [{ required: true, message: '请选择状态', trigger: 'change' }]
  }
  
  // 加载分类列表
  const loadCategoryList = async () => {
    try {
      const res = await getAdminCategoryList()
      categoryList.value = res.data
    } catch (error) {
      console.error('加载分类列表失败:', error)
    }
  }
  
  // 添加分类
  const handleAdd = () => {
    dialogTitle.value = '添加分类'
    formData.value = {
      id: null,
      name: '',
      sort: 0,
      status: 1
    }
    dialogVisible.value = true
  }
  
  // 编辑分类
  const handleEdit = (row) => {
    dialogTitle.value = '编辑分类'
    formData.value = {
      id: row.id,
      name: row.name,
      sort: row.sort,
      status: row.status
    }
    dialogVisible.value = true
  }
  
  // 提交表单
  const handleSubmit = async () => {
    await formRef.value.validate(async (valid) => {
      if (valid) {
        submitting.value = true
        try {
          if (formData.value.id) {
            // 编辑
            await updateCategory(formData.value.id, formData.value)
            ElMessage.success('修改成功')
          } else {
            // 添加
            await addCategory(formData.value)
            ElMessage.success('添加成功')
          }
          dialogVisible.value = false
          loadCategoryList()
        } catch (error) {
          console.error('操作失败:', error)
        } finally {
          submitting.value = false
        }
      }
    })
  }
  
  // 删除分类
  const handleDelete = async (id) => {
    try {
      await ElMessageBox.confirm('确定要删除这个分类吗？删除后该分类下的菜品将无法显示！', '警告', {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      })
      
      await deleteCategory(id)
      ElMessage.success('删除成功')
      loadCategoryList()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('删除失败:', error)
      }
    }
  }
  
  onMounted(() => {
    loadCategoryList()
  })
  </script>
  
  <style scoped>
  .category-manage {
    max-width: 1400px;
    margin: 0 auto;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 16px;
    font-weight: bold;
  }
  </style>