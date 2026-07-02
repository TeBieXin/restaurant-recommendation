<template>
    <div class="home">
      <div class="container">
        <!-- 推荐菜品 -->
        <div class="section" v-if="recommendations.length > 0">
          <div class="section-header">
            <div class="section-title">
              <el-icon :size="28" class="section-icon section-icon--accent"><MagicStick /></el-icon>
              <h2>智能推荐</h2>
            </div>
            <el-link type="primary" @click="$router.push('/user/recommend')">
              查看更多 <el-icon><ArrowRight /></el-icon>
            </el-link>
          </div>
  
          <el-row :gutter="20" class="recommend-list">
            <el-col :xs="24" :sm="12" :md="6" v-for="(item, index) in recommendations" :key="item.dish.id">
              <div class="recommend-card">
                <div class="card-badge">
                  <el-icon><TrophyBase /></el-icon>
                  TOP {{ index + 1 }}
                </div>
                
                <div class="dish-image-container" @click="viewDish(item.dish)">
                  <el-image 
                    :src="item.dish.image" 
                    fit="cover" 
                    class="dish-image"
                    lazy
                  >
                    <template #placeholder>
                      <div class="image-loading">
                        <el-icon class="is-loading"><Loading /></el-icon>
                      </div>
                    </template>
                    <template #error>
                      <div class="image-error">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  <div class="image-overlay">
                    <el-icon :size="30"><View /></el-icon>
                  </div>
                </div>
                
                <div class="card-content">
                  <h3 class="dish-name">{{ item.dish.name }}</h3>
                  
                  <div class="recommend-reason">
                    <el-icon color="#f56c6c"><Star /></el-icon>
                    <span>{{ item.reason || '为您推荐' }}</span>
                  </div>
                  
                  <div class="card-footer">
                    <div class="price-box">
                      <span class="price">¥{{ item.dish.price }}</span>
                      <span class="sales">销量 {{ item.dish.sales }}</span>
                    </div>
                    <el-button 
                      type="primary" 
                      size="small" 
                      :icon="ShoppingCart"
                      @click="addToCart(item.dish)"
                      round
                    >
                      加入
                    </el-button>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
  
        <!-- 分类导航 -->
        <div class="section">
          <div class="section-header">
            <div class="section-title">
              <el-icon :size="28" class="section-icon section-icon--success"><ForkSpoon /></el-icon>
              <h2>菜品分类</h2>
            </div>
          </div>
  
          <div class="category-grid">
            <div 
              v-for="category in categories" 
              :key="category.id"
              class="category-item"
              :class="{ active: selectedCategory === category.id }"
              @click="selectCategory(category.id)"
            >
              <div class="category-icon">{{ getCategoryIcon(category.name) }}</div>
              <span>{{ category.name }}</span>
            </div>
            <div 
              class="category-item"
              :class="{ active: selectedCategory === null }"
              @click="selectCategory(null)"
            >
              <div class="category-icon">🍱</div>
              <span>全部</span>
            </div>
          </div>
        </div>
  
        <!-- 搜索栏 -->
        <div class="search-section">
          <el-input
            v-model="keyword"
            placeholder="搜索您想吃的美食..."
            size="large"
            clearable
            @input="handleSearch"
            class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
            <template #append>
              <el-button :icon="Search" @click="handleSearch">搜索</el-button>
            </template>
          </el-input>
        </div>
  
        <!-- 菜品列表 -->
        <div class="section">
          <div class="section-header">
            <div class="section-title">
              <el-icon :size="28" class="section-icon section-icon--warm"><Food /></el-icon>
              <h2>热门美食</h2>
            </div>
            <div class="sort-tabs">
              <el-radio-group v-model="sortType" size="small" @change="handleSort">
                <el-radio-button label="default">默认</el-radio-button>
                <el-radio-button label="sales">销量</el-radio-button>
                <el-radio-button label="price">价格</el-radio-button>
              </el-radio-group>
            </div>
          </div>
  
          <el-row :gutter="20" v-loading="loading">
            <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="dish in dishList" :key="dish.id">
              <div class="dish-card">
                <div class="dish-image-wrapper" @click="viewDish(dish)">
                  <el-image 
                    :src="dish.image" 
                    fit="cover" 
                    class="dish-image"
                    lazy
                  >
                    <template #placeholder>
                      <div class="image-loading">
                        <el-icon class="is-loading"><Loading /></el-icon>
                      </div>
                    </template>
                    <template #error>
                      <div class="image-error">
                        <el-icon><Picture /></el-icon>
                      </div>
                    </template>
                  </el-image>
  
                  <div class="image-overlay">
                    <el-icon :size="30"><View /></el-icon>
                  </div>
  
                  <div class="dish-tags" v-if="dish.tasteTags">
                    <el-tag 
                      v-for="(tag, index) in dish.tasteTags.split(',').slice(0, 2)" 
                      :key="index"
                      size="small"
                      effect="dark"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
  
                  <div class="stock-badge" v-if="dish.stock <= 10 && dish.stock > 0">
                    仅剩 {{ dish.stock }} 份
                  </div>
                  <div class="stock-badge sold-out" v-if="dish.stock <= 0">
                    已售罄
                  </div>
                </div>
                
                <div class="dish-info">
                  <h3 class="dish-name" :title="dish.name">{{ dish.name }}</h3>
                  <p class="dish-desc" :title="dish.description">{{ dish.description }}</p>
                  
                  <div class="dish-meta">
                    <el-tag size="small" type="info">{{ dish.categoryName }}</el-tag>
                    <span class="sales-info">
                      <el-icon><ShoppingBag /></el-icon>
                      已售 {{ dish.sales }}
                    </span>
                  </div>
                  
                  <div class="dish-footer">
                    <div class="price-container">
                      <span class="price-label">¥</span>
                      <span class="price-value">{{ dish.price }}</span>
                    </div>
                    <el-button
                      type="primary"
                      size="default"
                      :icon="ShoppingCart"
                      @click="addToCart(dish)"
                      :disabled="dish.stock <= 0"
                      round
                    >
                      {{ dish.stock > 0 ? '加入购物车' : '已售罄' }}
                    </el-button>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
  
          <!-- 空状态 -->
          <el-empty v-if="dishList.length === 0 && !loading" description="暂无菜品">
            <el-button type="primary" @click="selectCategory(null)">查看全部</el-button>
          </el-empty>
  
          <!-- 分页 -->
          <div class="pagination-wrapper" v-if="total > 0">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[12, 24, 36, 48]"
              @current-change="loadDishList"
              @size-change="loadDishList"
              layout="total, sizes, prev, pager, next, jumper"
              background
            />
          </div>
        </div>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { ElMessage } from 'element-plus'
  import { 
    Picture, 
    ShoppingCart, 
    Star, 
    MagicStick,
    Search,
    Food,
    ForkSpoon,
    View,
    Loading,
    ShoppingBag,
    ArrowRight,
    TrophyBase
  } from '@element-plus/icons-vue'
  import { getCategoryList } from '@/api/category'
  import { getDishPage, getRecommendations } from '@/api/dish'
  import { addToCart as addToCartApi } from '@/api/cart'
  import { recommendationDisplayScore } from '@/utils/recommendationDisplay'
  
  const categories = ref([])
  const selectedCategory = ref(null)
  const recommendations = ref([])
  const dishList = ref([])
  const keyword = ref('')
  const pageNum = ref(1)
  const pageSize = ref(12)
  const total = ref(0)
  const loading = ref(false)
  const sortType = ref('default')
  
  // 分类图标映射
  const getCategoryIcon = (name) => {
    const iconMap = {
      '热菜': '🍖',
      '凉菜': '🥗',
      '主食': '🍚',
      '汤羹': '🍲',
      '饮料': '🥤',
      '甜品': '🍰'
    }
    return iconMap[name] || '🍽️'
  }
  
  // 加载分类
  const loadCategories = async () => {
    try {
      const res = await getCategoryList()
      categories.value = res.data
    } catch (error) {
      console.error('加载分类失败:', error)
    }
  }
  
  // 加载推荐菜品
  const loadRecommendations = async () => {
    try {
      const res = await getRecommendations()
      recommendations.value = res.data.slice(0, 4).map((item) => ({
        ...item,
        displayScore: recommendationDisplayScore(item.dish?.id, item.score)
      }))
    } catch (error) {
      console.error('加载推荐失败:', error)
    }
  }
  
  // 加载菜品列表
  const loadDishList = async () => {
    loading.value = true
    try {
      const res = await getDishPage({
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: keyword.value,
        categoryId: selectedCategory.value
      })
      dishList.value = res.data.records
      total.value = res.data.total
      
      // 根据排序类型排序
      if (sortType.value === 'sales') {
        dishList.value.sort((a, b) => b.sales - a.sales)
      } else if (sortType.value === 'price') {
        dishList.value.sort((a, b) => a.price - b.price)
      }
    } catch (error) {
      console.error('加载菜品失败:', error)
      ElMessage.error('加载菜品失败')
    } finally {
      loading.value = false
    }
  }
  
  // 选择分类
  const selectCategory = (categoryId) => {
    selectedCategory.value = categoryId
    pageNum.value = 1
    loadDishList()
  }
  
  // 搜索
  const handleSearch = () => {
    pageNum.value = 1
    loadDishList()
  }
  
  // 排序
  const handleSort = () => {
    loadDishList()
  }
  
  // 查看菜品详情
  const viewDish = (dish) => {
    ElMessage.info(`查看 ${dish.name} 的详情`)
    // 可以跳转到详情页或显示详情弹窗
  }
  
  // 添加到购物车
  const addToCart = async (dish) => {
    try {
      await addToCartApi({ dishId: dish.id, quantity: 1 })
      ElMessage.success({
        message: `已将 ${dish.name} 加入购物车`,
        duration: 2000
      })
    } catch (error) {
      console.error('添加购物车失败:', error)
    }
  }
  
  onMounted(() => {
    loadCategories()
    loadRecommendations()
    loadDishList()
  })
  </script>
  
  <style scoped>
  .home {
    min-height: 100%;
  }
  
  .container {
    max-width: 1400px;
    margin: 0 auto;
  }
  
  /* 区块样式 */
  .section {
    margin-bottom: 40px;
  }
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
  }
  
  .section-title {
    display: flex;
    align-items: center;
    gap: 12px;
  }
  
  .section-title h2 {
    font-size: 24px;
    color: var(--app-text, #18181b);
    font-weight: 800;
    letter-spacing: -0.02em;
  }

  .section-icon--accent {
    color: var(--el-color-primary);
  }

  .section-icon--success {
    color: var(--el-color-success);
  }

  .section-icon--warm {
    color: var(--el-color-warning);
  }
  
  /* 推荐卡片 */
  .recommend-list {
    margin-bottom: 20px;
  }
  
  .recommend-card {
    background: var(--app-surface, #fff);
    border-radius: var(--app-radius, 14px);
    overflow: hidden;
    transition: transform 0.35s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.35s ease;
    position: relative;
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
    margin-bottom: 20px;
  }
  
  .recommend-card:hover {
    transform: translateY(-6px);
    box-shadow: var(--app-shadow-hover, 0 24px 48px -20px rgba(15, 23, 42, 0.18));
  }
  
  .card-badge {
    position: absolute;
    top: 12px;
    left: 12px;
    background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
    color: #333;
    padding: 6px 14px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: bold;
    z-index: 2;
    display: flex;
    align-items: center;
    gap: 4px;
    box-shadow: 0 2px 8px rgba(255, 215, 0, 0.4);
  }
  
  .dish-image-container {
    position: relative;
    width: 100%;
    height: 200px;
    overflow: hidden;
    cursor: pointer;
  }
  
  .dish-image {
    width: 100%;
    height: 100%;
    transition: transform 0.3s;
  }
  
  .recommend-card:hover .dish-image {
    transform: scale(1.1);
  }
  
  .image-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s;
    color: white;
  }
  
  .dish-image-container:hover .image-overlay {
    opacity: 1;
  }
  
  .image-loading,
  .image-error {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 100%;
    height: 100%;
    background: #f5f7fa;
    color: #909399;
    font-size: 30px;
  }
  
  .card-content {
    padding: 16px;
  }
  
  .dish-name {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    color: #303133;
  }
  
  .recommend-reason {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 12px;
    padding: 8px 12px;
    background: linear-gradient(135deg, #fef0f0 0%, #fff5f5 100%);
    border-radius: 8px;
    border-left: 3px solid #f56c6c;
  }
  
  .recommend-reason span {
    font-size: 13px;
    color: #f56c6c;
    font-weight: 500;
  }
  
  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .price-box {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }
  
  .price {
    font-size: 22px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
  }
  
  .sales {
    font-size: 12px;
    color: #909399;
  }
  
  /* 分类网格 */
  .category-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 15px;
  }
  
  .category-item {
    background: var(--app-surface, #fff);
    padding: 20px;
    border-radius: var(--app-radius-sm, 10px);
    text-align: center;
    cursor: pointer;
    transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
    border: 2px solid transparent;
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
  }
  
  .category-item:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  }
  
  .category-item.active {
    border-color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);
    box-shadow: 0 8px 24px rgba(234, 88, 12, 0.12);
  }
  
  .category-icon {
    font-size: 40px;
    margin-bottom: 8px;
  }
  
  .category-item span {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
  }
  
  /* 搜索栏 */
  .search-section {
    margin-bottom: 30px;
  }
  
  .search-input {
    max-width: 600px;
    margin: 0 auto;
  }
  
  .search-input :deep(.el-input__wrapper) {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    border-radius: 25px;
    padding: 8px 20px;
  }
  
  /* 排序标签 */
  .sort-tabs :deep(.el-radio-button__inner) {
    border-radius: 20px;
    padding: 8px 20px;
  }
  
  /* 菜品卡片 */
  .dish-card {
    background: var(--app-surface, #fff);
    border-radius: var(--app-radius, 14px);
    overflow: hidden;
    transition: transform 0.35s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.35s ease;
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
    margin-bottom: 20px;
    height: 100%;
    display: flex;
    flex-direction: column;
  }
  
  .dish-card:hover {
    transform: translateY(-4px);
    box-shadow: var(--app-shadow-hover, 0 24px 48px -20px rgba(15, 23, 42, 0.18));
  }
  
  .dish-image-wrapper {
    position: relative;
    width: 100%;
    height: 200px;
    overflow: hidden;
    cursor: pointer;
  }
  
  .dish-tags {
    position: absolute;
    bottom: 10px;
    left: 10px;
    display: flex;
    gap: 5px;
    z-index: 2;
  }
  
  .stock-badge {
    position: absolute;
    top: 10px;
    right: 10px;
    background: rgba(255, 152, 0, 0.9);
    color: white;
    padding: 4px 12px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: bold;
    z-index: 2;
  }
  
  .stock-badge.sold-out {
    background: rgba(0, 0, 0, 0.7);
  }
  
  .dish-info {
    padding: 16px;
    flex: 1;
    display: flex;
    flex-direction: column;
  }
  
  .dish-desc {
    font-size: 13px;
    color: #909399;
    margin-bottom: 12px;
    height: 36px;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
  
  .dish-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }
  
  .sales-info {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #909399;
  }
  
  .dish-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 12px;
    border-top: 1px solid #ebeef5;
    margin-top: auto;
  }
  
  .price-container {
    display: flex;
    align-items: baseline;
  }
  
  .price-label {
    font-size: 16px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
    margin-right: 2px;
  }
  
  .price-value {
    font-size: 26px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
  }
  
  /* 分页 */
  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 40px;
    padding: 20px 0;
  }
  
  /* 响应式 */
  @media (max-width: 768px) {
    .category-grid {
      grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
    }
  }
  </style>