(()=>{'use strict';
const $=id=>document.getElementById(id),KEY='omi-notes-v1',SEED='omi-gta-v-cheats-v1';
const cheats=[
['Max Health & Armor','Health ও armor পুরো ভরে; গাড়িতে থাকলে repair হয়।','TURTLE','Player'],
['Invincibility','৫ মিনিট damage থেকে বাঁচায়।','PAINKILLER','Player'],
['Weapons & Ammo','সব basic weapons ও ammo দেয়।','TOOLUP','Weapons'],
['Raise Wanted Level','Wanted level এক star বাড়ায়।','FUGITIVE','Police'],
['Lower Wanted Level','Wanted level এক star কমায়।','LAWYERUP','Police'],
['Recharge Special Ability','Special ability meter refill করে।','POWERUP','Player'],
['Fast Run','দ্রুত দৌড়াতে সাহায্য করে।','CATCHME','Player'],
['Fast Swim','দ্রুত সাঁতার কাটতে সাহায্য করে।','GOTGILLS','Player'],
['Parachute','Parachute দেয়।','SKYDIVE','Player'],
['Slow Motion','Game slow motion করে; বারবার দিলে level cycle হয়।','SLOWMO','World'],
['Slow Motion Aim','Aim করার সময় slow motion; level cycle হয়।','DEADEYE','Weapons'],
['Drunk Mode','চরিত্রকে মাতাল অবস্থার মতো করে।','LIQUOR','Fun'],
['Super Jump','অনেক উঁচুতে লাফ দিতে দেয়।','HOPTOIT','Player'],
['Moon Gravity','Gravity কমিয়ে দেয়।','FLOATER','World'],
['Skyfall','আকাশ থেকে freefall শুরু হয়; parachute দেয় না।','SKYFALL','Player'],
['Slidey Cars','গাড়ির grip কমিয়ে slippery করে।','SNOWDAY','Vehicles'],
['Explosive Melee','ঘুষি ও melee attack বিস্ফোরক হয়।','HOTHANDS','Weapons'],
['Explosive Ammo','গুলি বিস্ফোরক হয়ে যায়।','HIGHEX','Weapons'],
['Flaming Ammo','গুলি লাগলে আগুন ধরে।','INCENDIARY','Weapons'],
['Change Weather','আবহাওয়া cycle করে বদলায়।','MAKEITRAIN','World'],
['Spawn BMX','BMX bicycle আনে।','BANDIT','Vehicles'],
['Spawn Buzzard','Buzzard attack helicopter আনে।','BUZZOFF','Vehicles'],
['Spawn Caddy','Golf cart আনে।','HOLEIN1','Vehicles'],
['Spawn Comet','Comet sports car আনে।','COMET','Vehicles'],
['Spawn Duster','Duster crop plane আনে।','FLYSPRAY','Vehicles'],
['Spawn Mallard Stunt Plane','Mallard stunt plane আনে।','BARNSTORM','Vehicles'],
['Spawn PCJ-600','PCJ-600 motorcycle আনে।','ROCKET','Vehicles'],
['Spawn Rapid GT','Rapid GT sports car আনে।','RAPIDGT','Vehicles'],
['Spawn Sanchez','Sanchez dirt bike আনে।','OFFROAD','Vehicles'],
['Spawn Stretch Limo','Stretch limousine আনে।','VINEWOOD','Vehicles'],
['Spawn Trashmaster','Garbage truck আনে।','TRASHED','Vehicles'],
['Spawn Dodo','Dodo seaplane আনে; আগে unlock করতে হয়।','EXTINCT','Vehicles'],
["Spawn Duke O'Death","Duke O'Death আনে; আগে Duel event unlock করতে হয়।",'DEATHCAR','Vehicles'],
['Spawn Kraken','Kraken submarine আনে; আগে unlock করতে হয়।','BUBBLES','Vehicles'],
['Director Mode','Director Mode চালু করে।','JRTALENT','Extra']
];
let notes=[],active='all',deferredInstall=null,toastTimer;
try{notes=JSON.parse(localStorage.getItem(KEY)||'[]');if(!Array.isArray(notes))notes=[]}catch{notes=[]}
{ const preset=cheats.map((c,i)=>({id:'gta-v-'+i,title:c[0],body:c[2],category:c[3],description:c[1],builtin:true})); const have=new Set(notes.filter(n=>n.builtin).map(n=>n.id)); const missing=preset.filter(n=>!have.has(n.id)); if(missing.length){notes=[...missing,...notes];try{localStorage.setItem(KEY,JSON.stringify(notes));localStorage.setItem(SEED,'1')}catch{}} }
const save=()=>{try{localStorage.setItem(KEY,JSON.stringify(notes))}catch{notify('Storage is full. Export a backup.')}};
const notify=msg=>{const t=$('toast');t.textContent=msg;t.classList.add('show');clearTimeout(toastTimer);toastTimer=setTimeout(()=>t.classList.remove('show'),1900)};
const esc=s=>String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
async function copy(text){try{await navigator.clipboard.writeText(text);notify('Code copied!')}catch{const a=document.createElement('textarea');a.value=text;document.body.append(a);a.select();try{document.execCommand('copy');notify('Code copied!')}catch{notify('Copy failed')}a.remove()}}
function render(){const q=$('searchInput').value.trim().toLowerCase();const visible=cheats.filter(c=>c.join(' ').toLowerCase().includes(q));$('cheatRows').innerHTML=visible.map(c=>'<tr><td>'+esc(c[0])+'<small>'+esc(c[1])+'</small></td><td><div class="codebox"><span>'+esc(c[2])+'</span><button class="copy-btn" data-cheat="'+esc(c[2])+'">Copy</button></div></td></tr>').join('');$('cheatCount').textContent=visible.length+' cheats';const shown=notes.filter(n=>!n.builtin&&(!q||(n.title+' '+n.body+' '+n.category).toLowerCase().includes(q)));$('noteCount').textContent=shown.length+' notes';$('notesList').innerHTML=shown.map(n=>'<article class="note" data-id="'+esc(n.id)+'"><h2>'+esc(n.title||'Untitled note')+'</h2><pre>'+esc(n.body)+'</pre><div class="note-actions"><button class="copy-btn" data-action="copy">Copy</button><button class="small-btn" data-action="edit">Edit</button><button class="small-btn" data-action="delete">Delete</button></div></article>').join('');$('emptyState').hidden=shown.length>0;$('filters').hidden=true}
$('cheatRows').addEventListener('click',e=>{const b=e.target.closest('[data-cheat]');if(b)copy(b.dataset.cheat)});
$('noteForm').addEventListener('submit',e=>{e.preventDefault();const body=$('bodyInput').value.trim();if(!body)return;notes.unshift({id:Date.now().toString(36)+Math.random().toString(36).slice(2,7),title:$('titleInput').value.trim(),body,category:$('categoryInput').value.trim()});save();e.target.reset();active='all';render();notify('Note saved')});
$('searchInput').addEventListener('input',render);
$('filters').addEventListener('click',e=>{const b=e.target.closest('[data-filter]');if(b){active=b.dataset.filter;render()}});
$('notesList').addEventListener('click',e=>{const b=e.target.closest('[data-action]');if(!b)return;const card=b.closest('.note'),id=card.dataset.id,n=notes.find(x=>x.id===id);if(!n)return;if(b.dataset.action==='copy')copy(n.body);if(b.dataset.action==='delete'&&confirm('Delete this note?')){notes=notes.filter(x=>x.id!==id);save();render();notify('Note deleted')}if(b.dataset.action==='edit'){const title=prompt('Note title:',n.title);if(title===null)return;const body=prompt('Note content:',n.body);if(body===null)return;if(!body.trim()){notify('Content cannot be empty');return}const category=prompt('Category:',n.category);if(category===null)return;Object.assign(n,{title:title.trim(),body:body.trim(),category:category.trim()});save();render();notify('Note updated')}});
$('copyAllBtn').addEventListener('click',()=>{if(!notes.length)return notify('Nothing to copy');copy(notes.map(n=>n.body).join('\n'))});
$('exportBtn').addEventListener('click',()=>{const blob=new Blob([JSON.stringify({app:'Omi Notes',version:1,notes},null,2)],{type:'application/json'}),url=URL.createObjectURL(blob),a=document.createElement('a');a.href=url;a.download='omi-notes-backup.json';a.click();URL.revokeObjectURL(url);notify('Backup exported')});
$('importBtn').addEventListener('click',()=>$('importFile').click());
$('importFile').addEventListener('change',async e=>{const f=e.target.files[0];if(!f)return;try{const data=JSON.parse(await f.text()),incoming=Array.isArray(data)?data:data.notes;if(!Array.isArray(incoming))throw Error();if(!confirm('Import '+incoming.length+' notes? Existing notes will be kept.'))return;const valid=incoming.filter(n=>n&&typeof n.body==='string').map(n=>({id:Date.now().toString(36)+Math.random().toString(36).slice(2),title:String(n.title||''),body:n.body,category:String(n.category||'')}));notes=[...valid,...notes];save();render();notify('Backup imported')}catch{notify('Invalid backup file')}finally{e.target.value=''}});
window.addEventListener('beforeinstallprompt',e=>{e.preventDefault();deferredInstall=e;$('installBtn').hidden=false});
$('installBtn').addEventListener('click',async()=>{if(!deferredInstall)return;deferredInstall.prompt();await deferredInstall.userChoice;deferredInstall=null;$('installBtn').hidden=true});
if('serviceWorker'in navigator&&location.protocol.startsWith('http'))window.addEventListener('load',()=>navigator.serviceWorker.register('./sw.js').catch(()=>{}));
render();
})();