export class ApiError extends Error {
  /** detail: message for the user written by the server, if any. */
  constructor(status, detail) {
    super(`HTTP ${status}`);
    this.status = status;
    this.detail = detail;
  }
}

function csrfToken() {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='));
  return cookie && decodeURIComponent(cookie.slice('XSRF-TOKEN='.length));
}

async function send(method, url, body) {
  const headers = {};
  const token = csrfToken();
  const isForm = body instanceof FormData; // the browser sets the Content-Type for this itself
  if (body && !isForm) headers['Content-Type'] = 'application/json';
  if (token) headers['X-XSRF-TOKEN'] = token;
  const response = await fetch(url, { method, headers, body: body && !isForm ? JSON.stringify(body) : body });
  if (response.status === 401) location.href = '/login';
  if (!response.ok) throw new ApiError(response.status, detailOf(await response.text()));
  return response;
}

async function request(method, url, body) {
  const text = await (await send(method, url, body)).text();
  return text ? JSON.parse(text) : null;
}

function detailOf(text) {
  try {
    return JSON.parse(text).detail;
  } catch {
    return undefined;
  }
}

function form(file) {
  const data = new FormData();
  data.append('file', file);
  return data;
}

/** All backend calls in one place. */
export const api = {
  me: () => request('GET', '/api/me'),
  logout: () => request('POST', '/logout'),

  stats: () => request('GET', '/api/stats'),
  commonQuestions: () => request('GET', '/api/common-questions'),
  incident: (ticketNo) => request('GET', `/api/incidents/detail?${new URLSearchParams({ ticketNo })}`),
  topIncidents: () => request('GET', '/api/admin/top-incidents'),

  recentChats: () => request('GET', '/api/me/recent'),
  startChat: (screen) => request('POST', '/api/conversations', { screen }),
  openChat: (id) => request('GET', `/api/conversations/${id}`),
  sendMessage: (id, message) => request('POST', `/api/conversations/${id}/messages`, message),
  simpleWords: (id) => request('POST', `/api/conversations/${id}/simple-words`),

  fixes: () => request('GET', '/api/admin/fixes'),
  saveFix: (id, fix) => (id ? request('PUT', `/api/admin/fixes/${id}`, fix) : request('POST', '/api/admin/fixes', fix)),
  approveFix: ({ id, version }) => request('POST', `/api/admin/fixes/${id}/approve?version=${version}`),
  retireFix: (id) => request('POST', `/api/admin/fixes/${id}/retire`),
  deleteFix: (id) => request('DELETE', `/api/admin/fixes/${id}`),

  sampleFile: async () => (await send('GET', '/api/admin/incidents/sample')).blob(),
  checkUpload: (file) => request('POST', '/api/admin/incidents/check', form(file)),
  addUpload: (file, source) => request('POST', `/api/admin/incidents?source=${source}`, form(file)),

  requests: (before) => request('GET', `/api/admin/requests${before ? `?before=${before}` : ''}`),

  accuracy: () => request('GET', '/api/admin/accuracy'),
  runAccuracy: () => request('POST', '/api/admin/accuracy'),
};
