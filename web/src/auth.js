// Oturum yönetimi. Erişim belirteci (JWT, 15 dk) yalnızca bellekte tutulur; localStorage'a yazılmaz.
// Yenileme belirteci tarayıcıda HttpOnly çerezdedir (JavaScript okuyamaz) ve yalnızca /api/auth'a gider.

let accessToken = null
let refreshing = null
const listeners = new Set()

export function getAccessToken() {
  return accessToken
}

/** Oturum değişince (giriş, çıkış, süre dolması) çağrılır: fn(user | null) */
export function onSessionChange(fn) {
  listeners.add(fn)
  return () => listeners.delete(fn)
}

function setSession(res) {
  accessToken = res?.accessToken ?? null
  listeners.forEach((fn) => fn(res?.user ?? null))
  return res?.user ?? null
}

async function authRequest(path, body) {
  const res = await fetch(`/api/auth${path}`, {
    method: 'POST',
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body ?? {}),
  })
  if (res.status === 204) return null
  const data = await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.detail || `İstek başarısız: ${res.status}`)
  return data
}

export async function login(email, password) {
  return setSession(await authRequest('/login', { email, password, client: 'web' }))
}

export async function register(email, password, displayName) {
  return setSession(await authRequest('/register', { email, password, displayName, client: 'web' }))
}

/** Çerezdeki yenileme belirteciyle yeni erişim belirteci alır. Aynı anda gelen çağrılar tek isteği paylaşır. */
export function refresh() {
  if (!refreshing) {
    refreshing = fetch('/api/auth/refresh', { method: 'POST', credentials: 'same-origin' })
      .then(async (res) => (res.ok ? setSession(await res.json()) : setSession(null)))
      .catch(() => setSession(null))
      .finally(() => { refreshing = null })
  }
  return refreshing
}

export async function logout() {
  try { await authRequest('/logout') } finally { setSession(null) }
}
