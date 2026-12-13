import { expect, Page, test } from '@playwright/test';
import { newCustomer, openAccount, PASSWORD } from './helpers';

async function signIn(page: Page, email: string, password: string) {
  await page.goto('/');
  const form = page.locator('#login-form');
  await form.getByLabel('Email').fill(email);
  await form.getByLabel('Password').fill(password);
  await form.getByRole('button', { name: 'Sign in' }).click();
}

test('customer signs in and sees their name', async ({ page, request }) => {
  const customer = await newCustomer(request);

  await signIn(page, customer.email, PASSWORD);

  await expect(page.getByRole('heading', { name: 'Your accounts' })).toBeVisible();
  await expect(page.getByTestId('customer-name')).toHaveText('Playwright Customer');
});

test('wrong password shows an error', async ({ page, request }) => {
  const customer = await newCustomer(request);

  await signIn(page, customer.email, 'Wrong#123');

  await expect(page.getByRole('alert')).toHaveText('Email or password is incorrect.');
});

test('adding funds updates the balance', async ({ page, request }) => {
  const customer = await newCustomer(request);
  const accountId = await openAccount(request, customer.token, 'GEL');

  await signIn(page, customer.email, PASSWORD);
  const addFunds = page.locator('#deposit-form');
  await addFunds.getByLabel('Amount').fill('300.00');
  await addFunds.getByRole('button', { name: 'Add funds' }).click();

  await expect(page.getByRole('status')).toHaveText('Funds added. 300.00 GEL received.');
  await expect(page.locator(`tr[data-account-id="${accountId}"] [data-testid="balance"]`)).toHaveText('300.00');
});