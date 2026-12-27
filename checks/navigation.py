from playwright.sync_api import sync_playwright
import sys
with sync_playwright() as api:
 b=api.chromium.launch(executable_path='/usr/bin/chromium')
 for width in [1366,390]:
  p=b.new_page(viewport=dict(width=width,height=800),has_touch=True,reduced_motion='reduce')
  p.set_default_timeout(9000)
  p.goto(sys.argv[1] if len(sys.argv)>1 else "http://127.0.0.1:9000/")
  p.locator('a.file[href="campus/"]').tap()
  p.frame_locator('iframe[title="课序"]').locator('a[href="../"]').tap()
  p.frame_locator('iframe[title="作品集"]').locator('a[href="hotel/"]').tap()
  h=p.frame_locator('iframe[title="泊岸酒店"]')
  h.locator('.room').first.tap()
  h.get_by_text('直接入住',exact=True).tap()
  h.get_by_text('结算退房',exact=True).wait_for()
  assert p.locator('iframe').count()==3
  print('touch navigation',width,'OK')
