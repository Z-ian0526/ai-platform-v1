<template>
  <div
    class="sidebar-logo-container"
    :class="{ collapse: collapse }"
  >
    <router-link class="sidebar-logo-link" to="/">
      <img
        :src="markLogo"
        class="sidebar-logo-image sidebar-logo-mark"
        :class="{ 'is-visible': collapse }"
        alt="重庆地质矿产研究院"
      >
      <img
        :src="fullLogo"
        class="sidebar-logo-image sidebar-logo-full"
        :class="{ 'is-visible': !collapse }"
        alt="重庆地质矿产研究院"
      >
    </router-link>
  </div>
</template>

<script>
import markLogo from '@/assets/logo/institute-logo-mark.png'
import fullLogo from '@/assets/logo/institute-logo-full.png'

export default {
  name: 'SidebarLogo',
  props: {
    collapse: {
      type: Boolean,
      required: true
    }
  },
  data() {
    return {
      markLogo,
      fullLogo
    }
  }
}
</script>
