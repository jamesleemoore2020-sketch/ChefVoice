import { test, expect, localRecipe, seedRecipes } from './fixtures.mjs';

// The fixtures refuse every request to Storage, which is what a chef sees when it is down.
const url = (name) => `https://firebasestorage.googleapis.com/v0/b/test/o/${name}?alt=media`;

test('a saved recipe shows tiles for a photo and a video that cannot load', async ({ page }) => {
  await seedRecipes(page, [localRecipe({ remoteMedia: [{ type: 'IMAGE', url: url('photo') }, { type: 'VIDEO', url: url('video') }] })]);
  await page.goto('/?tab=recipes');
  await page.getByRole('button', { name: 'Open', exact: true }).first().click();
  await expect(page.getByRole('img', { name: 'Recipe media: photo unavailable' })).toBeVisible();
  await expect(page.getByRole('img', { name: 'Recipe media: video unavailable' })).toBeVisible();
  await expect(page.locator('img.detail-media, video.detail-media')).toHaveCount(0);
});

test('a Community photo that cannot load becomes the no-photo tile and fills the card', async ({ page }) => {
  await page.goto('/?tab=community');
  await expect(page.locator('#main')).toContainText('ChefVoice Community');
  // The feed itself needs Firestore, so put the card's own markup in place.
  await page.evaluate((src) => {
    document.querySelector('#main').insertAdjacentHTML('beforeend',
      `<article class="community-card"><div class="community-photo thumb-wrap"><img class="community-thumb" src="${src}" alt="Test pasta"></div></article>`);
  }, url('hero'));
  const tile = page.getByRole('img', { name: 'Test pasta: photo unavailable' });
  await expect(tile).toHaveClass('community-photo-placeholder');
  expect((await tile.boundingBox()).height).toBeGreaterThan(300);
});
