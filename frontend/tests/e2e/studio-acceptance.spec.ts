import { test, expect } from '@playwright/test';

test.describe('STUDIO 99 Acceptance Scenarios (UI)', () => {
  test('Client portal renders dashboard and submits new enquiry (AT-02)', async ({ page }) => {
    await page.goto('/client/dashboard');
    await expect(page.getByText('STUDIO 99')).toBeVisible();
    await page.getByRole('link', { name: /BOOK A SESSION/i }).click();
    await page.getByRole('button', { name: /SUBMIT ENQUIRY/i }).click();
    await expect(page.getByText(/ENQ-2026-/)).toBeVisible();
  });

  test('Staff workspace shows enquiry inbox and 409 equipment guard (AT-03, AT-06)', async ({ page }) => {
    await page.goto('/client/dashboard');
    await page.getByRole('button', { name: 'RECEPTIONIST' }).click();
    await expect(page.getByText('Enquiries & Consultations')).toBeVisible();
    await page.getByRole('link', { name: 'Booking Operations' }).click();
    await expect(page.getByText(/409 Conflict Guard/i)).toBeVisible();
  });

  test('Admin reports screen displays revenue and audit trail', async ({ page }) => {
    await page.goto('/client/dashboard');
    await page.getByRole('button', { name: 'ADMIN' }).click();
    await expect(page.getByText('STUDIO 99 Executive Overview')).toBeVisible();
    await expect(page.getByText('AUDIT TRAIL')).toBeVisible();
  });
});
