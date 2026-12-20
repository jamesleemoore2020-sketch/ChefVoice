import { test, expect, localRecipe, seedRecipes } from './fixtures.mjs';

// Recipe search, ingredient ticks and the photos of a private recipe (PWA 0.5.23).

test('search narrows the list in place and keeps the cursor', async ({ page }) => {
  await seedRecipes(page, [
    localRecipe({ id: 'a', title: 'Tomato pasta' }),
    localRecipe({ id: 'b', title: 'Slow beans', ingredients: [{ quantity: '500', unit: 'g', name: 'beans' }] })
  ]);
  await page.goto('/?tab=recipes');
  const search = page.getByRole('searchbox', { name: 'Search your recipes' });
  await search.pressSequentially('bea');
  await expect(search).toBeFocused();
  await expect(page.getByRole('heading', { name: 'Slow beans' })).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Tomato pasta' })).toBeHidden();
  await search.fill('nothing like this');
  await expect(page.getByText('No match.')).toBeVisible();
  await search.fill('');
  await expect(page.getByRole('heading', { name: 'Tomato pasta' })).toBeVisible();
});

test('a ticked ingredient stays ticked when the servings change', async ({ page }) => {
  await seedRecipes(page, [localRecipe()]);
  await page.goto('/?tab=recipes');
  await page.getByRole('button', { name: 'Open' }).first().click();
  const first = page.locator('[data-gathered]').first();
  await first.check();
  await page.getByRole('button', { name: 'More servings' }).click();
  await expect(page.locator('[data-gathered]').first()).toBeChecked();
  // "As written" used to wrap onto a second line at phone width.
  const heights = await page.locator('[data-system]').evaluateAll((all) => all.map((b) => b.offsetHeight));
  expect(new Set(heights).size).toBe(1);
  if (process.env.SHOTS) await page.screenshot({ path: `${process.env.SHOTS}/web-recipe.png` });
});

test('a private recipe shows the photo kept in this browser', async ({ page }) => {
  await seedRecipes(page, [localRecipe({ id: 'p', media: [{ id: 'm', name: 'p.png', type: 'image/png' }] })]);
  await page.goto('/?tab=recipes');
  await page.evaluate(async () => {
    const canvas = Object.assign(document.createElement('canvas'), { width: 60, height: 40 });
    const pen = canvas.getContext('2d'); pen.fillStyle = '#c4683a'; pen.fillRect(0, 0, 60, 40);
    const blob = await new Promise((done) => canvas.toBlob(done));
    const { saveMediaBlob } = await import('/js/storage.js');
    await saveMediaBlob('p', 'm', blob);
  });
  await page.reload();
  await page.getByRole('navigation', { name: 'Primary' }).getByRole('button', { name: 'Recipes' }).click();
  const loaded = (locator) => expect.poll(() => locator.evaluate((img) => img.naturalWidth)).toBe(60);
  await loaded(page.locator('.recipe-card img'));
  if (process.env.SHOTS) await page.screenshot({ path: `${process.env.SHOTS}/web-recipes.png`, fullPage: true });
  await page.getByRole('button', { name: 'Open' }).first().click();
  await loaded(page.locator('.recipe-hero img'));
});

test('a recipe opened from far down the list starts at its top, and stays put when redrawn', async ({ page }) => {
  const steps = Array.from({ length: 30 }, (_, n) => `Step number ${n + 1}, with enough words to fill a line or two.`);
  await seedRecipes(page, Array.from({ length: 12 }, (_, n) => localRecipe({ id: `r${n}`, title: `Recipe ${n}`, steps })));
  await page.goto('/?tab=recipes');
  const scrollY = () => page.evaluate(() => window.scrollY);
  await page.getByRole('button', { name: 'Open' }).last().click();
  await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  expect(await scrollY()).toBe(0);
  const more = page.getByRole('button', { name: 'More servings' });
  await page.evaluate(() => window.scrollTo(0, 120));
  await expect.poll(scrollY).toBe(120);
  await more.click();
  expect(await scrollY()).toBe(120);
});
