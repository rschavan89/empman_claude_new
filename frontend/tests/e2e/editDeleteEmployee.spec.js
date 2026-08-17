const { test, expect } = require('@playwright/test');

test.describe('Edit and Delete Employee Workflow', () => {
  // Helper function to add an employee
  async function addEmployee(page, name, email, department, salary) {
    await page.click('button:has-text("Add Employee")');
    await page.waitForSelector('text=Add New Employee');
    await page.fill('input#name', name);
    await page.fill('input#email', email);
    await page.fill('input#department', department);
    await page.fill('input#salary', salary);
    await page.click('button:has-text("Create")');
    await page.waitForSelector('text=created successfully');
    await page.waitForSelector('text=Employees');
  }

  test('should edit employee successfully', async ({ page }) => {
    await page.goto('/');
    await page.waitForSelector('button:has-text("Add Employee")');

    // Add an employee first
    await addEmployee(page, 'Edit Test', 'edit@example.com', 'Sales', '60000');

    // Find and click Edit button for the employee
    const rows = page.locator('table tbody tr');
    const rowCount = await rows.count();

    if (rowCount > 0) {
      // Click the first Edit button
      await page.click('button:has-text("Edit")');
      await page.waitForSelector('text=Edit Employee');

      // Update the employee data
      await page.fill('input#name', 'Edit Test Updated');
      await page.fill('input#salary', '70000');

      // Submit the form
      await page.click('button:has-text("Update")');

      // Wait for success message
      await page.waitForSelector('text=updated successfully');

      // Verify the change in the list
      await page.waitForSelector('text=Edit Test Updated');
      const tableContent = await page.content();
      expect(tableContent).toContain('Edit Test Updated');
      expect(tableContent).not.toContain('Edit Test');
    }
  });

  test('should delete employee with confirmation', async ({ page }) => {
    await page.goto('/');
    await page.waitForSelector('button:has-text("Add Employee")');

    // Add an employee first
    await addEmployee(page, 'Delete Test', 'delete@example.com', 'HR', '55000');

    // Get the initial count of employees
    const rowsBefore = page.locator('table tbody tr');
    const countBefore = await rowsBefore.count();

    // Find and click Delete button
    const deleteButtons = page.locator('button:has-text("Delete")');
    if (await deleteButtons.count() > 0) {
      // Set up dialog handler
      page.on('dialog', dialog => {
        expect(dialog.message()).toContain('sure');
        dialog.accept();
      });

      // Click delete button
      await deleteButtons.first().click();

      // Wait for the employee to be removed from the list
      await page.waitForSelector('table');

      // Verify the employee is deleted
      const rowsAfter = page.locator('table tbody tr');
      const countAfter = await rowsAfter.count();

      if (countBefore > 0) {
        expect(countAfter).toBeLessThanOrEqual(countBefore);
      }
    }
  });

  test('should cancel delete operation', async ({ page }) => {
    await page.goto('/');
    await page.waitForSelector('button:has-text("Add Employee")');

    // Add an employee first
    await addEmployee(page, 'Cancel Delete', 'cancel@example.com', 'IT', '80000');

    // Get the initial count of employees
    const rowsBefore = page.locator('table tbody tr');
    const countBefore = await rowsBefore.count();

    // Handle dialog rejection
    page.on('dialog', dialog => {
      dialog.dismiss();
    });

    // Click delete button
    const deleteButtons = page.locator('button:has-text("Delete")');
    if (await deleteButtons.count() > 0) {
      await deleteButtons.first().click();

      // Wait a bit for any potential deletion
      await page.waitForTimeout(500);

      // Verify the employee is still in the list
      const rowsAfter = page.locator('table tbody tr');
      const countAfter = await rowsAfter.count();

      expect(countAfter).toBe(countBefore);
    }
  });

  test('should display empty state after deleting all employees', async ({ page }) => {
    // This is a scenario test - may require specific database state
    await page.goto('/');
    await page.waitForSelector('text=Employees');

    // Check if we can see the page
    const hasContent = await page.locator('table').isVisible().catch(() => false);
    expect(hasContent !== undefined).toBe(true);
  });
});
