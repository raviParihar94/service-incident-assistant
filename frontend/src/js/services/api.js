export class ApiError extends Error {
  constructor(status) {
    super(`HTTP ${status}`);
    this.status = status;
  }
}

function csrfToken() {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='));
  return cookie && decodeURIComponent(cookie.slice('XSRF-TOKEN='.length));
}

async function request(method, url, body) {
  const headers = {};
  const token = csrfToken();
  if (body) headers['Content-Type'] = 'application/json';
  if (token) headers['X-XSRF-TOKEN'] = token;
  const response = await fetch(url, { method, headers, body: body && JSON.stringify(body) });
  if (response.status === 401) location.href = '/login';
  if (!response.ok) throw new ApiError(response.status);
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

/** Backend ke saare raaste ek jagah. */
export const api = {
  me: () => request('GET', '/api/me'),
  logout: () => request('POST', '/logout'),

  stats: () => request('GET', '/api/stats'),
  commonQuestions: () => request('GET', '/api/common-questions'),
  topIncidents: () => request('GET', '/api/admin/top-incidents'),

  recentChats: () => request('GET', '/api/me/recent'),
  startChat: (screen) => request('POST', '/api/conversations', { screen }),
  openChat: (id) => request('GET', `/api/conversations/${id}`),
  sendMessage: (id, message) => request('POST', `/api/conversations/${id}/messages`, message),
  simpleWords: (id) => request('POST', `/api/conversations/${id}/simple-words`),

  fixes: () => request('GET', '/api/admin/fixes'),
  saveFix: (id, fix) => (id ? request('PUT', `/api/admin/fixes/${id}`, fix) : request('POST', '/api/admin/fixes', fix)),
  approveFix: (id) => request('POST', `/api/admin/fixes/${id}/approve`),
  deleteFix: (id) => request('DELETE', `/api/admin/fixes/${id}`),

  accuracy: () => request('GET', '/api/admin/accuracy'),
  runAccuracy: () => request('POST', '/api/admin/accuracy'),
};
