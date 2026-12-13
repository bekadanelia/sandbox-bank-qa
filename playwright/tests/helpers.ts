import { APIRequestContext, expect } from '@playwright/test';
import { randomUUID } from 'node:crypto';

export const PASSWORD = 'Secret#123';

/** Registers a fresh customer through the API and returns the email and a token. */
export async function newCustomer(request: APIRequestContext) {
  const email = `pw-${randomUUID()}@example.com`;
  const registered = await request.post('/api/v1/customers', {
    data: { email, fullName: 'Playwright Customer', password: PASSWORD },
  });
  expect(registered.status()).toBe(201);
  const login = await request.post('/api/v1/auth/login', { data: { email, password: PASSWORD } });
  const { accessToken } = await login.json();
  return { email, token: accessToken as string };
}

/** Opens an account through the API and returns its id. */
export async function openAccount(request: APIRequestContext, token: string, currency: string) {
  const response = await request.post('/api/v1/accounts', {
    headers: { Authorization: `Bearer ${token}` },
    data: { currency },
  });
  expect(response.status()).toBe(201);
  return (await response.json()).id as string;
}