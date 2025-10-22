// Simple SPA: login first, then file manager
let token = null;
let currentUser = null;

function showLogin(ok){
  document.getElementById('loginBox').classList.toggle('hidden', ok);
  document.getElementById('filesBox').classList.toggle('hidden', !ok);
  if (ok) document.getElementById('currentUser').textContent = currentUser;
}

document.getElementById('btnLogin').addEventListener('click', async ()=>{
  const u = document.getElementById('loginUser').value;
  const p = document.getElementById('loginPass').value;
  const res = await fetch('/api/auth', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body:`username=${encodeURIComponent(u)}&password=${encodeURIComponent(p)}`});
  const json = await res.json();
  if (json.token){ token = json.token; currentUser = u; showLogin(true); document.getElementById('loginOut').textContent = 'Autenticado'; } else { document.getElementById('loginOut').textContent = 'Credenciales inválidas'; }
});

document.getElementById('btnRegister').addEventListener('click', async ()=>{
  const u = document.getElementById('loginUser').value;
  const p = document.getElementById('loginPass').value;
  const res = await fetch('/api/register', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body:`username=${encodeURIComponent(u)}&password=${encodeURIComponent(p)}`});
  const json = await res.json();
  document.getElementById('loginOut').textContent = json.created ? 'Usuario creado' : 'No se creó (ya existe)';
});

document.getElementById('btnLogout').addEventListener('click', ()=>{ token=null; currentUser=null; showLogin(false); document.getElementById('loginOut').textContent='Sesión cerrada'; });

// Files operations use token param where applicable
document.getElementById('btnCreateFile').addEventListener('click', async ()=>{
  const content = document.getElementById('fileContent').value;
  if (!token) { document.getElementById('filesOut').textContent='Debe iniciar sesión'; return; }
  const res = await fetch('/api/storeFile', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body:`owner=${encodeURIComponent(currentUser)}&token=${encodeURIComponent(token)}&content=${encodeURIComponent(content)}`});
  const json = await res.json();
  document.getElementById('filesOut').textContent = json.id ? ('Creado: '+json.id) : JSON.stringify(json);
});

document.getElementById('btnListFiles').addEventListener('click', async ()=>{
  if (!token) { document.getElementById('filesOut').textContent='Debe iniciar sesión'; return; }
  const res = await fetch('/api/listFiles?owner='+encodeURIComponent(currentUser));
  const json = await res.json();
  document.getElementById('filesOut').textContent = JSON.stringify(json, null, 2);
});

document.getElementById('btnDownload').addEventListener('click', async ()=>{
  const id = document.getElementById('fileId').value;
  const res = await fetch('/api/download?id='+encodeURIComponent(id));
  if (res.status===200){ const blob = await res.blob(); const text = await blob.text(); document.getElementById('fileContentOut').textContent = text; }
  else document.getElementById('fileContentOut').textContent = 'No encontrado';
});

document.getElementById('btnUpdate').addEventListener('click', async ()=>{
  const id = document.getElementById('fileId').value;
  const content = document.getElementById('fileContent').value;
  if (!token) { document.getElementById('fileContentOut').textContent='Debe iniciar sesión'; return; }
  const res = await fetch('/api/updateFile', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body:`id=${encodeURIComponent(id)}&content=${encodeURIComponent(content)}&token=${encodeURIComponent(token)}`});
  const json = await res.json(); document.getElementById('fileContentOut').textContent = JSON.stringify(json);
});

document.getElementById('btnDelete').addEventListener('click', async ()=>{
  const id = document.getElementById('fileId').value;
  if (!token) { document.getElementById('fileContentOut').textContent='Debe iniciar sesión'; return; }
  const res = await fetch('/api/deleteFile', {method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body:`id=${encodeURIComponent(id)}&token=${encodeURIComponent(token)}`});
  const json = await res.json(); document.getElementById('fileContentOut').textContent = JSON.stringify(json);
});

// Initialize view
showLogin(false);
