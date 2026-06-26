<template>
  <div v-if="!item.hidden && !isBlockedMenu(item)">
    <template v-if="hasOneShowingChild(item.children, item) && (!onlyOneChild.children || onlyOneChild.noShowingChildren) && !item.alwaysShow">
      <app-link
        v-if="onlyOneChild.meta && !isBlockedMenu(onlyOneChild)"
        :to="resolvePath(onlyOneChild.path, onlyOneChild.query)"
      >
        <el-menu-item
          :index="resolvePath(onlyOneChild.path)"
          :class="{ 'submenu-title-noDropdown': !isNest }"
        >
          <item
            :icon="onlyOneChild.meta.icon || (item.meta && item.meta.icon)"
            :title="onlyOneChild.meta.title"
          />
        </el-menu-item>
      </app-link>
    </template>

    <el-submenu
      v-else
      ref="subMenu"
      :index="resolvePath(item.path)"
      popper-append-to-body
    >
      <template slot="title">
        <item
          v-if="item.meta"
          :icon="item.meta && item.meta.icon"
          :title="item.meta.title"
        />
      </template>

      <sidebar-item
        v-for="(child, index) in visibleChildren(item.children)"
        :key="child.path + index"
        :is-nest="true"
        :item="child"
        :base-path="resolvePath(child.path)"
        class="nest-menu"
      />
    </el-submenu>
  </div>
</template>

<script>
import path from 'path'
import { isExternal } from '@/utils/validate'
import Item from './Item'
import AppLink from './Link'
import FixiOSBug from './FixiOSBug'

export default {
  name: 'SidebarItem',
  components: { Item, AppLink },
  mixins: [FixiOSBug],
  props: {
    item: {
      type: Object,
      required: true
    },
    isNest: {
      type: Boolean,
      default: false
    },
    basePath: {
      type: String,
      default: ''
    }
  },
  data() {
    this.onlyOneChild = null
    return {}
  },
  methods: {
    /**
     * 前端侧边栏黑名单
     * 用来屏蔽不想在左侧菜单显示的若依/任务中心入口。
     */
    isBlockedMenu(route) {
      if (!route) {
        return false
      }

      const title = route.meta && route.meta.title ? route.meta.title : ''
      const routePath = route.path || ''
      const component = route.component || ''
      const name = route.name || ''

      const blockedTitles = [
        '任务中心'
      ]

      const blockedPaths = [
        '/task',
        'task',
        '/mining/task',
        'mining/task'
      ]

      const blockedNames = [
        'TaskCenter',
        'MiningTask',
        'Task'
      ]

      const blockedComponents = [
        'mining/task',
        'task/index'
      ]

      if (blockedTitles.includes(title)) {
        return true
      }

      if (blockedNames.includes(name)) {
        return true
      }

      if (blockedPaths.some(keyword => routePath === keyword || routePath.indexOf(keyword) !== -1)) {
        return true
      }

      if (typeof component === 'string' && blockedComponents.some(keyword => component.indexOf(keyword) !== -1)) {
        return true
      }

      return false
    },

    visibleChildren(children = []) {
      if (!children) {
        return []
      }

      return children.filter(child => {
        return !child.hidden && !this.isBlockedMenu(child)
      })
    },

    hasOneShowingChild(children = [], parent) {
      if (!children) {
        children = []
      }

      const showingChildren = children.filter(item => {
        if (item.hidden || this.isBlockedMenu(item)) {
          return false
        }

        this.onlyOneChild = item
        return true
      })

      if (showingChildren.length === 1) {
        return true
      }

      if (showingChildren.length === 0) {
        this.onlyOneChild = { ...parent, path: '', noShowingChildren: true }
        return true
      }

      return false
    },

    resolvePath(routePath, routeQuery) {
      if (isExternal(routePath)) {
        return routePath
      }

      if (isExternal(this.basePath)) {
        return this.basePath
      }

      if (routeQuery) {
        const query = JSON.parse(routeQuery)
        return {
          path: path.resolve(this.basePath, routePath),
          query: query
        }
      }

      return path.resolve(this.basePath, routePath)
    }
  }
}
</script>
