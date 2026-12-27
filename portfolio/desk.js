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
const icon=i=>'<svg aria-hidden="true" viewBox="0 0 20 20" stroke="#111" shape-rendering="crispEdges">'+shapes[i]+'</svg>'
function link(i,desc=''){
 const tag=urls[i]?'a':'button'
 return '<'+tag+(urls[i]?' href="'+urls[i]+'"':' data-id="'+i+'"')+(desc?' class="file"':'')+'>'+icon(i)+'<span>'+apps[i]+(desc?'<small>'+desc+'</small>':'')+'</span></'+tag+'>'
}
const win=$('win'),content=$('content'),task=$('task'),menu=$('menu')
menu.innerHTML=$('icons').innerHTML=apps.map((_,i)=>link(i)).join('')
$('start').insertAdjacentHTML('afterbegin',icon(7))
let timer,move,drag
function visible(show){
 win.hidden=!show
 task.classList.toggle('on',show)
 if(!show){if($('play')?.textContent==='暂停')$('play').click();clearInterval(timer)}
}
function openApp(i){
 clearInterval(timer);move=null
 visible(true);task.hidden=false
 $('title').innerHTML=task.innerHTML=icon(i)+apps[i]
 $('status').textContent=i===4?'方向键、滑动或点击箭头控制':i===5?'找出 8 对相同的图标':'2 个个人项目 · 演示使用虚构数据'
 if(!i)content.innerHTML='<div class="intro"><div class="art">Portfolio<small>DQ / 2000</small></div><article><h1>dongqianzi</h1><b>建筑学 × 计算机科学</b><p>你好，欢迎来到我的桌面。过去我用图纸设计空间，现在我用代码解决学习和生活中的小问题。</p>'+link(2,'校园作业管理 · Java / Spring Boot')+link(3,'智能家居控制 · Vue 3 / Pinia')+'<div class="links"><a class="raised" href="gallery.html">查看作品集</a><a class="raised" href="'+urls[6]+'">GitHub 源码</a></div></article></div>'
 else if(i===4)snake()
 else memory()
 content.scrollTop=0
}
function toggle(){visible(win.hidden)}
task.onclick=toggle
$('mini').onclick=toggle
$('closeWin').onclick=()=>{visible(false);task.hidden=true;move=null}
$('max').onclick=()=>{
 const full=win.classList.toggle('full')
 $('max').setAttribute('aria-label',full?'还原':'最大化')
}
let theme=0
$('color').onclick=()=>document.body.style.background=['#008080','#395a93','#58466c','#225648'][++theme%4]
document.onclick=e=>{
 const start=e.target.closest('#start')
 menu.hidden=start?!menu.hidden:true
 $('start').setAttribute('aria-expanded',!menu.hidden)
 const item=e.target.closest('[data-id]')
 if(item)openApp(+item.dataset.id)
}
$('bar').onpointerdown=e=>{
 if(e.target.closest('button')||win.classList.contains('full'))return
 drag=[e.clientX-win.offsetLeft+win.offsetWidth/2,e.clientY-win.offsetTop+win.offsetHeight/2]
 $('bar').setPointerCapture(e.pointerId)
}
$('bar').onpointermove=e=>{
 if(!drag)return
 const x=win.offsetWidth/2,y=win.offsetHeight/2
 win.style.left=Math.max(x,Math.min(innerWidth-x,e.clientX-drag[0]+x))+'px'
 win.style.top=Math.max(y,Math.min(innerHeight-y-38,e.clientY-drag[1]+y))+'px'
}
$('bar').onlostpointercapture=()=>drag=null
window.onresize=()=>win.style.left=win.style.top=''
function clock(){document.querySelector('time').textContent=new Date().toTimeString().slice(0,5)}
clock();setInterval(clock,10000)
function memory(){
 let deck=Array.from({length:16},(_,i)=>i%8)
 for(let i=15;i;i--){const j=Math.floor(Math.random()*(i+1));[deck[i],deck[j]]=[deck[j],deck[i]]}
 content.innerHTML='<div class="game"><span id="score">0 次尝试</span>　<button data-id="5">重新洗牌</button><div id="cards"></div></div>'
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
   $('score').textContent=++count+' 次尝试 · '+(pairs===8?'全部配对成功':pairs+'/8')
  }
 })
}
const keys=['ArrowUp','ArrowLeft','ArrowDown','ArrowRight']
document.onkeydown=e=>{
 if(e.altKey){const k=e.key.toLowerCase();if(["i","p","g","w"].includes(k)){e.preventDefault();document.querySelectorAll("#tools button")[["i","p","g","w"].indexOf(k)].click();return}}
 if(e.key==='Escape'){menu.hidden=true;$('start').setAttribute('aria-expanded','false')}
 if(move&&!win.hidden&&keys.includes(e.key)){e.preventDefault();move(keys.indexOf(e.key))}
}
function snake(){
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
  if(end){openApp(4);return $('play').click()}
  if(running)return pause()
  running=true;play.textContent='暂停';timer=setInterval(tick,175)
 }
 move=i=>{if((i+2)%4!==d)next=i;if(!running&&!end)play.click()}
 content.querySelectorAll('[data-dir]').forEach(b=>b.onclick=()=>move(+b.dataset.dir))
 let start
 board.onpointerdown=e=>{start=[e.clientX,e.clientY];board.setPointerCapture(e.pointerId)}
 board.onpointerup=e=>{
  if(!start)return
  const x=e.clientX-start[0],y=e.clientY-start[1]
  if(Math.max(Math.abs(x),Math.abs(y))>8)move(Math.abs(x)>Math.abs(y)?(x>0?3:1):(y>0?2:0))
 }
 draw()
}
openApp(0)
