// Optional DOM integration checks: npm install --no-save jsdom
// Uses the real Recipes-list code (recipesTemplate/bindRecipes) with simulated
// cloud/storage endpoints, mirroring cook-wizard.dom.mjs's slicing approach.
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {createRequire} from 'node:module';
import vm from 'node:vm';

const require=createRequire(import.meta.url);
const {JSDOM}=require(process.env.COOK_TEST_MODULES?`${process.env.COOK_TEST_MODULES}/jsdom`:'jsdom');
const source=readFileSync(new URL('../js/app.js',import.meta.url),'utf8');
const dom=new JSDOM('<main id="main"></main>',{url:'http://localhost',runScripts:'outside-only'});
const w=dom.window;const document=w.document;

const collectionHelpers=await import('../js/collections.js');
const {recipeMatches}=await import('../js/recipe-search.js');

let stored=[];let deletedAudioIds=[];let deletedMediaRecipeIds=[];let deleteCloudCalls=[];let inspectCalls=[];
let inspectResponses={};// id -> {exists,authorId} to resolve with, or an Error to throw
let confirmResult=true;let confirmCalls=0;
let openedShoppingList=0;let cookedRecipeIds=[];

Object.assign(w,{
  escapeHtml:x=>String(x??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c])),
  cloud:{user:null,recipes:[],bookmarks:new Set(),api:{
    deleteChefVoiceRecipe:async id=>{deleteCloudCalls.push(id);},
    inspectRecipeForMutation:async id=>{
      inspectCalls.push(id);
      const r=inspectResponses[id];
      if(r instanceof Error)throw r;
      return r||{exists:true,authorId:''};
    }
  }},
  saveRecipes:x=>{stored=x;},
  announce:()=>{},
  deleteAudioBlob:async id=>{deletedAudioIds.push(id);},
  deleteRecipeMedia:async r=>{deletedMediaRecipeIds.push(r?.id);},
  confirm:()=>{confirmCalls++;return confirmResult;},
  // The list also draws the shopping shortcut and the collection chips. The real collection
  // helpers are used rather than stubs, so the chips here filter exactly as the app does.
  ...collectionHelpers,
  recipeMatches,
  saveCollections:()=>{},
  openShoppingList:()=>{openedShoppingList++;},
  openCookAlong:recipe=>{cookedRecipeIds.push(recipe?.id);},
  openRecipe:()=>{},
  openCommunityRecipe:()=>{},
  // Private backup (audit F11): the offer is drawn by the list; restoring is not this test's.
  restoreRecipes:()=>{restoreCalls.push('restore');},
  dismissRestoreOffer:()=>{restoreCalls.push('not now');}
});
let restoreCalls=[];

// savedCookbookTemplate..bindRecipes is one contiguous block, and every one of those
// templates is reached from recipesTemplate. publishLocalRecipe/unpublishLocalRecipe are
// pulled in too (unavoidable, mid-block) but never invoked here, so their own free variables
// (cloudRecipesRemaining, showPaywall, etc.) are never dereferenced.
const start=source.indexOf('function savedCookbookTemplate(){');
const end=source.indexOf('// ---- Second Pass (ChefVoice Review)',start);
assert.ok(start>0&&end>start,'savedCookbookTemplate..bindRecipes block found in app.js');
const recipesSection=source.slice(start,end);
vm.runInContext(`const main=document.querySelector('#main');let recipes=[];
let collections=[];let activeCollectionId='';let shoppingItems=[];let overlayScreen='';
let backup={inFlightId:'',accountRecipes:[],restoring:false,restoreStatus:'',dismissedAt:0};
${recipesSection}
function render(){main.innerHTML=recipesTemplate();bindRecipes();}`,dom.getInternalVMContext());

const run=code=>vm.runInContext(code,dom.getInternalVMContext());
const get=s=>{const e=document.querySelector(s);assert.ok(e,`exists: ${s}`);return e;};
const click=s=>get(s).click();
let checks=0;const check=(condition,message)=>{assert.ok(condition,message);checks++;};
const tick=()=>new Promise(resolve=>setImmediate(resolve));

// A never-published recipe that ran ChefVoice Review (post-save, or the Cook
// wizard's capture-time review) has session audio uploaded to private Cloud
// Storage under its own id. Deleting it locally while signed out must still
// delete it locally, but cannot reach the cloud to clean up that Storage prefix.
run("recipes=[{id:'r1',title:'Draft soup',isPublic:false,sessionAudio:{stored:true}}];cloud.user=null;render();");
click('[data-delete-recipe="r1"]');
await tick();
check(deleteCloudCalls.length===0,'signed out: no cloud cleanup attempted');
check(stored.every(r=>r.id!=='r1'),'signed out: recipe is still removed locally');
check(deletedAudioIds.includes('r1'),'signed out: local audio cleanup still runs');

// Signed in, unpublished, with stored session audio: the orphan case
// PWA_ORPHANED_AUDIO_CLEANUP_0.5.3 closes. The delete-cloud callable must fire
// (fire-and-forget, no preflight/confirm -- there is no Firestore doc to check
// ownership against), and the local delete must still complete as before.
run("recipes=[{id:'r2',title:'Draft soup 2',isPublic:false,sessionAudio:{stored:true}}];cloud.user={uid:'chef-1'};render();");
click('[data-delete-recipe="r2"]');
await tick();
check(deleteCloudCalls.includes('r2'),'unpublished + stored session audio + signed in triggers cloud cleanup');
check(!inspectCalls.includes('r2'),'never-published orphan cleanup skips the ownership preflight entirely');
check(stored.every(r=>r.id!=='r2'),'recipe is still removed locally');
check(deletedAudioIds.includes('r2')&&deletedMediaRecipeIds.includes('r2'),'local audio/media cleanup still runs');

// Signed in, unpublished, but no session audio was ever stored: nothing to
// clean up in Cloud Storage, so the callable must not be called.
run("recipes=[{id:'r3',title:'No audio soup',isPublic:false}];cloud.user={uid:'chef-1'};render();");
click('[data-delete-recipe="r3"]');
await tick();
check(!deleteCloudCalls.includes('r3'),'no stored session audio: no cloud cleanup attempted');

// Signed in as the owner, published: "Delete" (the button relabels away from
// "Delete local" for any cloud-backed recipe) must run the real ownership
// preflight, then permanently delete the Community/cloud recipe, then clean up
// locally -- this is the gap this fix closes.
inspectResponses.r4={exists:true,authorId:'chef-1'};
run("recipes=[{id:'r4',title:'Published soup',isPublic:true,sessionAudio:{stored:true}}];cloud.user={uid:'chef-1'};render();");
check(get('[data-delete-recipe="r4"]').textContent==='Delete','published recipe button reads "Delete", not "Delete local"');
click('[data-delete-recipe="r4"]');
await tick();
check(inspectCalls.includes('r4'),'published + owned: ownership preflight runs before deleting');
check(deleteCloudCalls.includes('r4'),'published + owned + confirmed: real cloud deletion runs');
check(stored.every(r=>r.id!=='r4'),'recipe is removed locally after cloud deletion succeeds');
check(deletedAudioIds.includes('r4')&&deletedMediaRecipeIds.includes('r4'),'local audio/media cleanup still runs');

// Published, but signed out: there is no session to run the preflight or the
// delete callable as, so the recipe must be left completely alone rather than
// silently stripping only the local copy and stranding the cloud original.
run("recipes=[{id:'r5',title:'Published, signed out',isPublic:true}];cloud.user=null;render();");
click('[data-delete-recipe="r5"]');
await tick();
check(!inspectCalls.includes('r5')&&!deleteCloudCalls.includes('r5'),'published + signed out: no cloud calls attempted');
check(run("recipes.some(r=>r.id==='r5')"),'published + signed out: local copy is kept, not deleted');
check(get('[data-recipe-status="r5"]').textContent.includes('Sign in'),'published + signed out: status asks the chef to sign in');

// Published, signed in, but the chef cancels the confirmation: nothing happens
// at all, not even local cleanup -- "This cannot be undone" has to mean it.
confirmResult=false;
run("recipes=[{id:'r6',title:'Published, cancelled',isPublic:true}];cloud.user={uid:'chef-1'};render();");
click('[data-delete-recipe="r6"]');
await tick();
check(confirmCalls>0,'published: a confirmation prompt is shown before deleting');
check(!inspectCalls.includes('r6')&&!deleteCloudCalls.includes('r6'),'cancelled confirm: no cloud calls attempted');
check(run("recipes.some(r=>r.id==='r6')"),'cancelled confirm: recipe is kept, not deleted');
check(get('[data-delete-recipe="r6"]').disabled===false,'cancelled confirm: button stays enabled');
confirmResult=true;

// Published, signed in, but the live cloud doc belongs to a different account
// (e.g. a stale local cache from a previous sign-in on this device/browser):
// must refuse to delete rather than destroying someone else's recipe.
inspectResponses.r7={exists:true,authorId:'chef-1'};
run("recipes=[{id:'r7',title:'Owned by someone else',isPublic:true}];cloud.user={uid:'chef-2'};render();");
click('[data-delete-recipe="r7"]');
await tick();
check(!deleteCloudCalls.includes('r7'),'authorId mismatch: cloud deletion is never called');
check(run("recipes.some(r=>r.id==='r7')"),'authorId mismatch: recipe is kept, not deleted');
check(get('[data-recipe-status="r7"]').textContent.includes('different ChefVoice account'),'authorId mismatch: status explains why');
check(get('[data-delete-recipe="r7"]').disabled===false,'authorId mismatch: button is re-enabled after the check');

// A recipe that was published and later unpublished keeps its authorId (only
// isPublic flips back to false), and its Firestore doc/Storage media can still
// exist -- it must go through the same cloud-aware path as a currently-public one.
inspectResponses.r8={exists:true,authorId:'chef-1'};
run("recipes=[{id:'r8',title:'Unpublished after publishing',isPublic:false,authorId:'chef-1'}];cloud.user={uid:'chef-1'};render();");
click('[data-delete-recipe="r8"]');
await tick();
check(deleteCloudCalls.includes('r8'),'previously-published (authorId set, isPublic false) still triggers real cloud deletion');
check(stored.every(r=>r.id!=='r8'),'recipe is removed locally after cloud deletion succeeds');

// Published locally, but the live cloud doc is already gone (e.g. deleted from
// another device): the callable is skipped as unnecessary, and the local copy
// is still cleaned up, exactly like Android's "already absent" branch.
inspectResponses.r9={exists:false,authorId:''};
run("recipes=[{id:'r9',title:'Already gone from cloud',isPublic:true}];cloud.user={uid:'chef-1'};render();");
click('[data-delete-recipe="r9"]');
await tick();
check(inspectCalls.includes('r9'),'already-absent: the preflight still runs');
check(!deleteCloudCalls.includes('r9'),'already-absent: the delete callable is skipped, nothing left to clean up');
check(stored.every(r=>r.id!=='r9'),'already-absent: local copy is still removed');

// The ownership preflight itself fails (e.g. a transient network/permission
// error): the local copy must be kept rather than guessing.
inspectResponses.r10=new Error('Missing or insufficient permissions.');
run("recipes=[{id:'r10',title:'Preflight failed',isPublic:true}];cloud.user={uid:'chef-1'};render();");
click('[data-delete-recipe="r10"]');
await tick();
check(!deleteCloudCalls.includes('r10'),'preflight error: delete callable is never called');
check(run("recipes.some(r=>r.id==='r10')"),'preflight error: local copy is kept, not deleted');
check(get('[data-recipe-status="r10"]').textContent.includes('insufficient permissions'),'preflight error: the underlying error message is surfaced');
check(get('[data-delete-recipe="r10"]').disabled===false,'preflight error: button is re-enabled');

// A recipe uploading to the chef's account (audit F11) is not deleted mid-backup: the backup's
// last write could put back what the delete removed. It says so, and nothing happens.
inspectResponses.r11={exists:true,authorId:'chef-1'};
run("recipes=[{id:'r11',title:'Backing up',isPublic:false,authorId:'chef-1'}];cloud.user={uid:'chef-1'};backup.inFlightId='r11';render();");
click('[data-delete-recipe="r11"]');
await tick();
check(!inspectCalls.includes('r11')&&!deleteCloudCalls.includes('r11'),'mid-backup: no cloud calls');
check(run("recipes.some(r=>r.id==='r11')"),'mid-backup: the recipe is kept');
check(get('[data-recipe-status="r11"]').textContent.includes('backing up right now'),'mid-backup: the status says why');
run("backup.inFlightId='';");

// ---- What the account holds that this browser does not (audit F11) ----------

run("recipes=[{id:'here',title:'Here'}];cloud.user={uid:'chef-1'};backup.accountRecipes=[{id:'a1',title:'Stew',updatedAt:30},{id:'a2',title:'Bread',updatedAt:20}];render();");
check(get('#restoreOffer').textContent.includes("2 recipes in your account aren't in this browser"),'the list offers the account\'s recipes');
check(get('#restoreOffer').textContent.includes('Wi-Fi is best'),'and says the audio comes back too');
click('#restoreOfferGo');click('#restoreOfferLater');
check(restoreCalls.join()==='restore,not now','Restore and Not now do what they say');
run("backup.dismissedAt=30;render();");
check(!document.querySelector('#restoreOffer'),'put off, it stays away');
run("backup.accountRecipes=[...backup.accountRecipes,{id:'a3',title:'Soup',updatedAt:31}];render();");
check(get('#restoreOffer').textContent.includes('3 recipes'),'until the account has something newer');
run("backup.restoring=true;backup.restoreStatus='Restoring 2 of 3…';render();");
check(get('#restoreOffer').textContent.includes('Restoring 2 of 3…')&&!document.querySelector('#restoreOfferGo'),'while restoring it shows progress, not buttons');
run("backup.restoring=false;cloud.user=null;render();");
check(!document.querySelector('#restoreOffer'),'signed out, there is no account to offer from');
run("backup={inFlightId:'',accountRecipes:[],restoring:false,restoreStatus:'',dismissedAt:0};");

// ---- The list chrome: shopping shortcut, collection chips, Cook ------------

run("recipes=[{id:'c1',title:'Sunday pasta',steps:['Boil water']},{id:'c2',title:'Camp bread',steps:[]}];cloud.user=null;collections=[];activeCollectionId='';shoppingItems=[];render();");
check(get('#openShopping').textContent==='🛒 Shopping list','empty list: the shortcut says nothing about a count');
run("shoppingItems=[{id:'s1',checked:false},{id:'s2',checked:true},{id:'s3',checked:false}];render();");
check(get('#openShopping').textContent.includes('2 to buy'),'the shortcut counts only what is still to buy');
click('#openShopping');
check(openedShoppingList===1,'the shortcut opens the shopping list');

// A recipe with no method steps has nothing to cook along to, so it is not offered.
check(!!document.querySelector('[data-cook-recipe="c1"]'),'a recipe with steps offers Cook');
check(!document.querySelector('[data-cook-recipe="c2"]'),'a recipe with no steps does not offer Cook');
click('[data-cook-recipe="c1"]');
check(cookedRecipeIds.length===1&&cookedRecipeIds[0]==='c1','Cook opens the cook-along for that recipe');

run("collections=createCollection([],'Weeknight').collections;collections=setRecipeInCollection(collections,collections[0].id,'c1',true);render();");
check([...document.querySelectorAll('[data-collection]')].length===2,'All recipes plus one collection chip');
check(get('[data-collection=""]').classList.contains('active'),'the whole library is the chip selected by default');
check(!document.querySelector('#deleteCollection'),'no delete button while the whole library is shown');
run("activeCollectionId=collections[0].id;render();");
check([...document.querySelectorAll('[data-open-recipe]')].map(b=>b.dataset.openRecipe).join()==='c1','a collection shows only its own recipes');
check(get('#deleteCollection').textContent.includes('Weeknight'),'the active collection can be deleted by name');
// Filtering into an empty collection must not read as "you have no recipes".
run("collections=setRecipeInCollection(collections,collections[0].id,'c1',false);render();");
check(get('.empty').textContent.includes('Nothing in this collection yet'),'an empty collection says so, not that the library is empty');
run("recipes=[];activeCollectionId='';render();");
check(get('.empty').textContent.includes('No saved recipes yet'),'an empty library still says so');

console.log(`${checks} Recipes list DOM checks passed.`);
dom.window.close();
