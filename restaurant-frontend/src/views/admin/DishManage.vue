<template>
    <div class="dish-manage">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>菜品管理</span>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加菜品
            </el-button>
          </div>
        </template>
  
        <!-- 搜索栏 -->
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索菜品名称"
            style="width: 300px; margin-right: 10px;"
            clearable
            @clear="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch" :icon="Search" />
            </template>
          </el-input>
          
          <el-select 
            v-model="searchCategory" 
            placeholder="选择分类" 
            style="width: 200px;"
            clearable
            @change="handleSearch"
          >
            <el-option label="全部分类" :value="null" />
            <el-option
              v-for="category in categoryList"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </div>
  
        <!-- 菜品列表 -->
        <el-table :data="dishList" stripe style="margin-top: 20px;">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="图片" width="100">
            <template #default="{ row }">
              <el-image 
                :src="getDishImage(row.image)" 
                fit="cover" 
                style="width: 60px; height: 60px; border-radius: 4px;"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="菜品名称" width="150" />
          <el-table-column prop="categoryName" label="分类" width="100" />
          <el-table-column prop="price" label="价格" width="100">
            <template #default="{ row }">
              <span class="price">¥{{ row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="80" align="center" />
          <el-table-column prop="sales" label="销量" width="80" align="center" />
          <el-table-column prop="tasteTags" label="口味标签" width="150">
            <template #default="{ row }">
              <el-tag 
                v-for="tag in (row.tasteTags || '').split(',')" 
                :key="tag"
                size="small"
                style="margin-right: 5px;"
              >
                {{ tag }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.status"
                :active-value="1"
                :inactive-value="0"
                @change="handleStatusChange(row)"
              />
            </template>
          </el-table-column>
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
  
        <!-- 分页 -->
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            @current-change="loadDishList"
            layout="total, prev, pager, next, jumper"
            background
          />
        </div>
      </el-card>
  
      <!-- 添加/编辑对话框 -->
      <el-dialog 
        v-model="dialogVisible" 
        :title="dialogTitle"
        width="600px"
      >
        <el-form :model="formData" :rules="formRules" ref="formRef" label-width="100px">
          <el-form-item label="菜品名称" prop="name">
            <el-input v-model="formData.name" placeholder="请输入菜品名称" />
          </el-form-item>
          
          <el-form-item label="分类" prop="categoryId">
            <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%;">
              <el-option
                v-for="category in categoryList"
                :key="category.id"
                :label="category.name"
                :value="category.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="价格" prop="price">
            <el-input-number 
              v-model="formData.price" 
              :min="0" 
              :precision="2"
              :step="1"
              placeholder="请输入价格"
            />
          </el-form-item>
          
          <el-form-item label="库存" prop="stock">
            <el-input-number 
              v-model="formData.stock" 
              :min="0"
              placeholder="请输入库存"
            />
          </el-form-item>
          
          <el-form-item label="图片地址" prop="image">
            <el-input 
              v-model="formData.image" 
              placeholder="请输入图片URL地址"
              type="textarea"
              :rows="2"
            />
            <div class="form-tip">提示：可以使用 https://unsplash.com 的图片地址</div>
          </el-form-item>
          
          <el-form-item label="口味标签" prop="tasteTags">
            <el-input 
              v-model="formData.tasteTags" 
              placeholder="多个标签用逗号分隔，如：辣,咸,香"
            />
          </el-form-item>
          
          <el-form-item label="描述" prop="description">
            <el-input 
              v-model="formData.description" 
              type="textarea" 
              :rows="3"
              placeholder="请输入菜品描述"
            />
          </el-form-item>
          
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :label="1">上架</el-radio>
              <el-radio :label="0">下架</el-radio>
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
  import { Plus, Search, Picture } from '@element-plus/icons-vue'
  import { getAdminCategoryList } from '@/api/admin/category'
  import { 
    getAdminDishPage, 
    addDish, 
    updateDish, 
    deleteDish,
    updateDishStatus
  } from '@/api/admin/dish'
  
  const categoryList = ref([])
  const dishList = ref([])
  const searchKeyword = ref('')
  const searchCategory = ref(null)
  const pageNum = ref(1)
  const pageSize = ref(10)
  const total = ref(0)
  const dialogVisible = ref(false)
  const dialogTitle = ref('添加菜品')
  const submitting = ref(false)
  const formRef = ref()
  
  const formData = ref({
    id: null,
    name: '',
    categoryId: null,
    price: 0,
    stock: 100,
    image: '',
    tasteTags: '',
    description: '',
    status: 1
  })
  
  const formRules = {
    name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
    categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
    price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
    stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
  }

  const FALLBACK_DISH_IMAGE = 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=400&q=80'

  const getDishImage = (rawUrl) => {
    const url = (rawUrl || '').trim()
    if (!url) return FALLBACK_DISH_IMAGE
    if (!/^https?:\/\//i.test(url)) return FALLBACK_DISH_IMAGE
    return url
  }
  
  // 加载分类列表
  const loadCategoryList = async () => {
    try {
      const res = await getAdminCategoryList()
      categoryList.value = res.data
    } catch (error) {
      console.error('加载分类失败:', error)
    }
  }
  
  // 加载菜品列表
  const loadDishList = async () => {
    try {
      const res = await getAdminDishPage({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value,
        categoryId: searchCategory.value
      })
      dishList.value = res.data.records
      total.value = res.data.total
    } catch (error) {
      console.error('加载菜品失败:', error)
    }
  }
  
  // 搜索
  const handleSearch = () => {
    pageNum.value = 1
    loadDishList()
  }
  
  // 添加菜品
  const handleAdd = () => {
    dialogTitle.value = '添加菜品'
    formData.value = {
      id: null,
      name: '',
      categoryId: null,
      price: 0,
      stock: 100,
      image: '',
      tasteTags: '',
      description: '',
      status: 1
    }
    dialogVisible.value = true
  }
  
  // 编辑菜品
  const handleEdit = (row) => {
    dialogTitle.value = '编辑菜品'
    formData.value = {
      id: row.id,
      name: row.name,
      categoryId: row.categoryId,
      price: row.price,
      stock: row.stock,
      image: row.image,
      tasteTags: row.tasteTags,
      description: row.description,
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
            await updateDish(formData.value.id, formData.value)
            ElMessage.success('修改成功')
          } else {
            // 添加
            await addDish(formData.value)
            ElMessage.success('添加成功')
          }
          dialogVisible.value = false
          loadDishList()
        } catch (error) {
          console.error('操作失败:', error)
        } finally {
          submitting.value = false
        }
      }
    })
  }
  
  // 删除菜品
  const handleDelete = async (id) => {
    try {
      await ElMessageBox.confirm('确定要删除这个菜品吗？', '警告', {
        type: 'warning'
      })
      
      await deleteDish(id)
      ElMessage.success('删除成功')
      loadDishList()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('删除失败:', error)
      }
    }
  }
  
  // 修改状态
  const handleStatusChange = async (row) => {
    try {
      await updateDishStatus(row.id, row.status)
      ElMessage.success('状态修改成功')
    } catch (error) {
      console.error('修改状态失败:', error)
      // 失败后恢复原状态
      row.status = row.status === 1 ? 0 : 1
    }
  }
  
  onMounted(() => {
    loadCategoryList()
    loadDishList()
  })
  </script>
  
  <style scoped>
  .dish-manage {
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
  
  .search-bar {
    display: flex;
    gap: 10px;
  }
  
  .image-error {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 100%;
    height: 100%;
    background: #f5f7fa;
    color: #909399;
    font-size: 20px;
  }
  
  .price {
    color: #f56c6c;
    font-weight: bold;
  }
  
  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }
  
  .form-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 5px;
  }
  </style>