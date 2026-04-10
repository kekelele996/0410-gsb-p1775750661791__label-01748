<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索商品名称/编码" style="width: 240px" clearable @clear="loadData" @keyup.enter="loadData">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="loadData">搜索</el-button>
      <el-button type="warning" @click="showWarning = !showWarning">
        <el-icon><Warning /></el-icon>{{ showWarning ? '显示全部' : '库存预警' }}
      </el-button>
    </div>

    <div class="data-card">
      <el-table :data="displayData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="productCode" label="商品编码" min-width="130" />
        <el-table-column prop="productName" label="商品名称" min-width="160" />
        <el-table-column prop="category" label="分类" min-width="100" />
        <el-table-column prop="spec" label="规格" min-width="130" />
        <el-table-column prop="unit" label="单位" min-width="80" />
        <el-table-column prop="quantity" label="库存数量" min-width="100">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.warning }">{{ row.quantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="warningQuantity" label="预警值" min-width="90" />
        <el-table-column prop="location" label="库位" min-width="100" />
        <el-table-column label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.warning ? 'danger' : 'success'">{{ row.warning ? '库存不足' : '正常' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-if="!showWarning"
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { inventoryApi } from '../api'

const loading = ref(false)
const tableData = ref([])
const warningData = ref([])
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const showWarning = ref(false)

const displayData = computed(() => showWarning.value ? warningData.value : tableData.value)

const loadData = async () => {
  loading.value = true
  try {
    const res = await inventoryApi.list({ page: page.value, size: size.value, keyword: keyword.value })
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const loadWarning = async () => {
  const res = await inventoryApi.warning()
  warningData.value = res.data
}

onMounted(() => {
  loadData()
  loadWarning()
})
</script>

<style scoped>
.text-danger {
  color: #F56C6C;
  font-weight: 600;
}
</style>
