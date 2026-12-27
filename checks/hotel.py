"""Use a disposable hotel demo database. Resets demo records."""
import sys, shutil
from playwright.sync_api import sync_playwright
with sync_playwright() as api:
    browser=api.chromium.launch(executable_path=shutil.which('chromium'))
    for url in sys.argv[1:]:
        for width in (1340,390):
            p=browser.new_page(viewport=dict(width=width,height=900))
            p.set_default_timeout(6000)
            p.on('dialog',lambda d:d.accept())
            p.goto(url)
            p.wait_for_selector('.room')
            def reset():
                if '8765' in url:
                    with p.expect_response(lambda r:r.request.method=='POST'):
                        p.click('#reset')
                else:
                    p.click('#reset')
            reset()
            p.wait_for_selector('#n')
            assert p.evaluate('document.documentElement.scrollWidth<=innerWidth')
            p.screenshot(path=f'/tmp/harbor{width}.png',full_page=True)
            p.select_option('#n','3')
            for text in ['预订','办理入住','结算退房','清扫完成']:
                p.locator('#panel').get_by_text(text,exact=True).click()
            p.wait_for_selector('#n')
            assert '804' in p.inner_text('#ledger')
            with p.expect_download() as d:
                p.click('#export')
            assert '101,3,804' in d.value.path().read_text()
            p.reload()
            p.wait_for_selector('#ledger:has-text("804")')
            reset()
            p.wait_for_selector('#ledger:has-text("暂无")')
            p.close()
            print(width,url,'OK')
