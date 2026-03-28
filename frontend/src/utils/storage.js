// 统一存储管理
const USER_KEY = 'user'

export const storage = {
  getUser() {
    const data = localStorage.getItem(USER_KEY)
    return data ? JSON.parse(data) : null
  },
  
  setUser(user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  },
  
  removeUser() {
    localStorage.removeItem(USER_KEY)
  },
  
  isLoggedIn() {
    return !!this.getUser()
  }
}
