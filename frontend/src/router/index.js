import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'

NProgress.configure({ showSpinner: false })

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/documentPreview',
    name: 'DocumentPreview',
    component: () => import('@/views/DocumentPreview.vue')
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'user/student',
        name: 'StudentManage',
        component: () => import('@/views/UserManage.vue'),
        meta: { title: '学生管理', roleId: 3 }
      },
      {
        path: 'user/teacher',
        name: 'TeacherManage',
        component: () => import('@/views/UserManage.vue'),
        meta: { title: '教师管理', roleId: 2 }
      },
      {
        path: 'guide/students',
        name: 'GuideStudents',
        component: () => import('@/views/GuideStudents.vue'),
        meta: { title: '指导学生' }
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: () => import('@/views/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'auth/role',
        name: 'AuthRoleManage',
        component: () => import('@/views/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'auth/menu',
        name: 'AuthMenuManage',
        component: () => import('@/views/MenuManage.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'auth/assign',
        name: 'AuthAssignMenu',
        component: () => import('@/views/RoleManage.vue'),
        meta: { title: '分配菜单' }
      },
      {
        path: 'college',
        name: 'CollegeManage',
        component: () => import('@/views/CollegeManage.vue'),
        alias: ['/basedata/college'],
        meta: { title: '学院管理' }
      },
      {
        path: 'major',
        name: 'MajorManage',
        component: () => import('@/views/MajorManage.vue'),
        alias: ['/basedata/major'],
        meta: { title: '专业管理' }
      },
      {
        path: 'topicType',
        name: 'TopicTypeManage',
        component: () => import('@/views/TopicTypeManage.vue'),
        alias: ['/basedata/topicType'],
        meta: { title: '课题类型管理' }
      },
      {
        path: 'topic',
        name: 'TopicManage',
        component: () => import('@/views/TopicManage.vue'),
        alias: ['/topic/my'],
        meta: { title: '课题管理' }
      },
      {
        path: 'topicAudit',
        name: 'TopicAudit',
        component: () => import('@/views/TopicAudit.vue'),
        alias: ['/topic/audit'],
        meta: { title: '课题审核' }
      },
      {
        path: 'topicSelect',
        name: 'TopicSelect',
        component: () => import('@/views/TopicSelect.vue'),
        alias: ['/topic/list'],
        meta: { title: '选题中心' }
      },
      {
        path: 'myApplication',
        name: 'MyApplication',
        component: () => import('@/views/MyApplication.vue'),
        alias: ['/topic/myApply'],
        meta: { title: '我的申请' }
      },
      {
        path: 'applicationAudit',
        name: 'ApplicationAudit',
        component: () => import('@/views/ApplicationAudit.vue'),
        alias: ['/topic/application', '/topic/review'],
        meta: { title: '选题审核' }
      },
      {
        path: 'document',
        name: 'DocumentManage',
        component: () => import('@/views/DocumentManage.vue'),
        alias: ['/guide/document', '/thesis/upload'],
        meta: { title: '文档管理' }
      },
      {
        path: 'plagiarism',
        name: 'PlagiarismCheck',
        component: () => import('@/views/PlagiarismCheck.vue'),
        alias: ['/thesis/plagiarism'],
        meta: { title: '查重管理' }
      },
      {
        path: 'defenseGroup',
        name: 'DefenseGroup',
        component: () => import('@/views/DefenseGroup.vue'),
        alias: ['/defense/group'],
        meta: { title: '答辩分组' }
      },
      {
        path: 'defenseRecord',
        name: 'DefenseRecord',
        component: () => import('@/views/DefenseRecord.vue'),
        alias: ['/defense/record', '/defense/review', '/defense/my'],
        meta: { title: '答辩记录' }
      },
      {
        path: 'notice',
        name: 'NoticeManage',
        component: () => import('@/views/NoticeManage.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人信息' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
const whiteList = ['/login', '/register']

router.beforeEach((to, from, next) => {
  NProgress.start()
  const token = getToken()
  if (token) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      next()
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
