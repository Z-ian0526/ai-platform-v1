<template>
  <div id="app">
    <router-view />
    <theme-picker />
  </div>
</template>

<script>
import ThemePicker from "@/components/ThemePicker"
import { mapState } from "vuex"

export default {
  name: "App",
  components: { ThemePicker },
  computed: {
    ...mapState({
      appearanceMode: state => state.settings.appearanceMode
    })
  },
  watch: {
    appearanceMode: {
      handler(mode) {
        this.applyAppearanceMode(mode)
      },
      immediate: true
    }
  },
  methods: {
    applyAppearanceMode(mode) {
      const isNightMode = mode === 'night'
      document.documentElement.setAttribute('data-theme', isNightMode ? 'dark' : 'light')
      document.documentElement.style.colorScheme = isNightMode ? 'dark' : 'light'
    }
  }
}
</script>
<style scoped>
#app .theme-picker {
  display: none;
}
</style>
