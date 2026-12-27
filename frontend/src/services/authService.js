import api from './api'

export async function login(username, password) {
  const response = await api.post('/api/auth/login', { username, password })
  return response.data
}
export const changePassword = async (body) =>
  (await api.put('/api/auth/change-password', body)).data;