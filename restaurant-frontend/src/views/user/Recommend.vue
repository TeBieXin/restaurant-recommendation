<template>
    <div class="recommend-page">
      <div class="container">
        <!-- 页面标题 -->
        <div class="page-header">
          <div class="header-content">
            <div class="header-icon">
              <el-icon :size="50" class="recommend-hero-icon"><MagicStick /></el-icon>
            </div>
            <div class="header-text">
              <h1>智能推荐</h1>
              <p>基于您的历史订单和口味偏好，为您精心挑选</p>
            </div>
          </div>
          <div class="header-decoration">
            <div class="decoration-circle"></div>
            <div class="decoration-circle"></div>
            <div class="decoration-circle"></div>
          </div>
        </div>
  
        <!-- 推荐说明 -->
        <el-alert
          v-if="recommendations.length > 0"
          type="success"
          :closable="false"
          class="recommend-alert"
        >
          <template #default>
            <div class="alert-content">
              <el-icon :size="20"><CircleCheck /></el-icon>
              <span>已为您找到 <strong>{{ recommendations.length }}</strong> 道推荐菜品</span>
            </div>
          </template>
        </el-alert>

        <el-card v-if="recommendations.length > 0" class="wordcloud-card" shadow="never">
          <template #header>
            <div class="wordcloud-head">
              <span class="wordcloud-title">全站菜品热度词云</span>
              <span class="wordcloud-desc">按被点数量（销量）展示，销量越高字体越大</span>
            </div>
          </template>
          <div ref="wordCloudRef" class="wordcloud-box"></div>
        </el-card>
  
        <!-- 推荐菜品列表 -->
        <div v-if="recommendations.length > 0" class="recommend-content">
          <el-row :gutter="24">
            <el-col 
              :xs="24" :sm="12" :md="8" :lg="6" 
              v-for="(item, index) in recommendations" 
              :key="item.dish.id"
            >
              <div class="recommend-card" :class="`rank-${index + 1}`">
                <!-- 排名徽章 -->
                <div class="rank-badge" v-if="index < 3">
                  <el-icon v-if="index === 0"><Medal /></el-icon>
                  <el-icon v-else-if="index === 1"><Trophy /></el-icon>
                  <el-icon v-else><TrophyBase /></el-icon>
                  <span>NO.{{ index + 1 }}</span>
                </div>
                <div class="rank-badge normal" v-else>
                  <span>TOP {{ index + 1 }}</span>
                </div>
  
                <!-- 菜品图片 -->
                <div class="dish-image-wrapper" @click="viewDish(item.dish)">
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
                    <el-icon :size="40"><View /></el-icon>
                    <span>查看详情</span>
                  </div>
                </div>
  
                <!-- 菜品信息 -->
                <div class="card-body">
                  <h3 class="dish-name">{{ item.dish.name }}</h3>
                  <p class="dish-desc">{{ item.dish.description }}</p>
  
                  <!-- 推荐分数 -->
                  <div class="recommend-score">
                    <div class="score-label">推荐指数</div>
                    <el-rate 
                      v-model="item.displayScore" 
                      disabled 
                      :max="5"
                      :colors="['#f56c6c', '#e6a23c', '#67c23a']"
                    />
                    <span class="score-value">{{ item.displayScore }}/5</span>
                  </div>
  
                  <!-- 推荐理由 -->
                  <div class="recommend-reason">
                    <el-icon><Star /></el-icon>
                    <span>{{ item.reason || '为您推荐' }}</span>
                  </div>
  
                  <!-- 口味标签 -->
                  <div class="taste-tags" v-if="item.dish.tasteTags">
                    <el-tag 
                      v-for="(tag, idx) in item.dish.tasteTags.split(',')" 
                      :key="idx"
                      size="small"
                      :type="getTagType(idx)"
                      effect="plain"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
  
                  <!-- 销量信息 -->
                  <div class="dish-stats">
                    <div class="stat-item">
                      <el-icon><ShoppingBag /></el-icon>
                      <span>销量 {{ item.dish.sales }}</span>
                    </div>
                    <div class="stat-item">
                      <el-icon><Star /></el-icon>
                      <span>库存 {{ item.dish.stock }}</span>
                    </div>
                  </div>
  
                  <!-- 底部操作 -->
                  <div class="card-footer">
                    <div class="price-box">
                      <span class="price-symbol">¥</span>
                      <span class="price-value">{{ item.dish.price }}</span>
                    </div>
                    <el-button 
                      type="primary" 
                      :icon="ShoppingCart"
                      @click="addToCart(item.dish)"
                      round
                      size="default"
                    >
                      加入购物车
                    </el-button>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
  
        <!-- 空状态 -->
        <el-empty 
          v-else 
          description="暂无推荐"
          class="empty-state"
        >
          <template #image>
            <div class="empty-image">
              <el-icon :size="100" color="#909399"><FoodIcon /></el-icon>
            </div>
          </template>
          <template #description>
            <div class="empty-desc">
              <p>暂无推荐菜品</p>
              <p class="sub-desc">快去下单吧！系统会根据您的订单为您推荐美食哦~</p>
            </div>
          </template>
          <el-button type="primary" size="large" @click="$router.push('/user/home')" round>
            <el-icon><ShoppingCart /></el-icon>
            去点餐
          </el-button>
        </el-empty>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted, onUnmounted, nextTick } from 'vue'
  import WordCloud from 'wordcloud'
  import { ElMessage } from 'element-plus'
  import { 
    MagicStick, 
    Star, 
    ShoppingCart, 
    Picture,
    Loading,
    View,
    ShoppingBag,
    CircleCheck,
    Medal,
    Trophy,
    TrophyBase,
    Food as FoodIcon
  } from '@element-plus/icons-vue'
  import { getDishPage, getRecommendations } from '@/api/dish'
  import { addToCart as addToCartApi } from '@/api/cart'
  import { recommendationDisplayScore } from '@/utils/recommendationDisplay'
  
  const recommendations = ref([])
  const wordCloudRef = ref(null)
  const allDishesForCloud = ref([])
  
  // 获取标签类型
  const getTagType = (index) => {
    const types = ['', 'success', 'warning', 'danger', 'info']
    return types[index % types.length]
  }
  
  // 加载推荐
  const loadRecommendations = async () => {
    try {
      const res = await getRecommendations()
      recommendations.value = res.data.map((item) => ({
        ...item,
        displayScore: recommendationDisplayScore(item.dish?.id, item.score)
      }))
    } catch (error) {
      console.error('加载推荐失败:', error)
    }
  }

  const loadAllDishWordCloudData = async () => {
    try {
      const firstRes = await getDishPage({
        pageNum: 1,
        pageSize: 200,
        keyword: '',
        categoryId: null
      })
      const firstPage = firstRes?.data || {}
      const total = Number(firstPage.total) || 0
      let records = [...(firstPage.records || [])]

      if (total > records.length) {
        const nextRes = await getDishPage({
          pageNum: 2,
          pageSize: 200,
          keyword: '',
          categoryId: null
        })
        records = records.concat(nextRes?.data?.records || [])
      }

      // 去重，避免跨页重复
      const uniqueById = new Map()
      records.forEach((d) => {
        if (d?.id != null) uniqueById.set(d.id, d)
      })
      allDishesForCloud.value = [...uniqueById.values()]
    } catch (error) {
      console.error('加载词云菜品数据失败:', error)
      allDishesForCloud.value = []
    }
  }

  const buildWordData = () => {
    return allDishesForCloud.value
      .map((dish) => ({
        name: dish?.name || '未知菜品',
        value: Math.max(1, Number(dish?.sales) || 0)
      }))
      .sort((a, b) => b.value - a.value)
      .slice(0, 30)
  }

  const renderWordCloud = () => {
    if (!wordCloudRef.value) return
    const data = buildWordData()
    const list = data.length ? data.map((d) => [d.name, d.value]) : [['暂无菜品数据', 1]]
    const colors = ['#ea580c', '#f97316', '#22c55e', '#3b82f6', '#8b5cf6', '#16a34a']
    WordCloud(wordCloudRef.value, {
      list,
      gridSize: Math.round(8 * (wordCloudRef.value.offsetWidth / 1024)),
      weightFactor: (size) => Math.max(14, Math.min(70, size * 1.2)),
      fontFamily: 'Microsoft YaHei, PingFang SC, sans-serif',
      color: () => colors[Math.floor(Math.random() * colors.length)],
      rotateRatio: 0.1,
      minRotation: -Math.PI / 9,
      maxRotation: Math.PI / 9,
      backgroundColor: 'transparent',
      drawOutOfBound: false,
      shrinkToFit: true
    })
  }
  
  // 查看菜品详情
  const viewDish = (dish) => {
    ElMessage.info(`查看 ${dish.name} 的详情`)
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
  
  const handleResize = () => {
    renderWordCloud()
  }

  onMounted(() => {
    Promise.all([loadRecommendations(), loadAllDishWordCloudData()])
      .then(async () => {
        await nextTick()
        renderWordCloud()
      })
      .catch((error) => {
        console.error(error)
      })
      .finally(() => {
        window.addEventListener('resize', handleResize)
      })
  })

  onUnmounted(() => {
    window.removeEventListener('resize', handleResize)
  })
  </script>
  
  <style scoped>
  .recommend-page {
    min-height: 100%;
    background: linear-gradient(180deg, var(--el-color-primary-light-9) 0%, var(--app-surface, #fff) 42%);
  }

  .recommend-hero-icon {
    color: #fff;
  }
  
  .container {
    max-width: 1400px;
    margin: 0 auto;
  }
  
  /* 页面标题 */
  .page-header {
    position: relative;
    background: var(--app-gradient, linear-gradient(135deg, #ea580c, #9a3412));
    border-radius: var(--app-radius, 14px);
    padding: 40px;
    margin-bottom: 30px;
    overflow: hidden;
    box-shadow: 0 20px 50px -18px rgba(234, 88, 12, 0.45);
    border: 1px solid rgba(255, 255, 255, 0.12);
  }
  
  .header-content {
    position: relative;
    z-index: 2;
    display: flex;
    align-items: center;
    gap: 20px;
    color: white;
  }
  
  .header-icon {
    background: rgba(255, 255, 255, 0.2);
    border-radius: 50%;
    padding: 15px;
    backdrop-filter: blur(10px);
  }
  
  .header-text h1 {
    font-size: 36px;
    margin-bottom: 8px;
    font-weight: bold;
  }
  
  .header-text p {
    font-size: 16px;
    opacity: 0.95;
  }
  
  .header-decoration {
    position: absolute;
    top: 0;
    right: 0;
    width: 300px;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 20px;
    padding-right: 40px;
    opacity: 0.2;
  }
  
  .decoration-circle {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    background: white;
    animation: float 3s ease-in-out infinite;
  }
  
  .decoration-circle:nth-child(2) {
    animation-delay: 1s;
  }
  
  .decoration-circle:nth-child(3) {
    animation-delay: 2s;
  }
  
  @keyframes float {
    0%, 100% { transform: translateY(0); }
    50% { transform: translateY(-20px); }
  }
  
  /* 推荐提示 */
  .recommend-alert {
    margin-bottom: 30px;
    border-radius: 12px;
    border: none;
    background: linear-gradient(135deg, #e8f5e9 0%, #f1f8e9 100%);
  }
  
  .alert-content {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 15px;
    color: #67c23a;
  }
  
  .alert-content strong {
    color: var(--el-color-primary);
    font-size: 18px;
    margin: 0 5px;
  }
  
  /* 推荐卡片 */
  .recommend-content {
    margin-top: 20px;
  }

  .wordcloud-card {
    border-radius: var(--app-radius, 14px);
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    margin-bottom: 24px;
  }

  .wordcloud-head {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    gap: 12px;
    flex-wrap: wrap;
  }

  .wordcloud-title {
    font-size: 16px;
    font-weight: 800;
    color: var(--app-text, #18181b);
  }

  .wordcloud-desc {
    font-size: 12px;
    color: var(--app-muted, #a1a1aa);
  }

  .wordcloud-box {
    width: 100%;
    height: 350px;
    border-radius: 12px;
    background: radial-gradient(circle at 22% 18%, rgba(249, 115, 22, 0.14), transparent 55%),
      radial-gradient(circle at 75% 78%, rgba(59, 130, 246, 0.12), transparent 50%),
      linear-gradient(145deg, rgba(255, 255, 255, 0.95), rgba(255, 247, 237, 0.84));
  }
  
  .recommend-card {
    background: var(--app-surface, #fff);
    border-radius: var(--app-radius, 14px);
    overflow: hidden;
    transition: transform 0.35s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.35s ease;
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
    margin-bottom: 24px;
    position: relative;
    height: 100%;
    display: flex;
    flex-direction: column;
  }
  
  .recommend-card:hover {
    transform: translateY(-6px);
    box-shadow: var(--app-shadow-hover, 0 24px 48px -20px rgba(15, 23, 42, 0.18));
  }
  
  /* 前三名特殊样式 */
  .recommend-card.rank-1 {
    border: 2px solid #ffd700;
  }
  
  .recommend-card.rank-2 {
    border: 2px solid #c0c0c0;
  }
  
  .recommend-card.rank-3 {
    border: 2px solid #cd7f32;
  }
  
  /* 排名徽章 */
  .rank-badge {
    position: absolute;
    top: 12px;
    left: 12px;
    background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
    color: #333;
    padding: 8px 16px;
    border-radius: 20px;
    font-size: 14px;
    font-weight: bold;
    z-index: 3;
    display: flex;
    align-items: center;
    gap: 6px;
    box-shadow: 0 4px 12px rgba(255, 215, 0, 0.4);
  }
  
  .rank-badge.normal {
    background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);
    color: white;
  }
  
  /* 图片 */
  .dish-image-wrapper {
    position: relative;
    width: 100%;
    height: 220px;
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
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 10px;
    opacity: 0;
    transition: opacity 0.3s;
    color: white;
  }
  
  .dish-image-wrapper:hover .image-overlay {
    opacity: 1;
  }
  
  .image-overlay span {
    font-size: 16px;
    font-weight: bold;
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
    font-size: 40px;
  }
  
  /* 卡片内容 */
  .card-body {
    padding: 20px;
    flex: 1;
    display: flex;
    flex-direction: column;
  }
  
  .dish-name {
    font-size: 18px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .dish-desc {
    font-size: 14px;
    color: #909399;
    margin-bottom: 16px;
    height: 40px;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
  
  /* 推荐分数 */
  .recommend-score {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 12px;
    padding: 12px;
    background: linear-gradient(135deg, #fff7e6 0%, #fff1cc 100%);
    border-radius: 8px;
  }
  
  .score-label {
    font-size: 13px;
    color: #e6a23c;
    font-weight: bold;
  }
  
  .score-value {
    font-size: 14px;
    color: #e6a23c;
    font-weight: bold;
  }
  
  /* 推荐理由 */
  .recommend-reason {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    padding: 10px 14px;
    background: linear-gradient(135deg, #fef0f0 0%, #fff5f5 100%);
    border-radius: 8px;
    border-left: 3px solid #f56c6c;
  }
  
  .recommend-reason span {
    font-size: 14px;
    color: #f56c6c;
    font-weight: 500;
  }
  
  /* 口味标签 */
  .taste-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    margin-bottom: 12px;
  }
  
  /* 统计信息 */
  .dish-stats {
    display: flex;
    gap: 20px;
    margin-bottom: 16px;
    padding-bottom: 16px;
    border-bottom: 1px solid #ebeef5;
  }
  
  .stat-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #606266;
  }
  
  /* 底部 */
  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: auto;
  }
  
  .price-box {
    display: flex;
    align-items: baseline;
  }
  
  .price-symbol {
    font-size: 18px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
    margin-right: 4px;
  }
  
  .price-value {
    font-size: 28px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
  }
  
  /* 空状态 */
  .empty-state {
    padding: 80px 20px;
  }
  
  .empty-image {
    margin-bottom: 20px;
  }
  
  .empty-desc {
    font-size: 16px;
    color: #606266;
  }
  
  .empty-desc p {
    margin: 8px 0;
  }
  
  .sub-desc {
    font-size: 14px;
    color: #909399;
  }
  
  /* 响应式 */
  @media (max-width: 768px) {
    .page-header {
      padding: 30px 20px;
    }
    
    .header-text h1 {
      font-size: 24px;
    }
    
    .header-decoration {
      display: none;
    }
  }
  </style>