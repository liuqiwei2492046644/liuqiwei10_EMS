<template>

  <div style="margin-bottom: 10px;">
    <el-input
        v-model="username"
        style="width: 240px"
        placeholder="请输入用户名"
        :prefix-icon="Search"
    />
    <el-button type="danger" @click="search">搜索</el-button>
  </div>

  <el-table v-loading="loading" :data="tableData" style="width: 60%">
    <el-table-column label="用户编号" width="180">
      <template #default="scope">
        <div style="display: flex; align-items: center">
          <span style="margin-left: 10px">{{ scope.row.id }}</span>
        </div>
      </template>
    </el-table-column>
    <el-table-column label="用户名" width="180">
      <template #default="scope">
        <div>{{ scope.row.username }}</div>
      </template>
    </el-table-column>
    <el-table-column label="邮箱" width="180">
      <template #default="scope">
        <div>{{ scope.row.email }}</div>
      </template>
    </el-table-column>
    <el-table-column label="操作">
      <template #default="scope">
        <el-button size="small" @click="handleEdit(scope.$index, scope.row)">
          编辑
        </el-button>
        <el-button
            size="small"
            type="danger"
            @click="handleDelete(scope.$index, scope.row)"
        >
          删除
        </el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-pagination
      v-model:current-page="currentPage"
      :page-size="pageSize"
      layout="prev, pager, next"
      :total="totalNum"
      @current-change="handleCurrentChange"
  />

  <el-dialog
      v-model="dialogVisible"
      title="用户修改"
      width="500"
  >
    <el-form :model="form" label-width="auto" style="max-width: 600px">
      <el-form-item label="用户编号">
        <el-input v-model="form.id" disabled/>
      </el-form-item>

      <el-form-item label="用户名">
        <el-input v-model="form.username"/>
      </el-form-item>

      <el-form-item label="邮箱">
        <el-input v-model="form.email"/>
      </el-form-item>

    </el-form>


    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">
          确认
        </el-button>
      </div>
    </template>
  </el-dialog>


</template>

<script setup>
import {ref, reactive, onMounted} from 'vue'
import {get, post, put, del} from '../../api/api.js'
import {ElNotification, ElMessageBox} from 'element-plus'
import {Search} from '@element-plus/icons-vue'

const loading = ref(true);
const dialogVisible = ref(false);


const currentPage = ref(1);//当前页数，默认为第一页
const pageSize = ref(10);//每页大小

const totalNum = ref(0);//记录总条数(数据库中的总数)

const form = reactive({});
const username = ref("");


const handleCurrentChange = (val) => {//点击角标把当前页数赋值给currentPage
  currentPage.value = val;
  getData();
}


const search = async () => {
  const data = await get("/user/list", {
    current: currentPage.value,
    size: pageSize.value,
    username: username.value
  });
  if (data.code === 200) {
    tableData.value = data.data.records;
    totalNum.value = data.data.total;
  } else {
    ElNotification({
      title: 'Error',
      message: data.message || '搜索用户失败',
      type: 'error',
    });
  }
}

const handleEdit = (index, row) => {
  dialogVisible.value = true;
  Object.assign(form, row);
}


const submit = () => {
  updateUser();
}


//编辑用户
const updateUser = async () => {
  // 这里需要根据实际的后端接口来更新用户信息
  try {
    const data = await put("/user/update", form);
    if (data.code == 200) {
      getData();
      dialogVisible.value = false;
      ElNotification({
        title: 'Success',
        message: data.message,
        type: 'success',
      });
    } else {
      ElNotification({
        title: 'Error',
        message: data.message,
        type: 'error',
      });
    }
  } catch (error) {
    ElNotification({
      title: 'Error',
      message: '更新用户信息失败: ' + error.message,
      type: 'error',
    });
  }
}


const handleDelete = (index, row) => {
  ElMessageBox.confirm(
    `确定要删除用户 ${row.username} 吗？`,
    '确认删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const data = await del(`/user/delete/${row.id}`);
      if (data.code === 200) {
        ElNotification({
          title: 'Success',
          message: data.message || '删除成功',
          type: 'success'
        });
        getData();
      } else {
        ElNotification({
          title: 'Error',
          message: data.message || '删除失败',
          type: 'error'
        });
      }
    } catch (error) {
      ElNotification({
        title: 'Error',
        message: '删除失败: ' + error.message,
        type: 'error'
      });
    }
  }).catch(() => {
    // 取消删除
  });
}

const tableData = ref([]);


const getData = async () => {
  // 修改为后端实际提供的用户列表接口
  const data = await get("/user/list", {
    current: currentPage.value,
    size: pageSize.value,
    username: username.value
  });
  console.log('data===>>', data);
  if (data.code === 200) {
    tableData.value = data.data.records;
    totalNum.value = data.data.total;
  } else {
    ElNotification({
      title: 'Error',
      message: data.message || '获取用户列表失败',
      type: 'error',
    });
  }
  setTimeout(() => {
    loading.value = false;
  }, 300);
}

onMounted(async () => {//获取数据,赋值给tableData
  getData();
})
</script>