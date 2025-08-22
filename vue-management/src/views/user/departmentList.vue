<template>
  <div style="padding: 20px;">
    <h2 style="margin-bottom: 20px;">部门信息管理</h2>
    
    <!-- 搜索和新增按钮 -->
    <div style="margin-bottom: 20px; display: flex; justify-content: space-between;">
      <div>
        <el-input
          v-model="searchForm.name"
          placeholder="请输入部门名称"
          style="width: 200px; margin-right: 10px;"
          clearable
        />
        <el-button type="primary" @click="searchDepartments">搜索</el-button>
      </div>
      <el-button type="success" @click="showAddDialog">新增部门</el-button>
    </div>

    <!-- 部门列表表格 -->
    <el-table :data="departmentList" border style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="部门名称" width="200"></el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column label="操作" fixed="right" width="200">
        <template #default="scope">
          <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteDepartment(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.currentPage"
      v-model:page-size="pagination.pageSize"
      :page-sizes="[10, 20, 50, 100]"
      :total="pagination.total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      style="margin-top: 20px; justify-content: center;"
    />

    <!-- 新增/编辑部门对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form :model="departmentForm" :rules="formRules" ref="departmentFormRef" label-width="100px">
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="departmentForm.name" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="departmentForm.description" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitDepartment">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { get, post, put, del } from '../../api/api.js'
import { ElNotification, ElMessageBox } from 'element-plus'

// 数据相关
const loading = ref(false)
const departmentList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

// 表单相关
const departmentFormRef = ref()
const departmentForm = reactive({
  id: undefined,
  name: '',
  description: ''
})

// 搜索表单
const searchForm = reactive({
  name: ''
})

// 分页相关
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入部门名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入描述', trigger: 'blur' }
  ]
}

// 获取部门列表
const getDepartmentList = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.currentPage,
      size: pagination.pageSize,
      name: searchForm.name
    }
    
    const data = await get('/department/list', params)
    if (data.code === 200) {
      departmentList.value = data.data.records
      pagination.total = data.data.total
    } else {
      ElNotification({
        title: 'Error',
        message: data.message || '获取部门列表失败',
        type: 'error'
      })
    }
  } catch (error) {
    ElNotification({
      title: 'Error',
      message: '获取部门列表失败: ' + error.message,
      type: 'error'
    })
  } finally {
    loading.value = false
  }
}

// 搜索部门
const searchDepartments = () => {
  pagination.currentPage = 1
  getDepartmentList()
}

// 显示新增对话框
const showAddDialog = () => {
  dialogTitle.value = '新增部门'
  isEdit.value = false
  dialogVisible.value = true
  // 重置表单
  Object.assign(departmentForm, {
    id: undefined,
    name: '',
    description: ''
  })
}

// 显示编辑对话框
const showEditDialog = (department) => {
  dialogTitle.value = '编辑部门'
  isEdit.value = true
  dialogVisible.value = true
  // 填充表单数据
  Object.assign(departmentForm, department)
}

// 提交部门信息
const submitDepartment = () => {
  departmentFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      let data
      if (isEdit.value) {
        // 编辑部门
        data = await put('/department/update', departmentForm)
      } else {
        // 新增部门
        data = await post('/department/add', departmentForm)
      }
      
      if (data.code === 200) {
        ElNotification({
          title: 'Success',
          message: data.message || (isEdit.value ? '编辑成功' : '新增成功'),
          type: 'success'
        })
        dialogVisible.value = false
        getDepartmentList()
      } else {
        ElNotification({
          title: 'Error',
          message: data.message || (isEdit.value ? '编辑失败' : '新增失败'),
          type: 'error'
        })
      }
    } catch (error) {
      ElNotification({
        title: 'Error',
        message: (isEdit.value ? '编辑失败' : '新增失败') + ': ' + error.message,
        type: 'error'
      })
    }
  })
}

// 删除部门
const deleteDepartment = (department) => {
  ElMessageBox.confirm(
    `确定要删除部门 ${department.name} 吗？`,
    '确认删除',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const data = await del(`/department/delete/${department.id}`)
      if (data.code === 200) {
        ElNotification({
          title: 'Success',
          message: data.message || '删除成功',
          type: 'success'
        })
        getDepartmentList()
      } else {
        ElNotification({
          title: 'Error',
          message: data.message || '删除失败',
          type: 'error'
        })
      }
    } catch (error) {
      ElNotification({
        title: 'Error',
        message: '删除失败: ' + error.message,
        type: 'error'
      })
    }
  }).catch(() => {
    // 取消删除
  })
}

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.pageSize = val
  getDepartmentList()
}

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.currentPage = val
  getDepartmentList()
}

// 关闭对话框时的处理
const handleDialogClose = () => {
  departmentFormRef.value.resetFields()
}

// 初始化数据
onMounted(() => {
  getDepartmentList()
})
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}
</style>