import auth from '@/plugins/auth'
import router, { constantRoutes, dynamicRoutes } from '@/router'
import { getRouters } from '@/api/menu'
import Layout from '@/layout/index'
import ParentView from '@/components/ParentView'
import InnerLink from '@/layout/components/InnerLink'

const permission = {
  state: {
    routes: [],
    addRoutes: [],
    defaultRoutes: [],
    topbarRouters: [],
    sidebarRouters: []
  },
  mutations: {
    SET_ROUTES: (state, routes) => {
      state.addRoutes = routes
      state.routes = constantRoutes.concat(routes)
    },
    SET_DEFAULT_ROUTES: (state, routes) => {
      state.defaultRoutes = constantRoutes.concat(routes)
    },
    SET_TOPBAR_ROUTES: (state, routes) => {
      state.topbarRouters = routes
    },
    SET_SIDEBAR_ROUTERS: (state, routes) => {
      state.sidebarRouters = routes
    }
  },
  actions: {
    GenerateRoutes({ commit }) {
      return new Promise(resolve => {
        getRouters().then(res => {
          const rawRoutes = res.data || []

          const sdata = JSON.parse(JSON.stringify(rawRoutes))
          const rdata = JSON.parse(JSON.stringify(rawRoutes))

          const sidebarRoutes = filterBlockedRoutes(filterAsyncRouter(sdata))
          const rewriteRoutes = filterBlockedRoutes(filterAsyncRouter(rdata, false, true))
          const asyncRoutes = filterDynamicRoutes(dynamicRoutes)

          rewriteRoutes.push({
            path: '*',
            redirect: '/404',
            hidden: true
          })

          router.addRoutes(asyncRoutes)

          commit('SET_ROUTES', rewriteRoutes)
          commit('SET_SIDEBAR_ROUTERS', filterBlockedRoutes(constantRoutes.concat(sidebarRoutes)))
          commit('SET_DEFAULT_ROUTES', sidebarRoutes)
          commit('SET_TOPBAR_ROUTES', sidebarRoutes)

          resolve(rewriteRoutes)
        })
      })
    }
  }
}

/**
 * 判断是否为需要屏蔽的菜单/路由
 */
function isBlockedRoute(route) {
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
}

/**
 * 递归过滤被屏蔽的路由
 */
function filterBlockedRoutes(routes = []) {
  return routes
    .filter(route => !isBlockedRoute(route))
    .map(route => {
      const newRoute = { ...route }

      if (newRoute.children && newRoute.children.length) {
        newRoute.children = filterBlockedRoutes(newRoute.children)

        if (!newRoute.children.length) {
          delete newRoute.children
          delete newRoute.redirect
        }
      }

      return newRoute
    })
}

/**
 * 遍历后台传来的路由字符串，转换为组件对象
 */
function filterAsyncRouter(asyncRouterMap, lastRouter = false, type = false) {
  return asyncRouterMap.filter(route => {
    if (type && route.children) {
      route.children = filterChildren(route.children)
    }

    if (route.component) {
      if (route.component === 'Layout') {
        route.component = Layout
      } else if (route.component === 'ParentView') {
        route.component = ParentView
      } else if (route.component === 'InnerLink') {
        route.component = InnerLink
      } else {
        route.component = loadView(route.component)
      }
    }

    if (route.children != null && route.children && route.children.length) {
      route.children = filterAsyncRouter(route.children, route, type)
    } else {
      delete route.children
      delete route.redirect
    }

    return true
  })
}

function filterChildren(childrenMap, lastRouter = false) {
  let children = []

  childrenMap.forEach(el => {
    el.path = lastRouter ? lastRouter.path + '/' + el.path : el.path

    if (el.children && el.children.length && el.component === 'ParentView') {
      children = children.concat(filterChildren(el.children, el))
    } else {
      children.push(el)
    }
  })

  return children
}

/**
 * 动态路由遍历，验证是否具备权限
 */
export function filterDynamicRoutes(routes) {
  const res = []

  routes.forEach(route => {
    if (route.permissions) {
      if (auth.hasPermiOr(route.permissions)) {
        res.push(route)
      }
    } else if (route.roles) {
      if (auth.hasRoleOr(route.roles)) {
        res.push(route)
      }
    }
  })

  return res
}

export const loadView = view => {
  if (process.env.NODE_ENV === 'development') {
    return resolve => require([`@/views/${view}`], resolve)
  } else {
    return () => import(`@/views/${view}`)
  }
}

export default permission
