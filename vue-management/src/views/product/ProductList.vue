<template>
  <div>
    <el-card>
      <div style="margin-bottom: 20px;">
        <el-button type="primary" @click="openAddDialog">添加商品</el-button>
      </div>
      <el-table :data="products" style="width: 100%" @row-click="openDetailDialog">
        <el-table-column prop="name" label="商品名称"></el-table-column>
        <el-table-column prop="price" label="价格"></el-table-column>
        <el-table-column prop="stock" label="库存"></el-table-column>
        <el-table-column label="图片">
          <template #default="scope">
            <img :src="'http://localhost:8080' + scope.row.imageUrl" alt="商品图片" style="width: 100px; height: auto;">
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button size="small" @click.stop="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click.stop="deleteProduct(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-size="pageSize"
        layout="total, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="currentProduct" label-width="120px">
        <el-form-item label="商品名称">
          <el-input v-model="currentProduct.name"></el-input>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="currentProduct.price" :precision="2" :step="0.1"></el-input-number>
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="currentProduct.stock" :min="0"></el-input-number>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input type="textarea" v-model="currentProduct.description"></el-input>
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload
            action=""
            :auto-upload="false"
            :on-change="handleFileChange"
            list-type="picture-card"
          >
            <i class="el-icon-plus"></i>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">提交</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="商品详情" width="60%">
      <div v-if="selectedProduct" class="product-detail">
        <el-row :gutter="20">
          <el-col :span="10">
            <img :src="'http://localhost:8080' + selectedProduct.imageUrl" alt="商品图片" class="product-image">
          </el-col>
          <el-col :span="14">
            <h2>{{ selectedProduct.name }}</h2>
            <p class="product-description">{{ selectedProduct.description }}</p>
            <div class="product-info">
              <span class="product-price">价格: ¥{{ selectedProduct.price }}</span>
              <span class="product-stock">库存: {{ selectedProduct.stock }}</span>
            </div>
          </el-col>
        </el-row>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { get, postWithFile, putWithFile, del } from '@/api/api';
import { ElMessage, ElMessageBox } from 'element-plus';

const products = ref([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const dialogVisible = ref(false);
const detailDialogVisible = ref(false);
const dialogTitle = ref('');
const isEdit = ref(false);
const currentProduct = ref({});
const selectedProduct = ref(null);
const file = ref(null);

const fetchProducts = async () => {
  const response = await get('/product/list', { current: currentPage.value, size: pageSize.value });
  products.value = response.data.records;
  total.value = response.data.total;
};

const handleCurrentChange = (page) => {
  currentPage.value = page;
  fetchProducts();
};

const openAddDialog = () => {
  dialogTitle.value = '添加商品';
  isEdit.value = false;
  currentProduct.value = { name: '', price: 0, stock: 0, description: '' };
  file.value = null;
  dialogVisible.value = true;
};

const openEditDialog = (product) => {
  dialogTitle.value = '编辑商品';
  isEdit.value = true;
  currentProduct.value = { ...product };
  file.value = null;
  dialogVisible.value = true;
};

const openDetailDialog = (product) => {
  selectedProduct.value = product;
  detailDialogVisible.value = true;
};

const handleFileChange = (uploadFile) => {
  file.value = uploadFile.raw;
};

const submitForm = async () => {
  const formData = new FormData();
  formData.append('name', currentProduct.value.name);
  formData.append('price', currentProduct.value.price);
  formData.append('stock', currentProduct.value.stock);
  formData.append('description', currentProduct.value.description);
  if (file.value) {
    formData.append('file', file.value);
  }

  try {
    if (isEdit.value) {
      formData.append('id', currentProduct.value.id);
      await putWithFile('/product/update', formData);
      ElMessage.success('商品更新成功');
    } else {
      if (!file.value) {
        ElMessage.error('请上传商品图片');
        return;
      }
      await postWithFile('/product/add', formData);
      ElMessage.success('商品添加成功');
    }
    dialogVisible.value = false;
    fetchProducts();
  } catch (error) {
    ElMessage.error(isEdit.value ? '商品更新失败' : '商品添加失败');
  }
};

const deleteProduct = (id) => {
  ElMessageBox.confirm('确定要删除这个商品吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      await del(`/product/delete/${id}`);
      ElMessage.success('商品删除成功');
      fetchProducts();
    } catch (error) {
      ElMessage.error('商品删除失败');
    }
  });
};

onMounted(() => {
  fetchProducts();
});
</script>

<style scoped>
.el-card {
  margin: 20px;
}
.el-pagination {
  margin-top: 20px;
}

.product-detail .product-image {
  width: 100%;
  height: auto;
  border-radius: 8px;
}

.product-detail h2 {
  font-size: 24px;
  margin-bottom: 10px;
}

.product-detail .product-description {
  color: #666;
  margin-bottom: 20px;
}

.product-detail .product-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-detail .product-price {
  font-size: 20px;
  color: #ff4d4f;
  font-weight: bold;
}

.product-detail .product-stock {
  font-size: 16px;
  color: #333;
}
</style>