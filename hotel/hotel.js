const $=id=>document.getElementById(id)
const labels=['可售','预订','在住','待扫'], types=['雅致大床','庭院双床','景观套房']
const local=document.body.dataset.sqlite==='yes'
const key='dz.harbor.v1'
const actions=[['预订','直接入住'],['办理入住','取消预订'],['结算退房'],['清扫完成']]
const next=[[1,2],[2,0],[3],[0]]
let state,selected=101,filter=-1,busy=false
function seed(){
 const rooms=[0,2,1,0,3,2,0,2,1,0,2,0].map((s,i)=>({
  id:101+Math.floor(i/4)*100+i%4,s,t:i%3,rate:[268,328,568][i%3],n:s===1||s===2?1+i%3:0
 }))
 return {rooms,bills:[],version:0}
}
function price(n){return '¥'+n.toLocaleString('zh-CN')}
function draw(){
 const {rooms,bills}=state
 const count=i=>rooms.filter(r=>r.s===i).length
 $('stats').innerHTML=['可售客房','入住率','待清扫','已结算房费'].map((t,i)=>'<div>'+t+'<b>'+[count(0)+' / 12',Math.round(count(2)/12*100)+'%',count(3),price(bills.reduce((v,b)=>v+b.amount,0))][i]+'</b></div>').join('')
 $('tabs').innerHTML=['全部',...labels].map((s,i)=>'<button aria-pressed="'+(filter===i-1)+'">'+s+'</button>').join('')
 Array.from($('tabs').children).forEach((b,i)=>b.onclick=()=>{filter=i-1;selected=rooms.find(r=>filter<0||r.s===filter)?.id;draw()})
 const visible=rooms.filter(r=>filter<0||r.s===filter)
 if(!visible.some(r=>r.id===selected))selected=visible[0]?.id
 $('rooms').innerHTML=visible.map(r=>'<button class="room s'+r.s+'" aria-current="'+(r.id===selected)+'"><small>'+labels[r.s]+'</small><strong>'+r.id+'</strong><span>'+types[r.t]+'</span><em>'+price(r.rate)+' / 晚</em></button>').join('')||'暂无该状态客房'
 Array.from($('rooms').children).forEach((b,i)=>b.onclick=()=>{
  selected=visible[i].id;draw()
  if(innerWidth<=820)$('panel').scrollIntoView({block:'center'})
 })
 const r=rooms.find(r=>r.id===selected)
 $('panel').innerHTML=r?'<h2>'+r.id+'　'+labels[r.s]+'</h2><p>'+types[r.t]+' · '+price(r.rate)+' / 晚</p>'+
 (r.s<3?'<div class="line">住客代号<b>访客 '+r.id+'</b></div><label class="line">入住晚数'+(r.n?'<b>'+r.n+' 晚</b>':'<select id="n">'+Array.from({length:14},(_,i)=>'<option>'+(i+1)+'</option>').join('')+'</select>')+'</label><div class="line">房费合计<b id="total">'+price(r.rate*(r.n||1))+'</b></div>':'<p>请确认客房清扫完毕后再开放预订。</p>')+
 actions[r.s].map((a,i)=>'<button class="'+(i?'':'primary')+'">'+a+'</button>').join(''):'<p>请选择其他房态</p>'
 if($('n'))$('n').onchange=()=>$('total').textContent=price(r.rate*Number($('n').value))
 $('panel').querySelectorAll('button').forEach((b,i)=>b.onclick=()=>change(r,i,Number($('n')?.value||1)))
 $('ledger').innerHTML=bills.map((b,i)=>'<div class="line">#'+(bills.length-i)+'　'+b.id+' 房　·　'+b.n+' 晚<b>'+price(b.amount)+'</b></div>').join('')||'暂无流水，选择在住房间办理退房后查看。'
 $('export').disabled=!bills.length
}
async function api(body){
 const res=await fetch('/api',body?{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)}:{})
 if(!res.ok)throw Error()
 return res.json()
}
async function change(r,i,n){
 if(busy)return
 busy=true
 try{
  if(local)state=await api({id:r?.id||0,version:state.version,action:i,n})
  else{
   if(!r)state=seed()
   else{
    if(r.s===2)state.bills.unshift({id:r.id,n:r.n,amount:r.rate*r.n})
    r.s=next[r.s][i]
    r.n=[1,2].includes(r.s)?r.n||n:0
   }
   state.version++
   try{sessionStorage.setItem(key,JSON.stringify(state))}catch{}
  }
  filter=-1;selected=r?.id||101;draw()
 }catch{alert('操作未提交，请刷新房态后重试。')}
 finally{busy=false}
}
$('reset').onclick=()=>{if(confirm('清空演示流水并恢复初始房态？'))change(null,0,1)}
$('export').onclick=()=>{
 const a=document.createElement('a')
 a.href=URL.createObjectURL(new Blob(['\ufeff房号,晚数,房费（元）\n'+state.bills.map(b=>[b.id,b.n,b.amount].join(',')).join('\n')],{type:'text/csv'}))
 a.download='泊岸结算.csv';a.click();setTimeout(()=>URL.revokeObjectURL(a.href),2000)
}
async function start(){
 if(local){$('mode').textContent='SQLite 本地版 · 重做版';state=await api()}
 else{state=seed();try{const saved=JSON.parse(sessionStorage.getItem(key));if(saved&&Array.isArray(saved.rooms)&&saved.rooms.length===12&&saved.rooms.every((r,i)=>r.id===state.rooms[i].id&&r.rate===state.rooms[i].rate&&r.t===state.rooms[i].t&&[0,1,2,3].includes(r.s)&&Number.isInteger(r.n))&&Array.isArray(saved.bills)&&saved.bills.every(b=>[b.id,b.n,b.amount].every(Number.isSafeInteger)))state=saved}catch{}}
 draw()
}
start().catch(()=>$('panel').textContent='载入失败，请刷新重试。')
