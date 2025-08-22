<template>
  <div class="dashboard">
    <h2>大屏数据展示</h2>
    <div class="chart-wrapper">
      <RoseChart />
    </div>
  </div>
</template>

<script setup>
import RoseChart from '../components/RoseChart.vue';
</script>

<style scoped>
.dashboard {
  padding: 20px;
  height: 100%;
  box-sizing: border-box;
}

.dashboard h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.chart-wrapper {
  height: calc(100% - 60px);
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  box-sizing: border-box;
}
</style>