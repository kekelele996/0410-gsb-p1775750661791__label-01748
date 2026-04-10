<template>
  <div class="page-container">
    <el-row :gutter="24" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card" style="--accent: #409EFF">
          <div class="stat-icon"><el-icon size="32"><Goods /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.productCount || 0 }}</div>
            <div class="stat-label">商品总数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="--accent: #67C23A">
          <div class="stat-icon"><el-icon size="32"><Box /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalStock || 0 }}</div>
            <div class="stat-label">库存总量</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="--accent: #E6A23C">
          <div class="stat-icon"><el-icon size="32"><Download /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayIn || 0 }}</div>
            <div class="stat-label">今日入库</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card" style="--accent: #F56C6C">
          <div class="stat-icon"><el-icon size="32"><Warning /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.warningCount || 0 }}</div>
            <div class="stat-label">库存预警</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="24">
      <el-col :span="12">
        <div class="data-card">
          <div class="card-header">
            <span>最近入库</span>
            <el-button text type="primary" @click="$router.push('/stock-in')">查看更多</el-button>
          </div>
          <el-table :data="stats.recentIn" stripe>
            <el-table-column prop="orderNo" label="单号" width="180" />
            <el-table-column prop="productName" label="商品" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="createTime" label="时间" width="160" />
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="data-card">
          <div class="card-header">
            <span>最近出库</span>
            <el-button text type="primary" @click="$router.push('/stock-out')">查看更多</el-button>
          </div>
          <el-table :data="stats.recentOut" stripe>
            <el-table-column prop="orderNo" label="单号" width="180" />
            <el-table-column prop="productName" label="商品" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="createTime" label="时间" width="160" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { dashboardApi } from '../api'

const stats = ref({})

const loadStats = async () => {
  const res = await dashboardApi.getStats()
  stats.value = res.data
}

onMounted(loadStats)
</script>

<style lang="scss" scoped>
.stat-cards {
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: var(--radius);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: var(--shadow);
  
  .stat-icon {
    width: 64px;
    height: 64px;
    border-radius: 12px;
    background: color-mix(in srgb, var(--accent) 15%, transparent);
    color: var(--accent);
    display: flex;
    align-items: center;
    justify-content: center;
  }
  
  .stat-value {
    font-size: 28px;
    font-weight: 600;
    color: var(--text-primary);
  }
  
  .stat-label {
    color: var(--text-secondary);
    margin-top: 4px;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-weight: 600;
  font-size: 16px;
}
</style>
