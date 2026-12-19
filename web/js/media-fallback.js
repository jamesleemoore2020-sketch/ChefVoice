// A recipe photo or video that cannot load (Storage down, offline, deleted) becomes a plain
// tile, as it does on Android (ui/ChefImage.kt), instead of the browser's broken-image icon.

const MEDIA='.community-thumb,.detail-media';

/** The tile for one failed element, or null for an element this does not look after. */
export function fallbackFor(element){
  if(!element?.matches?.(MEDIA))return null;
  const video=element.tagName==='VIDEO';
  const tile=element.ownerDocument.createElement('div');
  tile.className=element.matches('.community-thumb')?'community-photo-placeholder':'detail-media media-unavailable';
  tile.setAttribute('role','img');
  const name=element.getAttribute('alt')||'Recipe media';
  tile.setAttribute('aria-label',`${name}: ${video?'video':'photo'} unavailable`);
  tile.textContent=video?'🎬':'🍽️';
  return tile;
}

/** One listener for everything ever rendered inside `root`; error events do not bubble, so it captures. */
export function installMediaFallback(root){
  root.addEventListener('error',event=>{
    const tile=fallbackFor(event.target);
    if(tile)event.target.replaceWith(tile);
  },true);
}
