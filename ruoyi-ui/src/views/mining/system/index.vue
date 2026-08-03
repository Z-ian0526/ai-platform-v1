<template>
  <div class="mining-system-page">
    <aside class="settings-nav" aria-label="系统管理分类">
      <div class="nav-search">
        <i class="el-icon-search"></i>
        <span>搜索设置...</span>
      </div>
      <div
        v-for="group in visibleGroups"
        :key="group.type"
        class="nav-cluster"
      >
        <div class="nav-cluster-title">{{ group.type }}</div>
        <button
          v-for="section in group.sections"
          :key="section.key"
          type="button"
          :class="['nav-item', { active: activeSection === section.key }]"
          @click="activeSection = section.key"
        >
          <i :class="section.icon"></i>
          <span>{{ section.title }}</span>
        </button>
      </div>
    </aside>

    <main :class="['settings-content', { 'profile-content': activeSection === 'profile' }]">
      <profile v-if="activeSection === 'profile'" class="profile-embed" />
      <template v-else>
        <section v-if="activeSectionInfo.notice" class="notice-strip">
          <i class="el-icon-warning-outline"></i>
          <span>{{ activeSectionInfo.notice }}</span>
        </section>

        <section
          v-for="card in activeCards"
          :key="card.title"
          class="settings-card"
        >
          <header class="card-header">
            <div>
              <h2>{{ card.title }}</h2>
              <p>{{ card.description }}</p>
            </div>
            <el-tag v-if="card.tag" size="mini" effect="plain">{{ card.tag }}</el-tag>
          </header>

          <div class="setting-list">
            <div
              v-for="item in card.items"
              :key="item.title"
              class="setting-row"
            >
              <div class="setting-copy">
                <strong>{{ item.title }}</strong>
                <span>{{ item.description }}</span>
              </div>

              <div class="setting-control">
                <el-switch
                  v-if="item.type === 'switch'"
                  :value="item.value"
                  :disabled="item.disabled"
                  @change="item.onChange"
                />
                <el-select
                  v-else-if="item.type === 'select'"
                  :value="item.value"
                  size="small"
                  class="setting-select"
                  @change="item.onChange"
                >
                  <el-option
                    v-for="option in item.options"
                    :key="option.value"
                    :label="option.label"
                    :value="option.value"
                  />
                </el-select>
                <el-tag
                  v-else-if="item.type === 'status'"
                  :type="item.statusType || 'info'"
                  effect="plain"
                >
                  {{ item.value }}
                </el-tag>
                <el-button
                  v-else
                  size="small"
                  :type="item.primary ? 'primary' : 'default'"
                  plain
                  :icon="item.buttonIcon || 'el-icon-arrow-right'"
                  :disabled="item.disabled"
                  @click="item.onClick"
                >
                  {{ item.buttonText || '进入管理' }}
                </el-button>
              </div>
            </div>
          </div>
        </section>

      </template>
    </main>
  </div>
</template>

<script>
import { mapGetters, mapState } from 'vuex'
import Profile from '@/views/system/user/profile/index'

const ALL_PERMISSION = '*:*:*'
const ADMIN_ROLE = 'admin'

export default {
  name: 'MiningSystem',
  components: { Profile },
  data() {
    return {
      activeSection: ''
    }
  },
  computed: {
    ...mapState({
      appearanceMode: state => state.settings.appearanceMode
    }),
    ...mapGetters(['roles', 'permissions']),
    isAdmin() {
      return (this.roles || []).indexOf(ADMIN_ROLE) !== -1 || this.hasPermi(ALL_PERMISSION)
    },
    sectionGroups() {
      return [
        {
          type: '个人',
          sections: [
            {
              key: 'general',
              title: '常规',
              icon: 'el-icon-setting',
              permissions: [],
              description: '',
              cards: this.generalCards
            },
            {
              key: 'profile',
              title: '个人资料',
              icon: 'el-icon-user',
              permissions: [],
              description: '查看并维护个人资料、头像和密码安全。',
              cards: []
            }
          ]
        },
        {
          type: '资源',
          sections: [
            {
              key: 'resource',
              title: '资源配置',
              icon: 'el-icon-cpu',
              permissions: ['system:gpu:list', 'mining:system:resource'],
              description: '维护 GPU、镜像仓库、对象存储和运行环境配置。',
              cards: this.resourceCards
            }
          ]
        },
        {
          type: '管理',
          sections: [
            {
              key: 'identity',
              title: '身份管理',
              icon: 'el-icon-user',
              permissions: ['system:user:list', 'system:role:list', 'system:menu:list', 'system:dept:list', 'system:post:list'],
              description: '复用 RuoYi 原有用户、角色、菜单、部门和岗位管理能力。',
              cards: [
                {
                  title: '身份管理',
                  description: '复用 RuoYi 原有用户、角色、菜单、部门和岗位管理能力。',
                  items: [
            {
              title: '用户管理',
              description: '维护登录账号、所属部门、岗位、角色和账号状态。',
              permissions: ['system:user:list'],
              buttonIcon: 'el-icon-user',
              onClick: () => this.go('/system/user')
            },
            {
              title: '角色管理',
              description: '维护角色权限、数据范围和用户授权关系。',
              permissions: ['system:role:list'],
              buttonIcon: 'el-icon-s-custom',
              onClick: () => this.go('/system/role')
            },
            {
              title: '菜单管理',
              description: '维护目录、菜单、按钮权限和前端路由配置。',
              permissions: ['system:menu:list'],
              buttonIcon: 'el-icon-menu',
              onClick: () => this.go('/system/menu')
            },
            {
              title: '部门管理',
              description: '维护组织部门树和部门启停状态。',
              permissions: ['system:dept:list'],
              buttonIcon: 'el-icon-office-building',
              onClick: () => this.go('/system/dept')
            },
            {
              title: '岗位管理',
              description: '维护岗位编码、岗位排序和岗位状态。',
              permissions: ['system:post:list'],
              buttonIcon: 'el-icon-suitcase',
              onClick: () => this.go('/system/post')
            }
                  ]
                }
              ]
            }
          ]
        },
        {
          type: '系统',
          sections: [
            {
              key: 'systemConfig',
              title: '系统管理',
              icon: 'el-icon-setting',
              permissions: ['system:dict:list', 'system:config:list', 'system:notice:list', 'system:gpu:list'],
              description: '复用 RuoYi 原有字典、参数、通知等基础配置页面。',
              cards: [
                {
                  title: '系统管理',
                  description: '复用 RuoYi 原有字典、参数、通知等基础配置页面。',
                  items: [
            {
              title: '字典管理',
              description: '维护平台下拉选项、状态枚举和业务字典数据。',
              permissions: ['system:dict:list'],
              buttonIcon: 'el-icon-notebook-2',
              onClick: () => this.go('/system/dict')
            },
            {
              title: '参数设置',
              description: '维护系统参数键值和运行期开关。',
              permissions: ['system:config:list'],
              buttonIcon: 'el-icon-setting',
              onClick: () => this.go('/system/config')
            },
            {
              title: '通知公告',
              description: '发布和维护系统公告、通知内容。',
              permissions: ['system:notice:list'],
              buttonIcon: 'el-icon-message',
              onClick: () => this.go('/system/notice')
            },
            {
              title: 'GPU 资源',
              description: '维护 GPU 编号、显存、Docker 设备索引和启停状态。',
              permissions: ['system:gpu:list'],
              buttonIcon: 'el-icon-cpu',
              onClick: () => this.go('/system/gpu')
            }
                  ]
                }
              ]
            }
          ]
        }
      ]
    },
    visibleGroups() {
      return this.sectionGroups
        .map(group => ({
          ...group,
          sections: group.sections.filter(section => this.canSee(section.permissions))
        }))
        .filter(group => group.sections.length > 0)
    },
    flatSections() {
      return this.visibleGroups.reduce((list, group) => list.concat(group.sections), [])
    },
    activeSectionInfo() {
      return this.flatSections.find(section => section.key === this.activeSection) || this.flatSections[0] || {
        title: '系统管理',
        description: ''
      }
    },
    activeCards() {
      return (this.activeSectionInfo.cards || [])
        .map(card => ({
          ...card,
          items: card.items.filter(item => this.canSee(item.permissions || []))
        }))
        .filter(card => card.items.length > 0)
    },
    generalCards() {
      return [
        {
          title: '常规',
          description: '',
          items: [
            {
              title: '外观',
              description: '选择系统管理页面的显示模式。',
              type: 'select',
              value: this.appearanceMode,
              options: [
                { label: '常规', value: 'normal' },
                { label: '夜间模式', value: 'night' }
              ],
              onChange: this.setAppearanceMode
            }
          ]
        }
      ]
    },
    resourceCards() {
      return [
        {
          title: '算力与运行资源',
          description: '聚合模型部署和平台运行所需资源。',
          items: [
            {
              title: 'GPU 资源',
              description: '维护 GPU 编号、显存、Docker 设备索引和启停状态。',
              permissions: ['system:gpu:list'],
              buttonIcon: 'el-icon-cpu',
              onClick: () => this.go('/system/gpu')
            },
            {
              title: '资源分类标准管理',
              description: '维护专业、场景、类别三类资源分类标准。',
              permissions: ['resource:categoryStandard:list'],
              buttonIcon: 'el-icon-collection-tag',
              onClick: () => this.go('/resource/category-standard')
            },
            {
              title: '运行环境',
              description: 'Docker、Kubernetes、Redis Stream 等配置先作为只读摘要。',
              type: 'status',
              value: '预留',
              statusType: 'warning'
            }
          ]
        }
      ]
    }
  },
  watch: {
    flatSections: {
      handler(sections) {
        if (!sections.length) {
          this.activeSection = ''
          return
        }
        if (!sections.some(section => section.key === this.activeSection)) {
          this.activeSection = sections[0].key
        }
      },
      immediate: true
    }
  },
  methods: {
    hasPermi(permission) {
      return (this.permissions || []).some(item => item === ALL_PERMISSION || item === permission)
    },
    canSee(permissions = []) {
      if (!permissions.length || this.isAdmin) {
        return true
      }
      return permissions.some(permission => this.hasPermi(permission))
    },
    go(path) {
      this.$router.push(path)
    },
    setAppearanceMode(mode) {
      if (this.appearanceMode === mode) {
        return
      }
      this.$store.dispatch('settings/changeSetting', {
        key: 'appearanceMode',
        value: mode
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.mining-system-page {
  display: grid;
  grid-template-columns: 288px minmax(0, 1fr);
  min-height: 100vh;
  background: var(--mono-canvas);
  color: var(--mono-ink);
}

.settings-nav {
  position: sticky;
  top: 0;
  align-self: start;
  min-height: 100vh;
  padding: 18px 12px;
  border-right: 1px solid var(--mono-line);
  background: var(--mono-canvas-deep);
  overflow-y: auto;
}

.nav-search {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 38px;
  padding: 0 12px;
  margin-bottom: 22px;
  border: 1px solid var(--mono-line);
  border-radius: 8px;
  color: var(--mono-muted);
  background: var(--mono-surface);
  box-shadow: inset 0 1px 2px rgba(32, 45, 64, .04);
}

.nav-cluster {
  margin-bottom: 20px;
}

.nav-cluster-title {
  padding: 0 10px 8px;
  color: var(--mono-muted);
  font-size: 13px;
  font-weight: 700;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 11px;
  width: 100%;
  height: 44px;
  padding: 0 12px;
  border: 0;
  border-radius: 8px;
  color: var(--mono-ink);
  background: transparent;
  font-size: 15px;
  text-align: left;
  cursor: pointer;
  transition: background-color .18s ease, color .18s ease, transform .18s ease;

  i {
    width: 18px;
    font-size: 17px;
  }

  &:hover {
    background: rgba(23, 107, 102, .08);
  }

  &.active {
    position: relative;
    color: var(--mono-primary);
    background: rgba(23, 107, 102, .1);
    font-weight: 700;

    &::before {
      position: absolute;
      left: 0;
      top: 9px;
      width: 3px;
      height: 26px;
      border-radius: 0 3px 3px 0;
      background: var(--mono-primary);
      content: '';
    }
  }
}

.settings-content {
  max-width: 980px;
  width: 100%;
  padding: 46px 32px 64px;
}

.profile-content {
  max-width: none;
  padding: 24px;
}

.profile-embed {
  padding: 0;
  background: transparent;
}

.notice-strip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
  padding: 12px 14px;
  border: 1px solid rgba(23, 107, 102, .26);
  border-radius: 8px;
  color: var(--mono-primary);
  background: rgba(23, 107, 102, .07);
  font-size: 14px;
}

.settings-card {
  margin-bottom: 28px;
  border: 1px solid var(--mono-line);
  border-radius: 8px;
  background: var(--mono-surface);
  box-shadow: 0 14px 32px rgba(31, 45, 61, .06);
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 22px 24px 14px;

  h2 {
    margin: 0 0 8px;
    color: var(--mono-ink);
    font-size: 18px;
    line-height: 1.35;
  }

  p {
    margin: 0;
    color: var(--mono-gray);
    font-size: 14px;
    line-height: 1.6;
  }
}

.setting-list {
  padding: 0 24px;
}

.setting-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  min-height: 82px;
  border-top: 1px solid var(--mono-line-soft);
}

.setting-copy {
  min-width: 0;

  strong {
    display: block;
    margin-bottom: 6px;
    color: var(--mono-ink);
    font-size: 15px;
    line-height: 1.35;
  }

  span {
    display: block;
    max-width: 620px;
    color: var(--mono-gray);
    font-size: 14px;
    line-height: 1.55;
  }
}

.setting-control {
  flex: 0 0 auto;
}

.setting-select {
  width: 170px;
}

@media (max-width: 900px) {
  .mining-system-page {
    grid-template-columns: 1fr;
  }

  .settings-nav {
    position: relative;
    top: 0;
    height: auto;
    border-right: 0;
    border-bottom: 1px solid var(--mono-line);
  }

  .settings-content {
    padding: 28px 16px 44px;
  }

  .setting-row,
  .card-header {
    flex-direction: column;
    align-items: stretch;
  }

  .setting-control,
  .setting-select {
    width: 100%;
  }
}
</style>

