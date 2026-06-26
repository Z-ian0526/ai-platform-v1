<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header">
        <span>Harbor配置</span>
      </div>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px" size="small">
        <el-form-item label="Registry URL" prop="registryUrl">
          <el-input v-model="form.registryUrl" placeholder="harbor.example.com" />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="Harbor用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="Harbor密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin">登录Harbor</el-button>
        </el-form-item>
      </el-form>
      <el-alert
        v-if="result"
        :title="result"
        :type="success ? 'success' : 'error'"
        show-icon
        :closable="false"
      />
    </el-card>
  </div>
</template>

<script>
import { loginHarbor } from '@/api/mining/harbor'

export default {
  name: 'MiningHarbor',
  data() {
    return {
      loading: false,
      success: false,
      result: '',
      form: {
        registryUrl: 'harbor.example.com',
        username: '',
        password: ''
      },
      rules: {
        registryUrl: [{ required: true, message: '请输入Registry URL', trigger: 'blur' }],
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  methods: {
    handleLogin() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.loading = true
        this.result = ''
        loginHarbor(this.form).then(res => {
          if (res.code && res.code !== 200) {
            this.success = false
            this.result = res.msg || 'LOGIN_FAILED'
            this.$modal.msgError(this.result)
            return
          }
          this.success = true
          this.result = res.msg || 'HARBOR_AUTH_SUCCESS'
          this.$modal.msgSuccess(this.result)
        }).catch(error => {
          this.success = false
          this.result = (error && error.message) || 'LOGIN_FAILED'
          this.$modal.msgError(this.result)
        }).finally(() => {
          this.loading = false
        })
      })
    }
  }
}
</script>
