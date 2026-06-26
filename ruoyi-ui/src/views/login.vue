<template>
  <div class="login-container">
    <div class="login-wrapper">
      <div class="brand-panel">
        <div class="brand-glow"></div>
        <div class="brand-content">
          <div class="brand-logo">
            <img src="@/assets/logo/logo.png" alt="logo" />
          </div>
          <h1 class="brand-title">{{ title }}</h1>
          <p class="brand-desc">面向复杂山区矿产开采全生命周期监管，统一管理矿产数据集、模型包与场景应用。</p>
          <div class="brand-features">
            <div class="feature-item">
              <div class="feature-icon prospecting"><svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M8 15V2"/><path d="M3 6l5-4 5 4"/><line x1="5" y1="10" x2="11" y2="10"/><line x1="5" y1="13" x2="11" y2="13"/></svg></div>
              <span>AI 矿产勘探</span>
            </div>
            <div class="feature-item">
              <div class="feature-icon monitor"><svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="8" cy="8" r="6"/><circle cx="8" cy="8" r="2"/><line x1="8" y1="2" x2="8" y2="5"/><line x1="8" y1="11" x2="8" y2="14"/></svg></div>
              <span>采矿智能监测</span>
            </div>
            <div class="feature-item">
              <div class="feature-icon warning"><svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M8 1l7 13H1z"/><line x1="8" y1="6" x2="8" y2="9"/><circle cx="8" cy="12" r=".5" fill="currentColor" stroke="none"/></svg></div>
              <span>页岩气预警</span>
            </div>
          </div>
        </div>
      </div>
      <div class="login-panel">
        <div class="login-card">
          <h2 class="login-title">账号登录</h2>
          <p class="login-subtitle">请输入您的账号密码登录平台</p>
          <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" type="text" auto-complete="off" placeholder="请输入账号" size="medium">
                <svg-icon slot="prefix" icon-class="user" class="input-icon" />
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" auto-complete="off" placeholder="请输入密码" size="medium" @keyup.enter.native="handleLogin">
                <svg-icon slot="prefix" icon-class="password" class="input-icon" />
              </el-input>
            </el-form-item>
            <el-form-item prop="code" v-if="captchaEnabled">
              <div class="captcha-row">
                <el-input
                  v-model="loginForm.code"
                  auto-complete="off"
                  placeholder="验证码"
                  size="medium"
                  class="captcha-input"
                  @keyup.enter.native="handleLogin"
                >
                  <svg-icon slot="prefix" icon-class="validCode" class="input-icon" />
                </el-input>
                <div class="captcha-img" @click="getCode">
                  <img :src="codeUrl" />
                </div>
              </div>
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="loginForm.rememberMe">记住密码</el-checkbox>
            </el-form-item>
            <el-form-item>
              <el-button :loading="loading" size="medium" type="primary" class="login-btn" @click.native.prevent="handleLogin">
                <span v-if="!loading">登 录</span>
                <span v-else>登 录 中...</span>
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    <div class="login-footer"><span>{{ footerContent }}</span></div>
  </div>
</template>
<script>
import { getCodeImg } from "@/api/login"
import Cookies from "js-cookie"
import { encrypt, decrypt } from '@/utils/jsencrypt'
import defaultSettings from '@/settings'

export default {
  name: "Login",
  data() {
    return {
      title: process.env.VUE_APP_TITLE,
      footerContent: defaultSettings.footerContent,
      codeUrl: "",
      loginForm: {
        username: "admin",
        password: "admin123",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [
          { required: true, trigger: "blur", message: "请输入您的账号" }
        ],
        password: [
          { required: true, trigger: "blur", message: "请输入您的密码" }
        ],
        code: [{ required: true, trigger: "change", message: "请输入验证码" }]
      },
      loading: false,
      captchaEnabled: false,
      register: false,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  created() {
    this.getCode()
    this.getCookie()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? false : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img
          this.loginForm.uuid = res.uuid
        }
      }).catch(() => {})
    },
    getCookie() {
      const username = Cookies.get("username")
      const password = Cookies.get("password")
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        username: username === undefined ? this.loginForm.username : username,
        password: password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 })
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 })
            Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 })
          } else {
            Cookies.remove("username")
            Cookies.remove("password")
            Cookies.remove('rememberMe')
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            this.$router.push({ path: this.redirect || "/" }).catch(()=>{})
          }).catch(() => {
            this.loading = false
            if (this.captchaEnabled) {
              this.getCode()
            }
          })
        }
      })
    }
  }
}
</script>
<style rel="stylesheet/scss" lang="scss" scoped>

.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  min-height: 100vh;
  background: #f3f5f7;
}

.login-wrapper {
  display: flex;
  width: 920px;
  min-height: 540px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 16px 48px rgba(31, 42, 68, .1);
}

.brand-panel {
  position: relative;
  flex: 0 0 46%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 60px 48px;
  background:
    radial-gradient(ellipse at 30% 20%, rgba(23, 107, 102, .14), transparent 55%),
    radial-gradient(ellipse at 80% 70%, rgba(101, 84, 232, .06), transparent 50%),
    linear-gradient(135deg, #ecf5f2 0%, #f3f7f5 40%, #f1f3f9 100%);
  overflow: hidden;
}

.brand-glow {
  position: absolute;
  top: -120px;
  right: -80px;
  width: 340px;
  height: 340px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(23, 107, 102, .08), transparent 70%);
  pointer-events: none;
}

.brand-content {
  position: relative;
  z-index: 1;
  max-width: 380px;
  text-align: center;
}

.brand-logo {
  margin-bottom: 28px;
}
.brand-logo img {
  height: 48px;
}

.brand-title {
  margin: 0 0 14px;
  color: #1f2a44;
  font-size: 21px;
  font-weight: 700;
  letter-spacing: 1px;
}

.brand-desc {
  margin: 0 0 32px;
  color: #667085;
  font-size: 13px;
  line-height: 1.8;
}

.brand-features {
  display: flex;
  justify-content: center;
  gap: 28px;
}

.feature-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}
.feature-item span {
  color: #667085;
  font-size: 13px;
  white-space: nowrap;
}

.feature-icon {
  width: 46px;
  height: 46px;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.feature-icon svg {
  width: 20px;
  height: 20px;
}
.feature-icon.prospecting {
  background: linear-gradient(135deg, #176b66, #289489);
}
.feature-icon.monitor {
  background: linear-gradient(135deg, #4a5e7a, #667ea0);
}
.feature-icon.warning {
  background: linear-gradient(135deg, #8b5a4a, #a8735c);
}

.login-panel {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #fff;
}

.login-card {
  width: 360px;
  padding: 48px 36px 40px;
}

.login-title {
  margin: 0 0 6px;
  color: #1f2a44;
  font-size: 22px;
  font-weight: 700;
}

.login-subtitle {
  margin: 0 0 30px;
  color: #98a2b3;
  font-size: 13px;
}

.login-form .el-input ::v-deep .el-input__inner {
  height: 44px;
  padding-left: 38px;
  border-radius: 8px;
  border-color: #dde2df;
  background: #f9fafb;
  font-size: 14px;
}
.login-form .el-input ::v-deep .el-input__inner:focus {
  border-color: #176b66;
  box-shadow: 0 0 0 3px rgba(23, 107, 102, .08);
}
.login-form .el-input ::v-deep .el-input__prefix {
  left: 12px;
  line-height: 44px;
}
.login-form .el-input ::v-deep .el-input__prefix .input-icon {
  width: 16px;
  height: 16px;
  color: #98a2b3;
}
.login-form ::v-deep .el-form-item {
  margin-bottom: 20px;
}
.login-form ::v-deep .el-checkbox__label {
  color: #667085;
  font-size: 13px;
}
.login-form ::v-deep .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #176b66;
  border-color: #176b66;
}
.login-form ::v-deep .el-checkbox__input.is-checked + .el-checkbox__label {
  color: #176b66;
}

.login-btn {
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #176b66, #1a857f);
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 2px;
  transition: transform .15s ease, box-shadow .15s ease;
}
.login-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(23, 107, 102, .28);
  background: linear-gradient(135deg, #1a7f79, #1d948c);
}
.login-btn:active {
  transform: translateY(0);
}
.login-btn ::v-deep span {
  letter-spacing: 2px;
}

.captcha-row {
  display: flex;
  gap: 0;
}

.captcha-input {
  flex: 1;
}

.captcha-img {
  width: 110px;
  height: 44px;
  flex-shrink: 0;
  margin-left: 10px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid #dde2df;
  transition: border-color .2s;
}
.captcha-img:hover {
  border-color: #176b66;
}
.captcha-img img {
  width: 100%;
  height: 100%;
  display: block;
}

.login-footer {
  position: fixed;
  bottom: 20px;
  width: 100%;
  text-align: center;
  color: #98a2b3;
  font-size: 12px;
  letter-spacing: .5px;
}

@media (max-width: 960px) {
  .login-wrapper {
    width: 92%;
    flex-direction: column;
    min-height: auto;
  }

  .brand-panel {
    flex: 0 0 auto;
    padding: 40px 28px 32px;
  }

  .brand-content {
    max-width: 360px;
  }

  .brand-title {
    font-size: 18px;
  }

  .brand-desc {
    font-size: 13px;
    margin-bottom: 24px;
  }

  .brand-features {
    gap: 20px;
  }

  .feature-icon {
    width: 40px;
    height: 40px;
    border-radius: 10px;
  }
  .feature-icon svg {
    width: 18px;
    height: 18px;
  }

  .feature-item span {
    font-size: 12px;
  }

  .login-panel {
    padding: 10px 0;
  }

  .login-card {
    width: 100%;
    max-width: 400px;
    padding: 28px 28px 32px;
  }
}
</style>
