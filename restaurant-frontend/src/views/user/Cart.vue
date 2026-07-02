<template>
    <div class="cart-page">
      <div class="container">
        <!-- 页面标题 -->
        <div class="page-header">
          <div class="header-left">
            <el-icon :size="32" class="page-header-icon"><ShoppingCart /></el-icon>
            <h1>购物车</h1>
            <el-badge :value="cartList.length" :hidden="cartList.length === 0" class="badge" />
          </div>
          <el-button 
            v-if="cartList.length > 0"
            type="danger" 
            :icon="Delete"
            @click="handleClearCart"
            plain
          >
            清空购物车
          </el-button>
        </div>
  
        <!-- 购物车内容 -->
        <div v-if="cartList.length > 0" class="cart-content">
          <!-- 购物车列表 -->
          <div class="cart-list">
            <div 
              v-for="item in cartList" 
              :key="item.id" 
              class="cart-item"
            >
              <div class="item-image">
                <el-image 
                  :src="item.dish.image" 
                  fit="cover"
                >
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
              </div>
  
              <div class="item-info">
                <h3 class="item-name">{{ item.dish.name }}</h3>
                <p class="item-desc">{{ item.dish.description }}</p>
                <div class="item-tags" v-if="item.dish.tasteTags">
                  <el-tag 
                    v-for="(tag, index) in item.dish.tasteTags.split(',').slice(0, 3)" 
                    :key="index"
                    size="small"
                    type="info"
                  >
                    {{ tag }}
                  </el-tag>
                </div>
              </div>
  
              <div class="item-price">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ item.dish.price }}</span>
              </div>
  
              <div class="item-quantity">
                <el-input-number 
                  v-model="item.quantity" 
                  :min="1" 
                  :max="item.dish.stock"
                  @change="handleQuantityChange(item)"
                  size="large"
                />
                <div class="stock-info">库存: {{ item.dish.stock }}</div>
              </div>
  
              <div class="item-subtotal">
                <div class="subtotal-label">小计</div>
                <div class="subtotal-value">
                  ¥{{ (item.dish.price * item.quantity).toFixed(2) }}
                </div>
              </div>
  
              <div class="item-actions">
                <el-button 
                  type="danger" 
                  :icon="Delete"
                  @click="handleRemove(item.id)"
                  circle
                />
              </div>
            </div>
          </div>
  
          <!-- 结算栏 -->
          <div class="cart-summary">
            <div class="summary-card">
              <div class="summary-header">
                <el-icon :size="24"><CreditCard /></el-icon>
                <span>结算信息</span>
              </div>
  
              <div class="summary-body">
                <div class="summary-row">
                  <span class="label">商品总数：</span>
                  <span class="value">{{ totalQuantity }} 件</span>
                </div>
                <div class="summary-row">
                  <span class="label">商品总价：</span>
                  <span class="value">¥{{ totalPrice.toFixed(2) }}</span>
                </div>
                <div class="summary-row">
                  <span class="label">配送费：</span>
                  <span class="value free">免费</span>
                </div>
                <el-divider />
                <div class="summary-row total">
                  <span class="label">应付金额：</span>
                  <span class="value">¥{{ totalPrice.toFixed(2) }}</span>
                </div>
              </div>
  
              <div class="summary-footer">
                <el-button 
                  type="primary" 
                  size="large" 
                  @click="handleCheckout"
                  :icon="ShoppingCartFull"
                  round
                  class="checkout-btn"
                >
                  去结算
                </el-button>
              </div>
            </div>
  
            <!-- 推荐菜品 -->
            <div class="recommend-section" v-if="recommendDishes.length > 0">
              <div class="recommend-header">
                <el-icon :size="20"><Star /></el-icon>
                <span>猜你喜欢</span>
              </div>
              <div class="recommend-list">
                <div 
                  v-for="dish in recommendDishes" 
                  :key="dish.id"
                  class="recommend-item"
                  @click="addRecommendToCart(dish)"
                >
                  <el-image :src="dish.image" fit="cover" />
                  <div class="recommend-info">
                    <div class="recommend-name">{{ dish.name }}</div>
                    <div class="recommend-price">¥{{ dish.price }}</div>
                  </div>
                  <el-icon class="add-icon"><Plus /></el-icon>
                </div>
              </div>
            </div>
          </div>
        </div>
  
        <!-- 空状态 -->
        <el-empty v-else description="购物车是空的" class="empty-cart">
          <template #image>
            <div class="empty-image">
              <el-icon :size="120" class="empty-cart-icon"><ShoppingCartFull /></el-icon>
            </div>
          </template>
          <template #description>
            <div class="empty-desc">
              <p>购物车空空如也</p>
              <p class="sub-desc">快去挑选心仪的美食吧~</p>
            </div>
          </template>
          <el-button 
            type="primary" 
            size="large" 
            @click="$router.push('/user/home')"
            :icon="Food"
            round
          >
            去点餐
          </el-button>
        </el-empty>
  
        <!-- 结算对话框 -->
        <el-dialog 
          v-model="checkoutDialogVisible" 
          title="确认订单"
          width="600px"
          :close-on-click-modal="false"
        >
          <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef" label-width="100px">
            <el-form-item label="收货地址" prop="address">
              <el-input 
                v-model="orderForm.address" 
                placeholder="请输入收货地址"
                :prefix-icon="Location"
              />
            </el-form-item>
            
            <el-form-item label="联系电话" prop="phone">
              <el-input 
                v-model="orderForm.phone" 
                placeholder="请输入联系电话"
                :prefix-icon="Phone"
              />
            </el-form-item>
            
            <el-form-item label="备注">
              <el-input 
                v-model="orderForm.remark" 
                type="textarea" 
                :rows="3"
                placeholder="选填，可以告诉商家您的特殊需求"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
  
            <el-divider />
  
            <div class="order-summary">
              <div class="summary-item">
                <span>商品总数：</span>
                <span>{{ totalQuantity }} 件</span>
              </div>
              <div class="summary-item">
                <span>配送费：</span>
                <span class="free">免费</span>
              </div>
              <div class="summary-item total">
                <span>总计：</span>
                <span class="price">¥{{ totalPrice.toFixed(2) }}</span>
              </div>
            </div>
          </el-form>
  
          <template #footer>
            <el-button @click="checkoutDialogVisible = false" size="large">
              取消
            </el-button>
            <el-button 
              type="primary" 
              @click="handleSubmitOrder" 
              :loading="submitting"
              size="large"
            >
              提交订单
            </el-button>
          </template>
        </el-dialog>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { 
    ShoppingCart, 
    Delete, 
    Picture,
    CreditCard,
    Star,
    Plus,
    Location,
    Phone,
    Food,
    ShoppingCartFull
  } from '@element-plus/icons-vue'
  import { getCartList, updateCartQuantity, removeFromCart, clearCart, addToCart as addToCartApi } from '@/api/cart'
  import { createOrder } from '@/api/order'
  import { getDishPage } from '@/api/dish'
  
  const router = useRouter()
  
  const cartList = ref([])
  const recommendDishes = ref([])
  const checkoutDialogVisible = ref(false)
  const submitting = ref(false)
  const orderFormRef = ref()
  
  const orderForm = ref({
    address: '',
    phone: '',
    remark: ''
  })
  
  const orderRules = {
    address: [{ required: true, message: '请输入收货地址', trigger: 'blur' }],
    phone: [
      { required: true, message: '请输入联系电话', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
    ]
  }
  
  const totalPrice = computed(() => {
    return cartList.value.reduce((sum, item) => {
      return sum + (item.dish.price * item.quantity)
    }, 0)
  })
  
  const totalQuantity = computed(() => {
    return cartList.value.reduce((sum, item) => sum + item.quantity, 0)
  })
  
  // 加载购物车
  const loadCartList = async () => {
    try {
      const res = await getCartList()
      cartList.value = res.data
    } catch (error) {
      console.error('加载购物车失败:', error)
    }
  }
  
  // 加载推荐菜品
  const loadRecommendDishes = async () => {
    try {
      const res = await getDishPage({ pageNum: 1, pageSize: 3 })
      recommendDishes.value = res.data.records.slice(0, 3)
    } catch (error) {
      console.error('加载推荐失败:', error)
    }
  }
  
  // 修改数量
  const handleQuantityChange = async (row) => {
    try {
      await updateCartQuantity(row.id, row.quantity)
      ElMessage.success('已更新数量')
    } catch (error) {
      console.error('更新数量失败:', error)
      loadCartList()
    }
  }
  
  // 删除项
  const handleRemove = async (id) => {
    try {
      await ElMessageBox.confirm('确定要删除这个菜品吗？', '提示', {
        type: 'warning'
      })
      
      await removeFromCart(id)
      ElMessage.success('已删除')
      loadCartList()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('删除失败:', error)
      }
    }
  }
  
  // 清空购物车
  const handleClearCart = async () => {
    try {
      await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
        type: 'warning'
      })
      
      await clearCart()
      ElMessage.success('已清空')
      loadCartList()
    } catch (error) {
      if (error !== 'cancel') {
        console.error('清空失败:', error)
      }
    }
  }
  
  // 去结算
  const handleCheckout = () => {
    checkoutDialogVisible.value = true
  }
  
  // 提交订单
  const handleSubmitOrder = async () => {
    await orderFormRef.value.validate(async (valid) => {
      if (valid) {
        submitting.value = true
        try {
          await createOrder(orderForm.value)
          ElMessage.success('订单提交成功')
          checkoutDialogVisible.value = false
          router.push('/user/order')
        } catch (error) {
          console.error('提交订单失败:', error)
        } finally {
          submitting.value = false
        }
      }
    })
  }
  
  // 添加推荐到购物车
  const addRecommendToCart = async (dish) => {
    try {
      await addToCartApi({ dishId: dish.id, quantity: 1 })
      ElMessage.success(`已将 ${dish.name} 加入购物车`)
      loadCartList()
    } catch (error) {
      console.error('添加失败:', error)
    }
  }
  
  onMounted(() => {
    loadCartList()
    loadRecommendDishes()
  })
  </script>
  
  <style scoped>
  .cart-page {
    min-height: 100%;
  }
  
  .container {
    max-width: 1400px;
    margin: 0 auto;
  }
  
  /* 页面标题 */
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;
    padding: 22px 26px;
    background: rgba(255, 255, 255, 0.85);
    backdrop-filter: blur(10px);
    border-radius: var(--app-radius, 14px);
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
  }

  .page-header-icon {
    color: var(--el-color-primary);
  }

  .empty-cart-icon {
    color: var(--app-muted, #a1a1aa);
  }
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 15px;
  }
  
  .header-left h1 {
    font-size: 26px;
    color: var(--app-text, #18181b);
    font-weight: 800;
    letter-spacing: -0.02em;
    margin: 0;
  }
  
  .badge {
    margin-left: -10px;
  }
  
  /* 购物车内容 */
  .cart-content {
    display: flex;
    gap: 24px;
    align-items: flex-start;
  }
  
  .cart-list {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
  
  /* 购物车项 */
  .cart-item {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 20px;
    background: var(--app-surface, #fff);
    border-radius: var(--app-radius, 14px);
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
    transition: transform 0.25s ease, box-shadow 0.25s ease;
  }
  
  .cart-item:hover {
    box-shadow: var(--app-shadow-hover, 0 24px 48px -20px rgba(15, 23, 42, 0.18));
    transform: translateY(-2px);
  }
  
  .item-image {
    width: 100px;
    height: 100px;
    border-radius: 8px;
    overflow: hidden;
    flex-shrink: 0;
  }
  
  .item-image .el-image {
    width: 100%;
    height: 100%;
  }
  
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
  
  .item-info {
    flex: 1;
    min-width: 0;
  }
  
  .item-name {
    font-size: 16px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 8px;
  }
  
  .item-desc {
    font-size: 13px;
    color: #909399;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .item-tags {
    display: flex;
    gap: 6px;
  }
  
  .item-price {
    display: flex;
    align-items: baseline;
    flex-shrink: 0;
  }
  
  .price-symbol {
    font-size: 16px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
  }
  
  .price-value {
    font-size: 24px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
  }
  
  .item-quantity {
    flex-shrink: 0;
  }
  
  .stock-info {
    text-align: center;
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
  
  .item-subtotal {
    text-align: center;
    flex-shrink: 0;
  }
  
  .subtotal-label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
  }
  
  .subtotal-value {
    font-size: 20px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
  }
  
  .item-actions {
    flex-shrink: 0;
  }
  
  /* 结算栏 */
  .cart-summary {
    width: 360px;
    flex-shrink: 0;
    position: sticky;
    top: 20px;
  }
  
  .summary-card {
    background: var(--app-surface, #fff);
    border-radius: var(--app-radius, 14px);
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
    overflow: hidden;
    margin-bottom: 20px;
  }
  
  .summary-header {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 20px;
    background: var(--app-gradient, linear-gradient(135deg, #ea580c, #9a3412));
    color: white;
    font-size: 17px;
    font-weight: 800;
    letter-spacing: -0.02em;
  }
  
  .summary-body {
    padding: 20px;
  }
  
  .summary-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 16px;
    font-size: 15px;
  }
  
  .summary-row .label {
    color: #606266;
  }
  
  .summary-row .value {
    color: #303133;
    font-weight: 500;
  }
  
  .summary-row .value.free {
    color: #67c23a;
  }
  
  .summary-row.total {
    margin-top: 20px;
    font-size: 18px;
  }
  
  .summary-row.total .label {
    font-weight: bold;
  }
  
  .summary-row.total .value {
    color: var(--app-price, #dc2626);
    font-size: 28px;
    font-weight: 800;
  }
  
  .summary-footer {
    padding: 20px;
    background: #f5f7fa;
  }
  
  .checkout-btn {
    width: 100%;
    height: 50px;
    font-size: 16px;
    font-weight: bold;
  }
  
  /* 推荐区域 */
  .recommend-section {
    background: white;
    border-radius: 12px;
    padding: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  }
  
  .recommend-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    font-size: 16px;
    font-weight: bold;
    color: #303133;
  }
  
  .recommend-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .recommend-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
  }
  
  .recommend-item:hover {
    background: #f5f7fa;
  }
  
  .recommend-item .el-image {
    width: 60px;
    height: 60px;
    border-radius: 6px;
    flex-shrink: 0;
  }
  
  .recommend-info {
    flex: 1;
    min-width: 0;
  }
  
  .recommend-name {
    font-size: 14px;
    color: #303133;
    margin-bottom: 4px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .recommend-price {
    font-size: 16px;
    color: var(--app-price, #dc2626);
    font-weight: 800;
  }
  
  .add-icon {
    color: var(--el-color-primary);
    font-size: 20px;
  }
  
  /* 空状态 */
  .empty-cart {
    padding: 100px 20px;
    background: var(--app-surface, #fff);
    border-radius: var(--app-radius, 14px);
    border: 1px solid var(--app-border, rgba(24, 24, 27, 0.08));
    box-shadow: var(--app-shadow, 0 12px 40px -16px rgba(15, 23, 42, 0.12));
  }
  
  .empty-image {
    margin-bottom: 20px;
  }
  
  .empty-desc {
    font-size: 18px;
    color: #606266;
    margin-bottom: 30px;
  }
  
  .empty-desc p {
    margin: 8px 0;
  }
  
  .sub-desc {
    font-size: 14px;
    color: #909399;
  }
  
  /* 订单摘要 */
  .order-summary {
    background: #f5f7fa;
    padding: 20px;
    border-radius: 8px;
  }
  
  .summary-item {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    font-size: 15px;
    color: #606266;
  }
  
  .summary-item .free {
    color: #67c23a;
    font-weight: bold;
  }
  
  .summary-item.total {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 2px dashed #dcdfe6;
    font-size: 18px;
    font-weight: bold;
    color: #303133;
  }
  
  .summary-item.total .price {
    color: #f56c6c;
    font-size: 24px;
  }
  
  /* 响应式 */
  @media (max-width: 992px) {
    .cart-content {
      flex-direction: column;
    }
    
    .cart-summary {
      width: 100%;
      position: static;
    }
    
    .cart-item {
      flex-wrap: wrap;
    }
    
    .item-quantity,
    .item-subtotal {
      width: 100%;
      margin-top: 12px;
    }
  }
  </style>