import test from 'node:test'
import assert from 'node:assert/strict'
import { seed, runScene, demand, simulator } from './model.js'
test('away switches everything off without mutating original', () => {
  const start = seed()
  assert.equal(demand(runScene(start, '离家')), 0)
  assert.ok(demand(start)>0)
})
test('reading scene lights study', () => {
  const lamp = runScene(seed(),'阅读')[2]
  assert.equal(lamp.level,90)
  assert.ok(lamp.on)
})
test('local data survives reload and recovers from invalid JSON', () => {
  let value = 'invalid'
  const db = simulator({getItem:()=>value,setItem:(_,s)=>{value=s}})
  const state = db.read()
  state.devices[2].on = true
  db.save(state)
  assert.equal(db.read().devices[2].on, true)
  assert.equal(db.blank().devices[2].on, false)
})
