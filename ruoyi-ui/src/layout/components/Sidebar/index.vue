<template>
    <div
        :class="[
            'sidebar-theme-wrapper',
            {
                'has-logo': showLogo,
                'is-hover-expanded': hoverExpanded && device !== 'mobile'
            },
            settings.sideTheme
        ]"
        :style="{ backgroundColor: settings.sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground }"
        @mouseenter="handleSidebarEnter"
        @mouseleave="handleSidebarLeave"
    >
        <logo v-if="showLogo" :collapse="isCollapse" />
        <el-scrollbar :class="settings.sideTheme" wrap-class="scrollbar-wrapper">
            <el-menu
                :default-active="activeMenu"
                :collapse="isCollapse"
                :background-color="settings.sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground"
                :text-color="settings.sideTheme === 'theme-dark' ? variables.menuColor : variables.menuLightColor"
                :unique-opened="true"
                :active-text-color="settings.theme"
                :collapse-transition="false"
                mode="vertical"
            >
                <sidebar-item
                    v-for="(route, index) in sidebarRouters"
                    :key="route.path  + index"
                    :item="route"
                    :base-path="route.path"
                />
            </el-menu>
        </el-scrollbar>
    </div>
</template>

<script>
import { mapGetters, mapState } from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"
import variables from "@/assets/styles/variables.scss"

export default {
    components: { SidebarItem, Logo },
    data() {
        return {
            hoverExpanded: false,
            collapseTimer: null
        }
    },
    computed: {
        ...mapState(["settings"]),
        ...mapGetters(["sidebarRouters", "sidebar"]),
        activeMenu() {
            const route = this.$route
            const { meta, path } = route
            // if set path, the sidebar will highlight the path you set
            if (meta.activeMenu) {
                return meta.activeMenu
            }
            return path
        },
        showLogo() {
            return this.$store.state.settings.sidebarLogo
        },
        variables() {
            return variables
        },
        device() {
            return this.$store.state.app.device
        },
        isCollapse() {
            // 方案二：移动端（缩放触发的也算）侧边栏始终为紧凑胶囊模式（64px）
            // 显示 mark 图标而非完整 logo，菜单仅显示图标
            if (this.device === "mobile") {
                return true
            }
            return !this.hoverExpanded
        }
    },
    beforeDestroy() {
        this.clearCollapseTimer()
    },
    methods: {
        clearCollapseTimer() {
            if (this.collapseTimer) {
                clearTimeout(this.collapseTimer)
                this.collapseTimer = null
            }
        },
        handleSidebarEnter() {
            if (this.device === "mobile") {
                return
            }
            this.clearCollapseTimer()
            this.hoverExpanded = true
        },
        handleSidebarLeave() {
            if (this.device === "mobile") {
                return
            }
            this.clearCollapseTimer()
            this.collapseTimer = setTimeout(() => {
                this.hoverExpanded = false
                this.collapseTimer = null
            }, 120)
        }
    }
}
</script>
