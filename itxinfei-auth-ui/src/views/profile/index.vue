<template>
  <div class="app-container">
    <div v-if="user">
      <el-row :gutter="20">
        <el-col :span="8" :xs="24">
          <user-card :user="user" />
        </el-col>
        <el-col :span="16" :xs="24">
          <el-card>
            <el-tabs v-model="activeTab">
              <el-tab-pane :label="$t('common.timeline')" name="timeline">
                <timeline :user="user" />
              </el-tab-pane>
              <el-tab-pane :label="$t('common.account')" name="account">
                <account :user="user" />
              </el-tab-pane>
              <el-tab-pane :label="$t('common.password')" name="password">
                <password :user="user" />
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-auth
 * 描述：个人中心页（迁移自 Vue 2 profile；vuex account.user 迁 Pinia）
 */
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import UserCard from './components/UserCard.vue'
import Password from './components/Password.vue'
import Timeline from './components/Timeline.vue'
import Account from './components/Account.vue'
import { useUserStore } from '@/store/modules/account'

const { t } = useI18n()
const userStore = useUserStore()

const activeTab = ref('timeline')
const user = computed(() => userStore.user)
</script>

<style lang="scss" scoped>
.el-card.is-always-shadow {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.el-card {
  border: none;
  border-radius: 0;
}
</style>
