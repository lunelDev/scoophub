const BASE = import.meta.env.VITE_API_BASE_URL;

const TOKEN_KEY = "accessToken";

function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

// refresh까지 실패해 완전히 인증이 끊겼을 때 호출되는 콜백. AuthProvider가 등록한다.
let onUnauthorized = () => {};
export function setOnUnauthorized(handler) {
  onUnauthorized = typeof handler === "function" ? handler : () => {};
}

// 동시에 여러 요청이 401을 받아도 refresh 호출은 한 번만 (single-flight)
let refreshPromise = null;

async function refreshAccessToken() {
  if (!refreshPromise) {
    refreshPromise = (async () => {
      const res = await fetch(`${BASE}/auth/refresh`, {
        method: "POST",
        credentials: "include", // httpOnly refresh 쿠키 전송
      });
      if (!res.ok) throw new Error("REFRESH_FAILED");
      const data = await res.json();
      setToken(data.accessToken);
      return data.accessToken;
    })().finally(() => {
      refreshPromise = null;
    });
  }
  return refreshPromise;
}

async function request(
  path,
  { method = "GET", body, useAuth = true, _retried = false } = {}
) {
  const headers = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";

  const token = useAuth ? getToken() : null;
  if (token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(`${BASE}${path}`, {
    method,
    headers,
    credentials: "include",
    ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
  });

  // access token 만료로 추정 → refresh 후 원요청을 딱 1회 재시도
  if (res.status === 401 && useAuth && !_retried) {
    try {
      await refreshAccessToken();
    } catch {
      setToken(null);
      onUnauthorized();
      throw new Error("UNAUTHORIZED");
    }
    return request(path, { method, body, useAuth, _retried: true });
  }

  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    if (res.status === 401) {
      setToken(null);
      onUnauthorized();
    }
    throw new Error(data?.message || `API error ${res.status}`);
  }
  return data;
}

export function apiGet(path, options = {}) {
  return request(path, { method: "GET", ...options });
}

export function apiPost(path, body, options = {}) {
  return request(path, { method: "POST", body, ...options });
}

export function apiPatch(path, body, options = {}) {
  return request(path, { method: "PATCH", body, ...options });
}
