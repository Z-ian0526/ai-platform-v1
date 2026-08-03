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
                    v-for="(route, index) in displayedSidebarRouters"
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
        displayedSidebarRouters() {
            if (this.isMiningSidebarContext()) {
                return this.miningSidebarRouters
            }

            return this.sidebarRouters
        },
        miningSidebarRouters() {
            const routes = [
                {
                    path: '/mining/home',
                    name: 'MiningHome',
                    permissions: ['mining:home:view'],
                    meta: { title: '首页', icon: 'dashboard' }
                },
                {
                    path: '/mining/dataset',
                    name: 'MiningDataset',
                    permissions: ['mining:dataset:list'],
                    meta: { title: '高质量数据集管理', icon: 'table' }
                },
                {
                    path: '/mining/model',
                    name: 'MiningModel',
                    permissions: ['mining:model:list'],
                    meta: { title: '推理模型管理', icon: 'component' }
                },
                {
                    path: '/mining/training-algorithm',
                    name: 'MiningTrainingAlgorithm',
                    permissions: ['mining:training:algorithm:list', 'mining:model:list'],
                    meta: { title: '训练算法管理', icon: 'skill' }
                },
                {
                    path: '/mining/model-test',
                    name: 'MiningModelTest',
                    permissions: ['mining:modelTest:view', 'mining:modelTest:query', 'mining:modelTest:realtime', 'mining:modelTest:batch'],
                    meta: { title: '模型试验场', icon: 'slider' }
                },
                {
                    path: '/mining/agent',
                    name: 'MiningAgent',
                    permissions: ['mining:agent:view'],
                    meta: { title: '智能体集群', icon: 'peoples' }
                },
                {
                    path: '/mining/system',
                    name: 'MiningSystem',
                    permissions: [
                        'mining:system:view',
                        'system:user:list',
                        'system:role:list',
                        'system:menu:list',
                        'system:dept:list',
                        'system:post:list',
                        'system:dict:list',
                        'system:config:list',
                        'system:notice:list',
                        'system:gpu:list',
                        'monitor:operlog:list',
                        'monitor:logininfor:list'
                    ],
                    meta: { title: '系统管理', icon: 'system' }
                }
            ]
            return routes.filter(route => this.canShowMiningRoute(route))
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
        isMiningSidebarContext() {
            const route = this.$route || {}
            const routePath = route.path || ''
            const routeName = route.name || ''
            const matchedRoutes = route.matched || []

            if (routePath.indexOf('/mining') === 0 || routeName.indexOf('Mining') === 0) {
                return true
            }

            if (matchedRoutes.some(item => {
                const matchedPath = item.path || ''
                const matchedName = item.name || ''
                return matchedPath.indexOf('/mining') === 0 || matchedName.indexOf('Mining') === 0
            })) {
                return true
            }

            return (this.sidebarRouters || []).some(item => this.isMiningSidebarRoute(item))
        },
        isMiningSidebarRoute(route) {
            if (!route) {
                return false
            }
            if (route.hidden === true) {
                return false
            }

            const routePath = route.path || ''
            const routeName = route.name || ''
            const routeTitle = route.meta && route.meta.title ? route.meta.title : ''
            const miningChildPaths = ['home', 'dataset', 'model', 'model-test', 'agent']
            const miningChildTitles = ['高质量数据集管理', '数据集管理', '推理模型管理', '模型试验场', '智能体集群']

            if (routePath.indexOf('/mining') === 0 || routeName.indexOf('Mining') === 0) {
                return true
            }

            if (miningChildPaths.indexOf(routePath) !== -1) {
                return true
            }

            if (miningChildTitles.indexOf(routeTitle) !== -1) {
                return true
            }

            return (route.children || []).some(child => this.isMiningSidebarRoute(child))
        },
        canShowMiningRoute(route) {
            const permissions = route.permissions || []
            const userPermissions = this.$store.getters && this.$store.getters.permissions ? this.$store.getters.permissions : []

            if (!permissions.length) {
                return true
            }

            if (userPermissions.indexOf('*:*:*') !== -1) {
                return true
            }

            return permissions.some(permission => userPermissions.indexOf(permission) !== -1)
        },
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
