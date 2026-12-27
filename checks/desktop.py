"""Run with Python Playwright and Chromium. Optional argument is deployed site URL."""
from pathlib import Path
import sys, shutil
from playwright.sync_api import sync_playwright
url=sys.argv[1] if len(sys.argv)>1 else 'http://127.0.0.1:9000/'
with sync_playwright() as api:
    browser=api.chromium.launch(executable_path=shutil.which('chromium'))
    for width,height in [(1366,768),(390,844),(320,568)]:
        p=browser.new_page(viewport=dict(width=width,height=height))
        p.set_default_timeout(5000)
        errors=[]
        p.on('pageerror',lambda e:errors.append(str(e)))
        p.goto(url)
        p.wait_for_selector('h1')
        p.screenshot(path=f'/tmp/dq{width}.png')
        assert p.evaluate('document.documentElement.scrollWidth<=innerWidth && content.scrollWidth<=content.clientWidth')
        p.click('#max');p.click('#max')
        p.click('#tools [data-id="4"]')
        p.click('#play');p.wait_for_timeout(250);p.click('#mini')
        p.click('#task')
        assert p.inner_text('#play')=='继续'
        p.keyboard.press('ArrowDown')
        assert p.inner_text('#play')=='暂停'
        p.click('#closeWin');p.click('#start');p.click('#menu [data-id="5"]')
        p.click('#cards button');p.click('#cards button:nth-child(2)')
        assert '1 次' in p.inner_text('#score')
        p.click('#tools [data-id="0"]')
        assert p.locator('.file').count()==2
        assert not errors,errors
        print(width,'OK')
    browser.close()
