import sys,shutil
from playwright.sync_api import sync_playwright
url=sys.argv[1] if len(sys.argv)>1 else 'http://127.0.0.1:9000/'
with sync_playwright() as api:
 b=api.chromium.launch(executable_path=shutil.which('chromium'))
 for width in [1366,390]:
  p=b.new_page(viewport=dict(width=width,height=850),has_touch=width<500)
  p.set_default_timeout(4500)
  errors=[]
  p.on('pageerror',lambda ex:errors.append(str(ex)))
  p.goto(url)
  assert p.locator('#boot a').get_attribute('href')=='gallery.html'
  p.click('#skip')
  assert p.inner_text('h1')=='东子'
  p.emulate_media(reduced_motion='reduce')
  def launch(i):
   p.click('#start')
   p.click('#menu [data-id="%d"]'%i)
  def active():return p.locator('main:not(.inactive)')
  if width>800:
   p.click('#reveal')
   p.mouse.click(800,500,button='right')
   p.click('#sort')
   p.mouse.move(38,40);p.mouse.down();p.mouse.move(370,130,steps=8);p.mouse.up()
   p.reload()
   assert p.locator('#icons>*').first.bounding_box()['x']>250
   p.mouse.move(530,165);p.mouse.down();p.mouse.move(2,300,steps=6);p.mouse.up()
   assert abs(active().bounding_box()['width']-683)<3
   p.mouse.move(680,809);p.mouse.down();p.mouse.move(625,760,steps=6);p.mouse.up()
   assert active().bounding_box()['width']<670
  launch(17)
  for i in range(1,5):
   active().locator('.walls button').nth(i).click()
   assert 'svg' in p.evaluate('document.body.style.background')
  p.reload();assert 'dusk' in p.evaluate('document.body.style.background')
  assert not p.is_visible('#boot')
  launch(17);active().get_by_text('恢复默认壁纸及布局').click()
  launch(19);assert '技能树' in active().inner_text()
  launch(18);active().get_by_text('移入回收站').first.click();active().get_by_text('恢复',exact=True).click()
  launch(12);p.fill('textarea','demo');active().get_by_text('保存到本机').click()
  p.reload();launch(12);assert p.input_value('textarea')=='demo'
  launch(13);active().get_by_text('下月').click();assert p.locator('.month span').count()>=35
  launch(14);p.fill('.shell input','projects');p.keyboard.press('Enter');assert '泊岸' in p.inner_text('.shell pre')
  launch(15);active().get_by_text('发球').click();p.wait_for_timeout(180);p.keyboard.press('ArrowRight')
  launch(16);assert '继续' in p.locator('[data-app="15"] .content').inner_text()
  for key in ['ArrowLeft','ArrowUp','ArrowRight','ArrowDown']:p.keyboard.press(key)
  assert sum(int(x or 0) for x in p.locator('.tiles strong').all_inner_texts())>2
  assert not errors,errors
  print(width,'OK',flush=True)
 b.close()
