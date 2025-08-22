<template>
  <div class="container">
    <el-row class="tac">
      <el-col :span="24">
        <el-menu
            active-text-color="#ffd04b"
            background-color="#545c64"
            class="el-menu-vertical-demo"
            :default-active="currentRouter"
            text-color="#fff"
            @open="handleOpen"
            @close="handleClose"
            @select="handleSelect"
            router
        >
          <el-sub-menu index="1">
            <template #title>
              <el-icon>
                <HomeFilled/>
              </el-icon>
              <span>首页</span>
            </template>
            <el-menu-item index="/home">大屏数据</el-menu-item>

            <el-sub-menu index="1-4">
              <template #title>item four</template>
              <el-menu-item index="1-4-1">item one</el-menu-item>
            </el-sub-menu>
          </el-sub-menu>


          <el-sub-menu index="2">
            <template #title>
              <el-icon>
                <location/>
              </el-icon>
              <span>商品管理</span>
            </template>
            <el-menu-item index="/productList">商品列表</el-menu-item>
            <el-menu-item index="2-3">商品分类</el-menu-item>
            <el-menu-item index="2-4">商品类型</el-menu-item>
            <el-menu-item index="2-5">品牌管理</el-menu-item>
          </el-sub-menu>


          <el-sub-menu index="3">
            <template #title>
              <el-icon>
                <UserFilled/>
              </el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/userList">用户列表</el-menu-item>
            <el-menu-item index="/employeeList">员工管理</el-menu-item>
            <el-menu-item index="/departmentList">部门管理</el-menu-item>
          </el-sub-menu>


        </el-menu>

      </el-col>
    </el-row>
  </div>
</template>

<style>

.el-menu {
  border-right: 0;
}

</style>

<script lang="ts" setup>
import {ref} from 'vue';
import {useRouter} from 'vue-router';

const router = useRouter();
const handleOpen = (key: string, keyPath: string[]) => {

}
const handleClose = (key: string, keyPath: string[]) => {

}

const handleSelect = (index) => {
  router.push(index);
}


const currentRouter = ref("");
</script>