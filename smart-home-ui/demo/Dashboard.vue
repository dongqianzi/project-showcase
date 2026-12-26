<script setup>
import {ref, computed, onMounted, onUnmounted} from 'vue'
import {House, Moon, Reading, Sunrise, SwitchButton, WindPower, Sunny, Pouring, Clock} from '@element-plus/icons-vue'
import {simulator, rooms, scenes, runScene, demand} from './model.js'

const icons = [Sunny, WindPower, Sunny, Moon, WindPower, Pouring]
const modes = [House, Reading, Moon, SwitchButton]
let storage
try { storage = localStorage } catch { storage = null }
const db = simulator(storage)
const state = ref(db.read())
const filter = ref('全部')
const show = ref(false)
const selected = ref('睡眠')
const time = ref('')
const saved = ref(true)
const list = computed(()=> state.value.devices.filter(d=>filter.value==='全部'||filter.value===d.room))
const count = computed(()=>state.value.devices.filter(d=>d.on).length)
const stamp = () => new Date().toTimeString().slice(0,5)
function record(message){
  const s = state.value
  s.history = [stamp()+'　'+message, ...s.history].slice(0,6)
  saved.value = db.save(s)
}
function apply(name){
  state.value.devices = runScene(state.value.devices,name)
  record('执行「'+name+'」场景')
}
function toggle(d){
  d.on = !d.on
  record(d.name+(d.on?'已打开':'已关闭'))
}
function add(){
  if (!time.value) return
  const next = new Date()
  const [h,m] = time.value.split(':').map(Number)
  next.setHours(h,m,0,0)
  if(next <= new Date()) next.setDate(next.getDate()+1)
  state.value.timers.push({at:+next,mode:selected.value})
  record('已添加定时场景')
}
function tick(){
  const due = state.value.timers.filter(t=>t.at<=Date.now())
  if(!due.length) return
  state.value.timers = state.value.timers.filter(t=>t.at>Date.now())
  due.sort((a,b)=>a.at-b.at).forEach(t=>apply(t.mode))
}
let timer
onMounted(()=>{tick(); timer=setInterval(tick,2000)})
onUnmounted(()=>clearInterval(timer))
function reset(){
  if(!confirm('恢复示例设备并清除本地记录？'))return
  state.value=db.blank()
  filter.value='全部'
  saved.value=db.save(state.value)
}
</script>
<template>
<main>
<header><strong><House/> 栖居</strong><span>我的家</span><button @click="show=!show"><Clock/>{{show?'返回设备':'定时与记录'}}</button><button @click="reset">重置</button></header>
<section class="hero">
  <div><small><Sunrise/> 室内环境　·　模拟数据</small>
    <h1>24<span>°C</span> <i>湿度 48%</i></h1>
    <p>运行中 {{count}} / 6　 ·　 估算功率 {{demand(state.devices)}} W</p>
  </div>
  <svg class="room" viewBox="0 0 440 230" aria-hidden="true">
    <path d="M120 0H440V222H120" fill="#e0e4f2"/><path d="M130 0L0 222H260L395 0" fill="#f6efd9"/>
    <circle cx="290" cy="62" r="42" fill="#fcb361"/>
    <path d="M0 199H440V230H0" fill="#cad3eb"/>
    <path d="M182 32V204M220 32V204" stroke="#293554" stroke-width="6"/>
    <rect x="143" y="101" width="225" height="90" rx="28" fill="#627ce7"/>
    <path d="M160 180V215M354 180V215" stroke="#293554" stroke-width="8"/>
    <rect x="145" y="152" width="222" height="43" rx="14" fill="#3a56b9"/>
    <rect x="123" y="136" width="45" height="65" rx="18" fill="#4f68cf"/>
    <rect x="344" y="136" width="45" height="65" rx="18" fill="#4f68cf"/>
    <rect x="201" y="112" width="51" height="44" rx="12" fill="#ffbf72" transform="rotate(-13 225 134)"/>
    <path d="M86 80V209M57 209H115" stroke="#374066" stroke-width="5"/>
    <path d="M37 92A49 49 0 0 1 135 92Z" :fill="state.devices[0].on?'#ffab41':'#91a1bc'"/>
  </svg>
</section>
<p class="notice" aria-live="polite">{{saved?'浏览器模拟 · 不连接真实设备':'当前浏览器无法保存，刷新后将重置'}}　{{state.history[0]}}</p>
<template v-if="!show">
<nav><button v-for="(name,i) in Object.keys(scenes)" :key="name" @click="apply(name)"><component :is="modes[i]"/>{{name}}</button></nav>
<div class="row"><h2>设备</h2><div><button v-for="r in ['全部',...rooms]" :key="r" :aria-pressed="filter===r" @click="filter=r">{{r}}</button></div></div>
<section class="tiles">
<article v-for="d in list" :key="d.id" :class="{active:d.on}">
<div class="row"><component :is="icons[d.id]"/><button class="switch" role="switch" :aria-label="d.name" :aria-checked="d.on" @click="toggle(d)"></button></div>
<h3>{{d.name}}</h3>
<div class="row"><span>{{d.room}} · {{d.on?'已开启':'已关闭'}}</span><b>{{d.on?d.level:0}}%</b></div>
<input type="range" min="1" max="100" :aria-label="d.name+'强度'" :disabled="!d.on" v-model.number="d.level" @change="record(d.name+'调整至 '+d.level+'%')">
</article>
</section></template>
<section class="panel" v-else>
<h2>定时场景</h2><p>按本机时间执行一次。关闭页面期间到期的任务会在下次打开时补执行。</p>
<form @submit.prevent="add"><input aria-label="执行时间" type="time" v-model="time" required>
<select aria-label="场景" v-model="selected"><option v-for="name in Object.keys(scenes)" :key="name">{{name}}</option></select><button>添加定时</button></form>
<p v-for="(t,i) in state.timers" :key="i">{{new Date(t.at).toLocaleString()}} · {{t.mode}} <button @click="state.timers.splice(i,1);record('已取消定时')">取消</button></p>
<h2>最近操作</h2><p v-if="!state.history.length">还没有操作记录。</p><p v-for="(line,i) in state.history" :key="i">{{line}}</p>
</section>
<footer>栖居　/　功率按额定值和当前强度线性估算</footer>
</main>
</template>
