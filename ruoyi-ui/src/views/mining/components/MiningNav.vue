<template>
  <header class="mining-nav">
    <div class="brand" @click="$router.push('/mining/home')">
      <img
        class="brand-logo"
        src="@/assets/logo/institute-logo-full.png"
        alt="Logo"
      >
    </div>
    <nav class="nav-links">
      <button v-for="item in navItems" :key="item.path" :class="{ active: isActive(item) }" @click="$router.push(item.path)">
        <i :class="item.icon"></i>
        <span>{{ item.label }}</span>
      </button>
    </nav>
  </header>
</template>

<script>
export default {
  name: 'MiningNav',
  data() {
    return {
      navItems: [
        { label: "首页", path: "/mining/home", icon: "el-icon-house" },
        { label: "数据集管理", path: "/mining/dataset", icon: "el-icon-folder-opened" },
        { label: "推理模型管理", path: "/mining/model", icon: "el-icon-cpu" },
        { label: "训练算法管理", path: "/mining/training-algorithm", icon: "el-icon-s-operation" },
        { label: "模型试验场", path: "/mining/model-test", icon: "el-icon-video-play" },
        { label: "智能体集群", path: "/mining/agent", icon: "el-icon-s-grid" }
      ]
    }
  },
  methods: {
    isActive(item) {
      return this.$route.path === item.path || this.$route.path.indexOf(item.path + "/") === 0
    }
  }
}
</script>

<style scoped>
.mining-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 18px;
  padding: 14px 18px;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: rgba(255, 255, 255, .92);
  box-shadow: 0 10px 24px rgba(35, 43, 74, .06);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 230px;
  cursor: pointer;
}

.brand-logo {
  display: block;
  width: 220px;
  height: 52px;
  object-fit: contain;
}

.nav-links {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 8px;
}

.nav-links button {
  height: 36px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 0 13px;
  border: 1px solid transparent;
  border-radius: 8px;
  color: #5f6b7a;
  background: transparent;
  cursor: pointer;
  font-size: 13px;
  transition: all .2s ease;
}

.nav-links button:hover {
  color: #5c7cfa;
  background: #f4f6ff;
}

.nav-links button.active {
  color: #fff;
  background: linear-gradient(135deg, #5c7cfa, #7b61ff);
  box-shadow: 0 8px 18px rgba(92, 124, 250, .22);
}

@media (max-width: 1100px) {
  .mining-nav {
    align-items: flex-start;
    flex-direction: column;
  }

  .nav-links {
    justify-content: flex-start;
  }
}
</style>
