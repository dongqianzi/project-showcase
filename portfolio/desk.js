const $=id=>document.getElementById(id)
const apps=['我的简介','作品集','课序','栖居','贪吃蛇','记忆翻牌','GitHub']
const urls=[null,'gallery.html','campus/','home/',null,null,'https://github.com/dongqianzi/project-showcase']
const shapes=[
'<path fill="silver" d="M2 1H18V14H2zM1 15H19V18H1z"/><path fill="teal" d="M4 3H16V12H4z"/><path d="M6 9L10 5M8 10L12 6M4 16H10" stroke="white"/>',
'<path fill="#ffc330" d="M1 4H8L10 6H18V17H1Z"/><path fill="white" d="M4 8V3H16V9"/><path fill="#ffeb73" d="M1 17L3 8H19L17 17Z"/>',
'<path fill="#3077cf" d="M2 4L14 1L18 4V18H5L2 15Z"/><path fill="white" d="M3 4L14 2L17 4L5 6ZM6 7H18V18H6Z"/><path stroke="navy" d="M8 10H16M8 12H16M8 14H13"/>',
'<path fill="#fff0bb" d="M3 8H17V18H3Z"/><path fill="#fa5240" d="M1 9L10 1L19 9H16L10 5L4 9Z"/><path fill="#59beeb" d="M5 10H9V14H5ZM11 11H15V18H11Z"/>',
'<path fill="#6eef38" d="M1 6H8V10H5V14H13V10H11V4H19V10H17V18H1Z"/><path d="M13 6H14M16 6H17"/><path fill="red" d="M2 1H6V5H2Z"/>',
'<path fill="#546eff" d="M1 2H12V16H1Z"/><path fill="white" d="M7 5H18V19H7Z"/><path fill="red" stroke="none" d="M9 10L11 8L13 10L15 8L17 10V12L13 16L9 12Z"/>',
'<path fill="navy" d="M1 3H19V17H1Z"/><path stroke="lime" fill="none" d="M4 7L7 10L4 13M9 13H15"/>',
'<path fill="#ffdf46" d="M1 6L10 1L19 6L10 11Z"/><path fill="#457afa" d="M1 6L10 11V19L1 14Z"/><path fill="#24bd73" d="M19 6L10 11V19L19 14Z"/>'
]
const icon=i=>'<svg aria-hidden="true" viewBox="0 0 20 20" stroke="#111" shape-rendering="crispEdges">'+shapes[i===-1?7:i>=7?i+1:i]+'</svg>'
function link(i,desc=''){
 if(i===20||i===23)return '<a class="'+(desc?'file':'external')+'" href="'+urls[i]+'" target="_blank" rel="noopener noreferrer">'+icon(i)+'<span>'+apps[i]+' ↗'+(desc?'<small>'+desc+'</small>':'')+'</span></a>'
 const tag=urls[i]?'a':'button'
 return '<'+tag+(urls[i]?' href="'+urls[i]+'"':' data-id="'+i+'"')+(desc?' class="file"':'')+'>'+icon(i)+'<span>'+apps[i]+(desc?'<small>'+desc+'</small>':'')+'</span></'+tag+'>'
}
apps.push('我的电脑','画图','探雷','计算器')
shapes.push(shapes[0].replace('teal','royalblue'),
 '<path fill="white" d="M2 2H16V18H2Z"/><path fill="#ffae38" d="M5 16L6 12L16 2L19 5L9 15Z"/><path stroke="red" d="M4 6H10M4 8H7"/>',
 '<path stroke-width="2" d="M1 10H19M10 1V19M3 3L17 17M17 3L3 17"/><circle cx="10" cy="10" r="6"/><path stroke="white" d="M7 8H10M7 9H9"/>',
 '<path fill="#ccc" d="M3 1H17V19H3Z"/><path fill="#aacc77" d="M5 3H15V7H5Z"/><path stroke-dasharray="2 2" stroke-width="2" d="M5 10H15M5 13H15M5 16H15"/>')
const menu=$('menu'),opened=new Map()
apps.push('泊岸酒店')
urls[11]='hotel/'
shapes.push('<path fill="#ffdc91" d="M2 6H18V19H2Z"/><path fill="#cc5037" d="M1 6L4 2H16L19 6Z"/><path stroke="navy" stroke-width="2" stroke-dasharray="2 2" d="M5 9H16M5 12H16"/><path fill="teal" d="M8 15H12V19H8Z"/>')
apps.push('记事本','日历','终端','消砖块','数字合并','显示设置','回收站','成长轨迹')
const glyphs=['M5 6h10M5 9h10M5 12h8','M4 6h12M7 9h6v4H7Z','M5 6l4 4-4 4M10 14h5','M4 6h12M5 9h7M8 15h6','M10 5v10M5 10h10','M5 9h10M8 5v10','M4 6h12M7 8v7M10 8v7M13 8v7','M5 14l4-6 3 3 4-6']
glyphs.forEach((d,i)=>shapes.push('<path fill="'+['#fff8b4','#fff','#09142c','#ff8057','#ffc746','#b2e4ff','#cee','#b7efae'][i]+'" d="M2 2H18V18H2Z"/><path stroke="'+(i===2?'lime':'navy')+'" fill="none" stroke-width="2" d="'+d+'"/>'))
apps.push('未央')
urls[20]='https://hiweiyang.top/'
shapes.push('<path fill="#281d68" d="M1 2H19V18H1Z"/><path stroke="none" fill="#f5d9ff" d="M11 4L13 9L17 10L13 12L11 16L9 12L5 10L9 9Z"/><path stroke="white" d="M4 4v3M3 5h3"/>')
apps.push('AI 创作室','建筑作品集')
urls.push('ai.html','architecture.html')
shapes.push(shapes[21].replace('#281d68','#b33176'),shapes[3].replace('#fa5240','#daa260'))
apps.push('断潮令')
urls[23]='tide/index.html'
shapes.push('<path fill="#103855" d="M1 1H19V19H1Z"/><path fill="#ffc56d" d="M3 13H17L14 17H6Z"/><path fill="#ec6648" d="M10 3L4 11H10Z"/><path fill="#fff2bf" d="M11 5V11H16Z"/>')
const shortcuts=[7,0,1,2,3,11,21,22,23,6,17,12,13,14,18,8,10,4,5,9,15,16,19,20]
menu.innerHTML=$('icons').innerHTML=shortcuts.map(i=>link(i)).join('')
$('start').insertAdjacentHTML('afterbegin',icon(-1))
let active,z=2,theme=0
function front(w){
 if(active!==w)active?.pause()
 active=w
 for(const item of opened.values()){
  item.win.classList.toggle('inactive',w!==item)
  item.task.classList.toggle('on',w===item)
 }
 if(w){w.win.hidden=false;w.win.style.zIndex=++z}
}
function hide(w,remove=false){
 w.pause();w.win.hidden=true
 if(remove){w.stop?.();w.win.remove();w.task.remove();opened.delete(w.id)}
 if(active===w)front([...opened.values()].filter(x=>!x.win.hidden).sort((a,b)=>b.win.style.zIndex-a.win.style.zIndex)[0])
}
function openApp(id){
 if(id===6||id===20||id===23)return window.open(urls[id],'_blank','noopener')
 if(opened.has(id))return front(opened.get(id))
 const win=$('frame').content.firstElementChild.cloneNode(true)
 const find=s=>win.querySelector('.'+s)
 const content=find('content'),bar=find('bar'),task=document.createElement('button')
 const w={id,win,task,pause(){if(id===4&&$('play')?.textContent==='暂停')$('play').click()}}
 opened.set(id,w)
 document.body.append(win)
 task.className='task';task.title=apps[id];$('tasks').append(task)
 find('title').innerHTML=task.innerHTML=icon(id)+'<span>'+apps[id]+'</span>'
 win.setAttribute('aria-label',apps[id])
 win.dataset.app=id
 if(!urls[id]&&innerWidth>850&&innerHeight>740){
  const offset=[0,34,-38,60,-60][(opened.size-1)%5]
  win.style.left='calc(50% + '+offset+'px)'
  win.style.top='calc(50% - 18px + '+offset+'px)'
 }
 front(w)
 win.onpointerdown=()=>{if(w!==active)front(w)}
 task.onclick=()=>active===w?hide(w):front(w)
 find('mini').onclick=()=>hide(w)
 find('closeWin').onclick=()=>hide(w,true)
 find('max').onclick=()=>{
  const full=win.classList.toggle('full')
  find('max').setAttribute('aria-label',full?'还原':'最大化')
  find('max').textContent=full?'◱':'□'
 }
 bar.ondblclick=e=>{if(!e.target.closest('button'))find('max').click()}
 let drag
 bar.onpointerdown=e=>{
  if(e.target.closest('button')||win.classList.contains('full'))return
  drag=[e.clientX-win.offsetLeft,e.clientY-win.offsetTop]
  bar.setPointerCapture(e.pointerId)
 }
 bar.onpointermove=e=>{
  if(!drag)return
  const x=win.offsetWidth/2,y=win.offsetHeight/2
  win.style.left=Math.max(x,Math.min(innerWidth-x,e.clientX-drag[0]))+'px'
  win.style.top=Math.max(y,Math.min(innerHeight-y-38,e.clientY-drag[1]))+'px'
 }
 bar.onpointerup=e=>{
  if(!drag||innerWidth<800)return
  if(e.clientX<14||e.clientX>innerWidth-14){
   Object.assign(win.style,{width:'50vw',height:'calc(100dvh - 38px)',left:e.clientX<14?'25%':'75%',top:'calc(50% - 19px)'})
  }else if(e.clientY<10)find('max').click()
 }
 bar.onlostpointercapture=()=>drag=null
 find('status').textContent=['作品导航 · 未央和断潮令在新窗口打开','项目介绍与技术细节','模拟批改 · 虚构数据','模拟设备 · 本地数据','方向键或滑动控制','找出 8 对相同的图标','','浏览桌面程序和项目资料','本地画布 · 关闭前请保存','首步安全 · 右键或切换标记','标准模式','酒店管理系统 · 重做版 · 浏览器模拟'][id] || apps[id]
 if(urls[id]){
  win.classList.add('viewer')
  content.innerHTML='<iframe title="'+apps[id]+'" src="'+urls[id]+'"></iframe>'
  find('tools').insertAdjacentHTML('beforeend','<a target="_blank" rel="noopener" href="'+urls[id]+'">独立打开 ↗</a>')
  content.firstChild.onload=()=>{
   const frameDoc=content.firstChild.contentDocument
   if(!frameDoc)return
   frameDoc.addEventListener('pointerdown',()=>front(w))
   frameDoc.addEventListener('click',e=>{
    const a=e.target.closest('a[href]')
    if(!a||a.target||e.metaKey||e.ctrlKey)return
    const to=new URL(a.href)
    if(to.origin!==location.origin||to.hash)return
    const index=urls.findIndex(u=>u&&new URL(u,location.href).pathname===to.pathname)
    if(to.pathname===new URL('./',location.href).pathname||index===1){
     e.preventDefault();openApp(1)
    }else if([2,3,11,21,22].includes(index)){
     e.preventDefault();openApp(index)
    }
   })
  }
 }else if(id===0){
 content.innerHTML='<div class="intro"><div class="art">Portfolio<small>DESKTOP</small></div><article><h1>东子</h1><b>建筑学 × 计算机科学</b><p>从建筑空间到软件交互，我关注人在其中的体验。</p>'+link(20,'AI 角色平台 · 长期记忆探索 · 早期体验')+link(2,'校园作业管理 · Java / Spring Boot')+link(3,'智能家居控制 · Vue 3 / JavaScript')+link(11,'酒店管理系统 · Python / SQLite')+link(21,'AI 创作室')+link(22,'建筑作品集')+link(23,'双路策略游戏 · Canvas')+'<div class="links"><a class="raised" data-id="1" href="gallery.html">查看作品集</a><a class="raised" href="'+urls[6]+'">GitHub 源码</a></div></article></div>'
 }else if(id===4)snake(content,w)
 else if(id===5)memory(content)
 else if(id===7)explorer(content)
 else if(id===8)paint(content)
 else if(id===9)mines(content)
 else if(id===10)calculator(content)
 else extra(w,content)
 if(id>=12)find('status').textContent=apps[id]+' · 东子桌面 3.0'
 if(!id)content.querySelector('.links').insertAdjacentHTML('beforeend','<button data-id="19">成长轨迹</button>')
}
$('reveal').onclick=()=>{for(const w of opened.values())hide(w)}
function wallpaper(){
 const colors=['#008080',...['citywide','mountain','night','dusk'].map(n=>'url('+n+'.svg) center / cover')]
 theme=(theme+1)%colors.length;document.body.style.background=colors[theme];try{localStorage.setItem("dz.theme",theme)}catch{}
}
document.onclick=e=>{
 const start=e.target.closest('#start')
 menu.hidden=start?!menu.hidden:true
 $('start').setAttribute('aria-expanded',!menu.hidden)
 if(e.target.closest('.color'))wallpaper()
 const item=e.target.closest('[data-id],#icons a,#menu a,.file')
 if(!item||e.ctrlKey||e.metaKey)return
 const id=item.dataset.id===undefined?urls.indexOf(item.getAttribute('href')):+item.dataset.id
 if(id<0||(id===6||id===20||id===23)&&item.tagName==='A')return
 e.preventDefault()
 if(item.closest('.game'))hide(opened.get(id),true)
 openApp(id)
}
window.onresize=()=>{opened.forEach(({win})=>win.style.left=win.style.top=win.style.height=win.style.width='');place()}
document.onvisibilitychange=()=>{if(document.hidden)active?.pause()}
function clock(){document.querySelector('time').textContent=new Date().toTimeString().slice(0,5)}
clock();setInterval(clock,10000)
function memory(content){
 let deck=Array.from({length:16},(_,i)=>i%8)
 for(let i=15;i;i--){const j=Math.floor(Math.random()*(i+1));[deck[i],deck[j]]=[deck[j],deck[i]]}
 content.innerHTML='<div class="game"><span id="pairs">0 次尝试</span>　<button data-id="5">重新洗牌</button><div id="cards"></div></div>'
 let first,locked=false,count=0,pairs=0
 deck.forEach((id,i)=>{
  const card=document.createElement('button')
  card.setAttribute('aria-label','卡片 '+(i+1))
  function hide(c){c.className='';c.textContent='?'}
  hide(card);$('cards').append(card)
  card.onclick=()=>{
   if(locked||card.className)return
   card.className='open';card.innerHTML=icon(id)
   if(!first){first=card;return}
   if(first.innerHTML===card.innerHTML){pairs++;first=null}
   else{locked=true;setTimeout(()=>{hide(first);hide(card);locked=false;first=null},750)}
   $('pairs').textContent=++count+' 次尝试 · '+(pairs===8?'全部配对成功':pairs+'/8')
  }
 })
}
const keys=['ArrowUp','ArrowLeft','ArrowDown','ArrowRight']
document.onkeydown=e=>{
 if(e.altKey){const k=e.key.toLowerCase();if(["i","p","g","w"].includes(k)){e.preventDefault();k==='w'?wallpaper():openApp({i:0,p:1,g:7}[k]);return}}
 if(e.key==='Escape'){menu.hidden=true;$('start').setAttribute('aria-expanded','false')}
 if(active?.move&&keys.includes(e.key)){e.preventDefault();active.move(keys.indexOf(e.key))}
}
function snake(content,w){
 let timer
 content.innerHTML='<div class="game"><span id="score">得分 0</span>　<button id="play">开始</button> <button data-id="4">重置</button><canvas width="252" height="252"></canvas>'+['↑','←','↓','→'].map((s,i)=>'<button data-dir="'+i+'">'+s+'</button>').join(' ')+'</div>'
 const board=content.querySelector('canvas'),ctx=board.getContext('2d'),play=$('play')
 let cells=[228,227,226],food=234,d=3,next=d,running=false,end=false
 function draw(){
  ctx.fillStyle='#062929';ctx.fillRect(0,0,252,252)
  ;[food,...cells].forEach((v,i)=>{
   ctx.fillStyle=['#ff6853','#fff77e'][i]||'#57da99'
   ctx.fillRect(v%21*12,Math.floor(v/21)*12,11,11)
  })
 }
 function pause(){clearInterval(timer);running=false;play.textContent='继续'}
 function tick(){
  d=next
  const head=cells[0],v=head+[-21,-1,21,1][d]
  if(v<0||v>=441||Math.abs(v%21-head%21)>1||cells.slice(0,-1).includes(v)){
   pause();end=true;play.textContent='再来';$('score').textContent+=' · 结束';return
  }
  cells.unshift(v)
  if(v!==food)cells.pop()
  else{
   $('score').textContent='得分 '+(cells.length-3)
   if(cells.length===441){pause();end=true;play.textContent='通关！再来';return}
   do{food=Math.floor(Math.random()*441)}while(cells.includes(food))
  }
  draw()
 }
 play.onclick=()=>{
  if(end){snake(content,w);return $('play').click()}
  if(running)return pause()
  running=true;play.textContent='暂停';timer=setInterval(tick,175)
 }
 w.move=i=>{if((i+2)%4!==d)next=i;if(!running&&!end)play.click()}
 content.querySelectorAll('[data-dir]').forEach(b=>b.onclick=()=>w.move(+b.dataset.dir))
 let start
 board.onpointerdown=e=>{start=[e.clientX,e.clientY];board.setPointerCapture(e.pointerId)}
 board.onpointerup=e=>{
  if(!start)return
  const x=e.clientX-start[0],y=e.clientY-start[1]
  if(Math.max(Math.abs(x),Math.abs(y))>8)w.move(Math.abs(x)>Math.abs(y)?(x>0?3:1):(y>0?2:0))
 }
 draw()
}

function explorer(c){
 const groups={'项目':[0,1,20,2,3,11,21,22,23,6],'附件':[8,10,12,13,14,17,18],'游戏':[23,4,5,9,15,16],'图纸':[]}
 c.innerHTML='<div class="drive">虚拟磁盘 C　/　东子　<button data-id="18">文件与回收站</button></div><div class="folders">'+Object.keys(groups).map(k=>'<button>'+icon(1)+k+'</button>').join('')+'</div><div class="files"></div>'
 const list=c.lastChild
 for(const b of c.querySelector(".folders").children)b.onclick=()=>{
  for(const other of c.querySelector(".folders").children)other.disabled=b===other
  list.innerHTML=groups[b.textContent].map(i=>'<button data-id="'+i+'">'+icon(i)+apps[i]+'</button>').join('')||
  '<figure><img src="study.svg" alt="模块化庭院轴测示意图"><figcaption>空间练习 01 · 庭院与连廊　／　本站原创示意图</figcaption></figure>'
 }
 c.querySelector(".folders button").click()
}
function paint(c){
 c.classList.add('paint')
 c.innerHTML='<div><input aria-label="画笔颜色" type="color" value="#000080"> <input aria-label="粗细" type="range" min="1" max="32" value="5"><button>撤销</button><button>清空</button><a class="raised" download="drawing.png">保存 PNG</a></div><canvas width="960" height="480"></canvas>'
 const board=c.lastChild,ctx=board.getContext('2d'),[color,size]=c.querySelectorAll('input')
 const undo=[]
 function save(){if(undo.length>=10)undo.shift();undo.push(ctx.getImageData(0,0,960,480))}
 function clear(){ctx.fillStyle='white';ctx.fillRect(0,0,960,480)}
 clear()
 c.querySelector('a').onclick=e=>e.currentTarget.href=board.toDataURL()
 c.querySelector('button').onclick=()=>{if(undo.length)ctx.putImageData(undo.pop(),0,0)}
 c.querySelector('button+button').onclick=()=>{save();clear()}
 const xy=e=>[e.offsetX*960/board.clientWidth,e.offsetY*480/board.clientHeight]
 board.onpointerdown=e=>{
  save();board.setPointerCapture(e.pointerId)
  ctx.lineCap=ctx.lineJoin='round';ctx.strokeStyle=color.value;ctx.lineWidth=+size.value
  ctx.beginPath();ctx.moveTo(...xy(e));ctx.lineTo(...xy(e));ctx.stroke()
 }
 board.onpointermove=e=>{if(board.hasPointerCapture(e.pointerId)){ctx.lineTo(...xy(e));ctx.stroke()}}
}
function mines(c){
 c.innerHTML='<div class="game"><button data-id="9">重开</button> <button aria-pressed="false">标记</button> <output>10 颗雷</output><div class="grid"></div></div>'
 const grid=c.querySelector('.grid'),out=c.querySelector('output'),flag=c.querySelector('[aria-pressed]')
 let done=false,mark=false
 flag.onclick=()=>{mark=!mark;flag.setAttribute('aria-pressed',mark)}
 const bombs=new Set(),seen=new Set(),flags=new Set()
 const near=i=>Array.from({length:81},(_,j)=>j).filter(j=>Math.abs(i%9-j%9)<=1&&Math.abs(Math.floor(i/9)-Math.floor(j/9))<=1)
 function reveal(i){
  if(done||seen.has(i)||flags.has(i))return
  if(!bombs.size)while(bombs.size<10){const j=Math.floor(Math.random()*81);if(!near(i).includes(j))bombs.add(j)}
  if(bombs.has(i)){
   done=true;out.value='触雷了'
   bombs.forEach(j=>grid.children[j].textContent='✹')
   grid.children[i].style.background='salmon';return
  }
  seen.add(i)
  const n=near(i).filter(j=>bombs.has(j)).length
  const b=grid.children[i];b.disabled=true;b.textContent=n||''
  b.style.color=['','navy','green','red'][n]||'purple'
  if(seen.size===71){done=true;out.value='全部排查成功！'}
  if(!n)near(i).forEach(reveal)
 }
 for(let i=0;i<81;i++){
  const b=document.createElement('button');grid.append(b)
  b.setAttribute('aria-label','格子 '+(i+1))
  function toggle(){
   if(done||seen.has(i))return
   if(flags.has(i))flags.delete(i);else if(flags.size<10)flags.add(i)
   b.textContent=flags.has(i)?'⚑':''
   out.value='剩余标记 '+(10-flags.size)
  }
  b.oncontextmenu=e=>{e.preventDefault();toggle()}
  b.onclick=()=>mark?toggle():reveal(i)
 }
}
function calculator(c){
 c.innerHTML='<div class="calc"><output class="sunken">0</output></div>'
 let value='0',previous=0,op='',fresh=true
 const box=c.firstChild,out=box.firstChild
 for(const key of 'C±←÷789×456−123+0.='.split('')){
  const b=document.createElement('button');box.append(b);b.textContent=key
  b.onclick=()=>{
   if(key==='C')return calculator(c)
   if(!Number.isFinite(+value))return
   if(/[0-9.]/.test(key)){
    if(fresh)value='0'
    fresh=false
    if(key==='.'&&!value.includes('.'))value+='.'
    else if(key!=='.'&&value.length<14)value=value==='0'?key:value+key
   }else if(key==='±')value=String(-Number(value))
   else if(key==='←'){if(!fresh)value=value.slice(0,-1).replace(/^-$|^$/,'0')}
   else{
    const n=+value
    if(op&&!fresh)value=String(+({'÷':previous/n,'×':previous*n,'−':previous-n,'+':previous+n}[op]).toPrecision(12))
    previous=+value;op=key==='='?'':key;fresh=true
   }
   out.textContent=Number.isFinite(+value)?value:'错误 · 按 C'
  }
 }
}
try{theme=Number(localStorage.getItem('dz.theme')||0)-1;wallpaper()}catch{}
const quick=document.createElement('nav')
quick.className='raised quick'
quick.hidden=true
quick.innerHTML='<button data-id="1">作品集</button><button data-id="11">泊岸酒店</button><button data-id="21">AI 创作室</button><button data-id="22">建筑作品集</button><button data-id="23">断潮令 ↗</button><button class="color">切换壁纸</button><button id="sort">排列图标</button><button data-id="17">显示设置</button><button id="all">显示桌面</button>'
document.body.append(quick)
$('all').onclick=()=>$('reveal').click()
document.addEventListener('contextmenu',e=>{
 if(!e.target.closest('#icons'))return
 e.preventDefault();menu.hidden=true;quick.hidden=false
 quick.style.left=Math.min(e.clientX,innerWidth-quick.offsetWidth)+'px'
 quick.style.top=Math.min(e.clientY,innerHeight-quick.offsetHeight-38)+'px'
})
document.addEventListener('click',()=>quick.hidden=true)
document.addEventListener('keydown',e=>{if(e.key==='Escape')quick.hidden=true})
