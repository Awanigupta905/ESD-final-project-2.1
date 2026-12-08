const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';

async function apiRequest(path, { token, ...options } = {}) {
  const headers = new Headers(options.headers);
  headers.set('Accept', 'application/json');
  if (options.body) headers.set('Content-Type', 'application/json');
  if (token) headers.set('Authorization', `Bearer ${token}`);

  const response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });
  const body = await response.json().catch(() => null);
  if (!response.ok) throw new Error(body?.message ?? 'The request could not be completed.');
  return body;
}

export function signInWithDemo(email, password) {
  return apiRequest('/api/auth/demo', { method: 'POST', body: JSON.stringify({ email, password }) });
}

export function signInWithGoogle(credential) {
  return apiRequest('/api/auth/google', { method: 'POST', body: JSON.stringify({ credential }) });
}

export function getSpecialisations(token) {
  return apiRequest('/api/specialisations', { token });
}

export function createSpecialisation(token, form) {
  return apiRequest('/api/specialisations', { method: 'POST', token, body: JSON.stringify(form) });
}

export function updateSpecialisation(token, id, form) {
  return apiRequest(`/api/specialisations/${id}`, { method: 'PUT', token, body: JSON.stringify(form) });
}

export function deleteSpecialisation(token, id) {
  return apiRequest(`/api/specialisations/${id}`, { method: 'DELETE', token });
}

export function getAvailableCourses(token, specialisationId) {
  return apiRequest(`/api/specialisations/${specialisationId}/available-courses`, { token });
}

export function addCourseToSpecialisation(token, specialisationId, courseId) {
  return apiRequest(`/api/specialisations/${specialisationId}/courses/${courseId}`, { method: 'PUT', token });
}

export function removeCourseFromSpecialisation(token, specialisationId, courseId) {
  return apiRequest(`/api/specialisations/${specialisationId}/courses/${courseId}`, { method: 'DELETE', token });
}
