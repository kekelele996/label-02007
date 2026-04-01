import { defineStore } from 'pinia'
import { ref } from 'vue'

const parseUserInfo = () => {
  try {
    const stored = localStorage.getItem('userInfo')
    if (stored && stored !== 'undefined') {
      return JSON.parse(stored)
    }
  } catch (e) {
    // ignore
  }
  return {}
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(parseUserInfo())

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, setToken, setUserInfo, logout }
})
