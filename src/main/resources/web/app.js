const messagesEl = document.getElementById('messages');
const inputEl = document.getElementById('input');
const sendBtn = document.getElementById('send');
const promptsEl = document.getElementById('ai-prompts');

function fmt(md) {
  if (!md) return '';
  let txt = md.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  txt = txt.replace(/\r\n/g, '\n').replace(/\r/g, '\n');
  txt = txt.replace(/\*\*(.*?)\*\*/g, '<b>$1</b>');
  txt = txt.replace(/\*(.*?)\*/g, '<i>$1</i>');
  const lines = txt.split('\n');
  let out = '';
  let inUl = false, inOl = false;
  for (let i = 0; i < lines.length; i++) {
    const raw = lines[i];
    const line = raw.trim();
    if (/^[-*]\s+/.test(line)) {
      if (inOl) { out += '</ol>'; inOl = false; }
      if (!inUl) { out += '<ul>'; inUl = true; }
      out += '<li>' + line.replace(/^[-*]\s+/, '') + '</li>';
    } else if (/^\d+[\.)]\s+/.test(line)) {
      if (inUl) { out += '</ul>'; inUl = false; }
      if (!inOl) { out += '<ol>'; inOl = true; }
      out += '<li>' + line.replace(/^\d+[\.)]\s+/, '') + '</li>';
    } else {
      if (inUl) { out += '</ul>'; inUl = false; }
      if (inOl) { out += '</ol>'; inOl = false; }
      out += (line ? line : '') + '<br>';
    }
  }
  if (inUl) out += '</ul>';
  if (inOl) out += '</ol>';
  // Handle literal \n sequences that may remain
  out = out.replace(/\\n/g, '<br>');
  return out;
}

function addMessage(role, content) {
  const time = new Date().toLocaleTimeString([], {hour: '2-digit', minute: '2-digit'});
  const wrap = document.createElement('div');
  wrap.className = `message ${role === 'user' ? 'user' : 'assistant'}`;
  const ts = document.createElement('div'); ts.className = 'timestamp'; ts.textContent = time;
  const bubble = document.createElement('div'); bubble.className = 'bubble';
  const header = document.createElement('header'); header.textContent = role === 'user' ? 'You' : 'AI';
  const contentEl = document.createElement('div'); contentEl.className = 'content'; contentEl.innerHTML = fmt(content);
  bubble.appendChild(header);
  bubble.appendChild(contentEl);
  wrap.appendChild(ts);
  wrap.appendChild(bubble);
  messagesEl.appendChild(wrap);
  messagesEl.scrollTop = messagesEl.scrollHeight;
}

function setPrompts(suggestions) {
  promptsEl.innerHTML = '';
  suggestions.forEach(s => {
    const btn = document.createElement('button');
    btn.textContent = s;
    btn.addEventListener('click', () => {
      inputEl.value = s;
      inputEl.focus();
    });
    promptsEl.appendChild(btn);
  });
}

sendBtn.addEventListener('click', async () => {
  const text = inputEl.value.trim();
  if (!text) return;
  addMessage('user', text);
  inputEl.value = '';
  try {
    const resp = await fetch('/api/message', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ message: text })
    });
    const data = await resp.json();
    addMessage('assistant', data.reply);
    setPrompts(data.suggestions || []);
  } catch (err) {
    addMessage('assistant', `[Error: ${err.message}]`);
  }
});

// Initial welcome
addMessage('assistant', "Welcome! I am your AI project planner. Let's get started!");
