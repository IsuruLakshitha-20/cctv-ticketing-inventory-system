import type { User, UserRole } from '../types/auth';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';
const AUTH_URL = `${API_BASE_URL.replace(/\/$/, '')}/api/auth`;

interface LoginResponse {
  accessToken: string;
  tokenType: string;
  user: Omit<User, 'token' | 'type'>;
}

export const authService = {
  async login({ username, password }: { username: string; password: string }): Promise<User> {
    const csrfResponse = await fetch(`${AUTH_URL}/csrf`, { credentials: 'include' });
    if (!csrfResponse.ok) {
      throw new Error('Unable to initialize login.');
    }

    const csrfToken = csrfResponse.headers.get('X-CSRF-TOKEN');
    if (!csrfToken) {
      throw new Error('Unable to initialize login.');
    }

    const response = await fetch(`${AUTH_URL}/login`, {
      method: 'POST',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        'X-XSRF-TOKEN': csrfToken,
      },
      body: JSON.stringify({ identifier: username, password }),
    });

    if (!response.ok) {
      throw new Error('Login failed.');
    }

    const result = (await response.json()) as LoginResponse;
    return {
      ...result.user,
      roles: result.user.roles as UserRole[],
      token: result.accessToken,
      type: result.tokenType,
    };
  },
};
