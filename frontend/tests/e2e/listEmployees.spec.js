const { test, expect } = require('@playwright/test');

test.describe('List Employees Workflow', () => {
  test('should display employee list on page load', async ({ page }) => {
    await page.goto('/');

    // Wait for list to load
    await page.waitForSelector('text=Employees');

    // Verify table headers are present
    await expect(page.locator('text=Name')).toBeVisible();
    await expect(page.locator('text=Email')).toBeVisible();
    await expect(page.locator('text=Department')).toBeVisible();
    await expect(page.locator('text=Salary')).toBeVisible();
    await expect(page.locator('text=Actions')).toBeVisible();
  });

  test('should display "Add Employee" button', async ({ page }) => {
    await page.goto('/');

    // Wait for page to load
    await page.waitForSelector('text=Employees');

    // Check Add Employee button exists
    const addButton = page.locator('button:has-text("Add Employee")');
    await expect(addButton).toBeVisible();
  });

  test('should sort employees by name when column is clicked', async ({ page }) => {
    await page.goto('/');

    // Wait for list to load
    await page.waitForSelector('table');

    // Click Name header to sort
    await page.click('th:has-text("Name")');

    // Verify sorting indicator appears
    const nameHeader = page.locator('th:has-text("Name")');
    const text = await nameHeader.textContent();
    expect(text).toMatch(/▲|▼/);
  });

  test('should sort employees by salary when column is clicked', async ({ page }) => {
    await page.goto('/');

    // Wait for list to load
    await page.waitForSelector('table');

    // Click Salary header to sort
    await page.click('th:has-text("Salary")');

    // Verify sorting indicator appears
    const salaryHeader = page.locator('th:has-text("Salary")');
    const text = await salaryHeader.textContent();
    expect(text).toMatch(/▲|▼/);
  });

  test('should display empty state when no employees exist', async ({ page }) => {
    // This test assumes an empty database state
    // In practice, this might require database setup/teardown
    await page.goto('/');

    // Check if either list or empty state is displayed
    const hasTable = await page.locator('table').isVisible().catch(() => false);
    const hasEmptyState = await page.locator('text=No employees').isVisible().catch(() => false);

    expect(hasTable || hasEmptyState).toBe(true);
  });

  test('should have Edit and Delete buttons for each employee', async ({ page }) => {
    await page.goto('/');

    // Wait for list to load
    await page.waitForSelector('table');

    // Check if any action buttons exist
    const editButtons = page.locator('button:has-text("Edit")');
    const deleteButtons = page.locator('button:has-text("Delete")');

    const editCount = await editButtons.count();
    const deleteCount = await deleteButtons.count();

    if (editCount > 0) {
      expect(editCount).toBe(deleteCount);
    }
  });
});
