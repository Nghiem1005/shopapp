import { createContext } from 'react';

export const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080';

export const AuthContext = createContext({
  user: null,
  authToken: '',
  cart: [],
  login: () => {},
  logout: () => {},
  addToCart: () => {},
  updateCartItem: () => {},
  clearCart: () => {},
});

export function authHeaders(token) {
  return token
    ? {
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json',
      }
    : { 'Content-Type': 'application/json' };
}

export function buildQueryString(params = {}) {
  const entries = Object.entries(params).filter(([, value]) => value !== undefined && value !== null && value !== '');
  if (!entries.length) {
    return '';
  }
  const searchParams = new URLSearchParams();
  entries.forEach(([key, value]) => {
    searchParams.append(key, String(value));
  });
  return `?${searchParams.toString()}`;
}

export async function fetchJson(path, token, options = {}) {
  const queryString = options.params ? buildQueryString(options.params) : '';
  const response = await fetch(`${API_BASE}${path}${queryString}`, {
    credentials: 'same-origin',
    ...options,
    headers: {
      ...authHeaders(token),
      ...options.headers,
    },
  });
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    throw new Error(data?.message || response.statusText || 'Lỗi API');
  }
  return data;
}
