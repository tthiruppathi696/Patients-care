export function getErrorMessage(error) {
  if (error.response) {
    const { status, data } = error.response
    if (data && data.message) return data.message
    if (status >= 500) {
      return 'Server error or backend not reachable. Please check that the backend is running.'
    }
    return `Request failed (status ${status})`
  }
  return 'Cannot reach the server. Please check that the backend is running.'
}