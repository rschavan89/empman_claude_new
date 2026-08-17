const { test, expect } = require('@playwright/test');

test.describe('Add Employee Workflow', () => {
  test('should add a new employee successfully', async ({ page }) => {
    // Navigate to app
    await page.goto('/');

    // Wait for employee list to load
    await page.waitForSelector('text=Employees');

    // Click "Add Employee" button
    await page.click('button:has-text("Add Employee")');

    // Verify form is displayed
    await expect(page).toHaveTitle(/Employee Management/);
    await page.waitForSelector('text=Add New Employee');

    // Fill form
    await page.fill('input#name', 'Test Employee');
    await page.fill('input#email', 'test@example.com');
    await page.fill('input#department', 'Engineering');
    await page.fill('input#salary', '75000');

    // Submit form
    await page.click('button:has-text("Create")');

    // Wait for success message
    await page.waitForSelector('text=created successfully');

    // Wait for redirect back to list
    await page.waitForSelector('text=Test Employee');

    // Verify employee appears in list
    const tableContent = await page.content();
    expect(tableContent).toContain('Test Employee');
    expect(tableContent).toContain('test@example.com');
  });

  test('should display validation error for invalid email', async ({ page }) => {
    await page.goto('/');

    // Navigate to add form
    await page.click('button:has-text("Add Employee")');
    await page.waitForSelector('text=Add New Employee');

    // Fill form with invalid email
    await page.fill('input#name', 'John Doe');
    await page.fill('input#email', 'invalid-email');
    await page.fill('input#department', 'Engineering');
    await page.fill('input#salary', '75000');

    // Submit form
    await page.click('button:has-text("Create")');

    // Verify error message
    await page.waitForSelector('text=/Invalid email|Email/i');
  });

  test('should display validation error for blank name', async ({ page }) => {
    await page.goto('/');

    // Navigate to add form
    await page.click('button:has-text("Add Employee")');
    await page.waitForSelector('text=Add New Employee');

    // Leave name blank and fill other fields
    await page.fill('input#email', 'test@example.com');
    await page.fill('input#department', 'Engineering');
    await page.fill('input#salary', '75000');

    // Try to submit form
    await page.click('button:has-text("Create")');

    // Verify error message
    await page.waitForSelector('text=/Name|required/i');
  });

  test('should display validation error for negative salary', async ({ page }) => {
    await page.goto('/');

    // Navigate to add form
    await page.click('button:has-text("Add Employee")');
    await page.waitForSelector('text=Add New Employee');

    // Fill form with negative salary
    await page.fill('input#name', 'John Doe');
    await page.fill('input#email', 'john@example.com');
    await page.fill('input#department', 'Engineering');
    await page.fill('input#salary', '-50000');

    // Try to submit form
    await page.click('button:has-text("Create")');

    // Verify error message
    await page.waitForSelector('text=/Salary|positive/i');
  });

  test('should cancel add employee and return to list', async ({ page }) => {
    await page.goto('/');

    // Navigate to add form
    await page.click('button:has-text("Add Employee")');
    await page.waitForSelector('text=Add New Employee');

    // Fill some data
    await page.fill('input#name', 'Cancel Test');

    // Click cancel
    await page.click('button:has-text("Cancel")');

    // Verify we're back at list
    await page.waitForSelector('text=Employees');

    // Verify the unsaved data is not in the list
    const tableContent = await page.content();
    expect(tableContent).not.toContain('Cancel Test');
  });
});
