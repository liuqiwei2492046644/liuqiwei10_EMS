<template>
  <div ref="chartContainer" class="chart-container"></div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import * as echarts from 'echarts';

const chartContainer = ref(null);
let myChart = null;

// 提供的数据数组
const arr = ref([
  { id: 1, label: 'rose 1', count: 40, color: '#FF6B6B' },
  { id: 2, label: 'rose 2', count: 38, color: '#FFD93D' },
  { id: 3, label: 'rose 3', count: 32, color: '#6BCB77' },
  { id: 4, label: 'rose 4', count: 30, color: '#4D96FF' },
  { id: 5, label: 'rose 5', count: 28, color: '#B983FF' },
  { id: 6, label: 'rose 6', count: 26, color: '#FF9F1C' },
  { id: 7, label: 'rose 7', count: 22, color: '#8338EC' },
  { id: 8, label: 'rose 8', count: 18, color: '#3A86FF' }
]);

const initChart = () => {
  if (chartContainer.value) {
    // 销毁之前的实例（如果存在）
    if (myChart) {
      myChart.dispose();
    }
    
    // 初始化ECharts实例
    myChart = echarts.init(chartContainer.value);
    
    // 处理数据，从arr中提取label和count
    const chartData = arr.value.map(item => ({
      value: item.count,
      name: item.label
    }));
    
    // 配置项
    const option = {
      legend: {
        top: 'bottom'
      },
      toolbox: {
        show: true,
        feature: {
          mark: { show: true },
          dataView: { show: true, readOnly: false },
          restore: { show: true },
          saveAsImage: { show: true }
        }
      },
      series: [
        {
          name: 'Nightingale Chart',
          type: 'pie',
          radius: [50, 250],
          center: ['50%', '50%'],
          roseType: 'area',
          itemStyle: {
            borderRadius: 8
          },
          data: chartData
        }
      ]
    };
    
    // 设置配置项
    myChart.setOption(option);
    
    // 监听窗口大小变化，自适应图表
    window.addEventListener('resize', handleResize);
  }
};

const handleResize = () => {
  if (myChart) {
    myChart.resize();
  }
};

onMounted(() => {
  initChart();
});

onBeforeUnmount(() => {
  if (myChart) {
    myChart.dispose();
  }
  window.removeEventListener('resize', handleResize);
});
</script>

<style scoped>
.chart-container {
  width: 100%;
  height: 100%;
  min-height: 500px;
}
</style>