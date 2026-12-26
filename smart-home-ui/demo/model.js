export const rooms = ['客厅', '卧室', '书房']
const presets = [
  ['落地灯', 0, 12, 70], ['空气净化器', 0, 36, 40], ['阅读灯', 2, 9, 80],
  ['床头灯', 1, 6, 25], ['循环扇', 1, 34, 45], ['加湿器', 2, 24, 60]
]
export const scenes = {
  '回家': [70, 40, 0, 0, 35, 0], '阅读': [25, 20, 90, 0, 0, 40],
  '睡眠': [0, 20, 0, 10, 25, 0], '离家': [0, 0, 0, 0, 0, 0]
}
export function seed() {
  return presets.map(([name, room, watts, level], id) =>
    ({ id, name, room: rooms[room], watts, level, on: [0, 1, 4].includes(id) }))
}
export function runScene(devices, name) {
  const levels = scenes[name]
  return devices.map(d => ({...d, on: levels[d.id] > 0, level: levels[d.id] || d.level}))
}
export function demand(devices) {
  return Math.round(devices.reduce((sum,d) => sum + (d.on ? d.level * d.watts / 100 : 0), 0) * 10) / 10
}
export function simulator(storage) {
  const key = 'nest.demo.v1'
  const blank = () => ({ devices: seed(), history: [], timers: [] })
  return {
    read() {
      try {
        const state = JSON.parse(storage.getItem(key))
        if (state?.devices?.length === presets.length && Array.isArray(state.history)
            && Array.isArray(state.timers)) return state
      } catch { /* unavailable browser storage */ }
      return blank()
    },
    save(state) {
      try { storage.setItem(key, JSON.stringify(state)); return true }
      catch { return false }
    }, blank
  }
}
