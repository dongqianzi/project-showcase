"""Run against the portfolio HTTP root with Python Playwright and Chromium."""
import sys, shutil
from playwright.sync_api import sync_playwright
url=sys.argv[1] if len(sys.argv)>1 else 'http://127.0.0.1:9000/'
with sync_playwright() as api:
    browser=api.chromium.launch(executable_path=shutil.which('chromium'))
    for width,height in [(1366,768),(390,844),(320,568)]:
        p=browser.new_page(viewport=dict(width=width,height=height))
        p.set_default_timeout(3500)
        errors=[]
        p.on('pageerror',lambda e:errors.append(str(e)))
        p.goto(url)
        p.click('#skip')
        def launch(name):
            p.click('#start')
            p.locator('#menu').get_by_text(name,exact=True).click()
        def click(s):
            p.locator('main:not(.inactive) '+s).click()
        p.wait_for_selector('h1')
        p.wait_for_timeout(300)
        p.screenshot(path=f'/tmp/new{width}.png')
        assert p.evaluate('document.documentElement.scrollWidth<=innerWidth && document.querySelector(".content").scrollWidth<=document.querySelector(".content").clientWidth')
        click('.max');click('.max')
        launch('贪吃蛇')
        p.click('#play');p.wait_for_timeout(250);click('.mini')
        p.click('[title="贪吃蛇"]')
        assert p.inner_text('#play')=='继续'
        p.keyboard.press('ArrowDown')
        assert p.inner_text('#play')=='暂停'
        launch('记忆翻牌')
        assert p.inner_text('#play')=='继续'
        p.click('#cards button');p.click('#cards button:nth-child(2)')
        assert '1 次' in p.inner_text('.win:not(.inactive) #pairs')
        click('.closeWin')
        launch('探雷');click('.grid button:nth-child(41)')
        assert p.locator('.grid button:disabled').count()>=9
        launch('计算器')
        for k in '2+3=': p.locator('.calc').get_by_text(k,exact=True).click()
        assert p.inner_text('.calc output')=='5'
        launch('画图');p.click('.paint canvas')
        with p.expect_download():p.click('.paint a')
        launch('我的电脑')
        p.get_by_text('图纸',exact=True).click()
        p.wait_for_timeout(300)
        p.screenshot(path=f'/tmp/windows{width}.png')
        assert p.evaluate('document.querySelector("figure img").naturalWidth>0')
        for name in ['作品集','课序','栖居','泊岸酒店']:
            launch(name)
            p.frame_locator('iframe').get_by_text({'作品集':'实现细节','课序':'教师端','栖居':'我的家','泊岸酒店':'客房总览'}[name],exact=True).first.wait_for(state='attached',timeout=12000)
            assert len(p.frame_locator('iframe').locator('body').inner_text())>10
            click('.closeWin')
        p.click('#reveal')
        assert not p.locator('main:visible').count()
        assert not errors,errors
        print(width,'OK',flush=True)
        p.close()
    browser.close()
