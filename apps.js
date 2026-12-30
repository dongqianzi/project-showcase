function read(key,def){try{return JSON.parse(localStorage.getItem('dz3.'+key))??def}catch{return def}}
function write(key,data){try{localStorage.setItem('dz3.'+key,JSON.stringify(data));return true}catch{return false}}
const desktop=[...$('icons').children]
let positions=read('appPositions',null)
if(!positions){
 positions={}
 const previous=read('positions',{})
 shortcuts.filter(id=>id!==23).forEach((id,i)=>{if(Array.isArray(previous[i]))positions[id]=previous[i]})
 write('appPositions',positions)
}
function place(){
 desktop.forEach((el,i)=>{
  const p=positions[shortcuts[i]]
  el.style.cssText=p&&innerWidth>760?'position:absolute;left:'+Math.min(innerWidth-94,p[0])+'px;top:'+Math.min(innerHeight-125,p[1])+'px':''
 })
}
place()
$('sort').onclick=()=>{positions={};write('appPositions',positions);place()}
desktop.forEach((el,i)=>{
 el.draggable=false
 let start,dragged
 el.onpointerdown=e=>{
  dragged=false
  if(innerWidth<=760||e.button)return
  start=[e.clientX,e.clientY,el.offsetLeft,el.offsetTop]
  el.setPointerCapture(e.pointerId)
 }
 el.onpointermove=e=>{
  if(!start)return
  const dx=e.clientX-start[0],dy=e.clientY-start[1]
  if(Math.abs(dx)+Math.abs(dy)<6)return
  dragged=true
  positions[shortcuts[i]]=[Math.max(0,start[2]+dx),Math.max(0,start[3]+dy)]
  place()
 }
 el.onlostpointercapture=()=>{start=null;if(dragged)write('appPositions',positions)}
 el.onclick=e=>{if(dragged){e.stopPropagation();e.preventDefault();dragged=false}}
})
function extra(w,c){
 c.classList.add('extra')
 if(w.id===12){
  c.innerHTML='<button>保存到本机</button> <output>请勿填写敏感信息</output><textarea aria-label="便笺"></textarea>'
  const t=c.lastChild;t.value=read('note','')
  c.firstChild.onclick=()=>c.querySelector('output').textContent=write('note',t.value)?'已保存':'浏览器禁止保存'
 }else if(w.id===13){
  let date=new Date();date.setDate(1)
  function month(){
   const y=date.getFullYear(),m=date.getMonth()
   c.innerHTML='<button>上月</button>　'+y+' 年 '+(m+1)+' 月　<button>下月</button>　<output></output><div class="month"></div>'
   c.querySelectorAll('button').forEach((b,i)=>b.onclick=()=>{date.setMonth(m+(i?1:-1));month()})
   c.lastChild.innerHTML=[...'日一二三四五六',...Array(date.getDay()).fill(''),...Array.from({length:new Date(y,m+1,0).getDate()},(_,i)=>i+1)].map(v=>'<span class="'+(new Date(y,m,v).toDateString()===new Date().toDateString()?'today':'')+'">'+v+'</span>').join('')
   tick()
  }
  function tick(){c.querySelector('output').textContent=new Date().toLocaleTimeString()}
  month();const timer=setInterval(tick,1000);w.stop=()=>clearInterval(timer)
 }else if(w.id===14){
  c.classList.add('shell')
  c.innerHTML='<pre>东子 DOS 3.0　/　模拟终端\nhelp　about　projects　clear</pre>C:\\东子&gt; <input aria-label="命令">'
  const input=c.lastChild
  input.onkeydown=e=>{
   if(e.key!=='Enter')return
   const k=input.value.trim().toLowerCase()
   const commands=new Map([['help','about 查看简介　projects 项目清单　clear 清屏'],['about','东子 · 建筑学与计算机科学 · 关注业务系统与空间设计'],['projects','未央 AI 角色平台　课序 Java　栖居 Vue　泊岸 Python（重做版）　AI 创作室　建筑作品集　断潮令 Canvas']])
   c.firstChild.textContent=k==='clear'?'':c.firstChild.textContent+'\n> '+k+'\n'+(commands.get(k)||'输入 help 查看命令')
   input.value='';input.scrollIntoView({block:'nearest'})
  }
  input.focus()
 }else if(w.id===17){
  c.innerHTML='<h2>桌面背景</h2><div class="walls">'+['经典','城市','山川','星空','黄昏'].map((n,i)=>'<button style="background:'+(i?'url('+['','citywide','mountain','night','dusk'][i]+'.svg) center / cover':'teal')+'">'+n+'</button>').join('')+'</div><button>恢复默认壁纸及布局</button>'
  c.querySelectorAll('.walls button').forEach((b,i)=>b.onclick=()=>{theme=i-1;wallpaper()})
  c.lastChild.onclick=()=>{theme=-1;wallpaper();$('sort').click()}
 }else if(w.id===18){
  let bin=read('bin',[])
  function render(){
   c.innerHTML='<h3>C　/　项目快捷方式</h3><div></div><h3>回收站</h3><section></section><p>只影响本虚拟文件夹中的快捷方式。</p>'
   for(const i of [2,3,11]){
    const deleted=bin.includes(i),row=document.createElement('p')
    row.innerHTML=apps[i]+'　<button>'+(deleted?'恢复':'移入回收站')+'</button>'
    row.lastChild.onclick=()=>{bin=deleted?bin.filter(j=>j!==i):bin.concat(i);write('bin',bin);render()}
    c.querySelector(deleted?'section':'div').append(row)
   }
  }
  render()
 }else if(w.id===19)c.innerHTML='<h2>东子 · 从建筑到软件</h2><h3>成长时间线</h3><p>建筑制图、建模与效果图渲染 → C 语言与数据结构 → AI 辅助开发业务应用 → 未央与长期记忆探索</p><h3>技能树</h3><dl class="skills"><dt>编程基础</dt><dd>C 语言 · 数组、函数与数据结构</dd><dt>应用开发</dt><dd>Python / SQLite · 泊岸酒店房态与结算<br>Java / Spring Boot · 课序作业批改与成绩导出</dd><dt>前端交互</dt><dd>JavaScript / Vue 3 · 设备联动与桌面交互</dd><dt>游戏开发</dt><dd>断潮令 · Canvas 战斗画面、远征存档与规则测试</dd><dt>部署与验证</dt><dd>Linux · Docker · 浏览器流程测试</dd><dt>建筑表达</dt><dd>SketchUp 建模 · AutoCAD 制图 · Photoshop 后期</dd><dt>效果图渲染</dt><dd>D5 Render · Lumion · Enscape</dd></dl><button data-id="23">断潮令 ↗</button> <button data-id="22">建筑作品集</button> <button data-id="21">AI 创作室</button> <button data-id="7">浏览我的电脑</button>'
 else if(w.id===15)bricks(w,c)
 else if(w.id===16)merge(w,c)
}
function merge(w,c){
 let a=Array(16).fill(0),score=0
 function add(){const slots=a.map((v,i)=>v?-1:i).filter(i=>i>=0);if(slots.length)a[slots[Math.floor(Math.random()*slots.length)]]=1}
 function render(){
  c.innerHTML='<b>叠方 · '+score+' 分</b>　<button>重玩</button><div class="tiles">'+a.map(v=>'<strong style="background:hsl('+(175+Math.log2(v||1)*27)+' 46% '+(v?75:92)+'%)">'+(v||'')+'</strong>').join('')+'</div>'
  c.querySelector('button').onclick=()=>merge(w,c)
  ;['↑','←','↓','→'].forEach((t,i)=>{const b=document.createElement('button');b.textContent=t;b.onclick=()=>w.move(i);c.append(b)})
  if(a.every((v,i)=>v&&(i%4===3||v!==a[i+1])&&v!==a[i+4]))c.firstChild.textContent+=' · 结束'
 }
 w.move=d=>{
  const old=a.join()
  for(let i=0;i<4;i++){
   const ids=[0,1,2,3].map(j=>d%2?4*i+j:i+4*j)
   if(d>=2)ids.reverse()
   const values=ids.map(j=>a[j]).filter(Boolean)
   for(let k=0;k<values.length-1;k++)if(values[k]===values[k+1]){score+=values[k]*=2;values.splice(k+1,1)}
   ids.forEach((j,k)=>a[j]=values[k]||0)
  }
  if(old!==a.join())add()
  render()
 }
 add();add();render()
}
function bricks(w,c){
 c.innerHTML='<button>发球</button>　<output>滑动或方向键移动挡板</output><canvas width="300" height="260"></canvas>'
 const el=c.lastChild,g=el.getContext('2d'),blocks=new Set(Array.from({length:32},(_,i)=>i))
 let x=150,y=210,dx=2,dy=-3,p=115,timer,over=false
 function draw(){
  g.fillStyle='#0a2142';g.fillRect(0,0,300,260)
  for(const i of blocks){g.fillStyle=['#fcad64','#f8e798','#44d6bf','#88abfd'][i>>3];g.fillRect(6+i%8*36,10+(i>>3)*17,33,14)}
  g.fillStyle='white';g.fillRect(p,240,70,7);g.fillRect(x-4,y-4,8,8)
 }
 w.pause=w.stop=()=>{clearInterval(timer);timer=null;c.firstChild.textContent=over?'重玩':'继续'}
 c.firstChild.onclick=()=>{
  if(over)return bricks(w,c)
  if(timer)return w.pause()
  c.firstChild.textContent='暂停'
  timer=setInterval(()=>{
   x+=dx;y+=dy
   if(x<=4||x>=296)dx=-dx
   if(y<=4)dy=Math.abs(dy)
   if(y>=236&&y<243&&x>=p&&x<=p+70){dy=-3;dx=(x-p-35)/11||1}
   for(const i of blocks)if(Math.abs(x-(22+i%8*36))<18&&Math.abs(y-(17+(i>>3)*17))<9){blocks.delete(i);dy=-dy;break}
   draw();over=!blocks.size||y>260
   c.querySelector('output').textContent=over?(blocks.size?'落球 · ':'通关 · ')+(32-blocks.size)+' 分':(32-blocks.size)+' 分'
   if(over)w.pause()
  },17)
 }
 function paddle(v){p=Math.max(0,Math.min(230,v));draw()}
 el.onpointermove=el.onpointerdown=e=>paddle(e.offsetX*300/el.clientWidth-35)
 w.move=i=>paddle(p+(i===1?-18:i===3?18:0))
 draw()
}
openApp(0)
document.querySelector('time').onclick=()=>openApp(13)
$('skip').onclick=()=>$('boot').hidden=true
if(matchMedia('(prefers-reduced-motion: reduce)').matches)$('skip').click()
else setTimeout(()=>$('skip').click(),1350)
