import { defineStore } from 'pinia'
import { getUserInfo as fetchUserInfo } from '@/api/auth'
import { getToken, setToken, setUserInfo, getUserInfo, clearAuth } from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: getUserInfo() || {},
    menus: []
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    roleId: (state) => state.userInfo?.roleId,
    username: (state) => state.userInfo?.username,
    avatar: (state) => state.userInfo?.avatar
  },
  actions: {
    setTokenAction(token) {
      this.token = token
      setToken(token)
    },
    setUserInfoAction(userInfo) {
      this.userInfo = userInfo || {}
      setUserInfo(this.userInfo)
    },
    async fetchUserInfo() {
      const res = await fetchUserInfo()
      if (res.data.code === 200) {
        this.setUserInfoAction(res.data.data)
      }
      return res
    },
    setMenus(menus) {
      this.menus = menus
    },
    updateAvatar(avatar) {
      this.userInfo = {
        ...this.userInfo,
        avatar
      }
      setUserInfo(this.userInfo)
    },
    logout() {
      this.token = ''
      this.userInfo = {}
      this.menus = []
      clearAuth()
    }
  }
})
