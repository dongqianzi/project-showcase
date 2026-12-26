"""UI smoke check after checks/flow.py. Use two fresh local containers only."""
import os, shutil
from playwright.sync_api import sync_playwright
from pathlib import Path
def shot(page,name):
    page.wait_for_timeout(230)
    dims = page.evaluate('[document.documentElement.scrollWidth,innerWidth]')
    print(name,dims,flush=True)
    page.screenshot(path=f'shots/{name}.png',full_page=True)
    assert dims[0]<=dims[1], name
with sync_playwright() as p:
    Path("shots").mkdir(exist_ok=True)
    browser=p.chromium.launch(executable_path=shutil.which("chromium"))
    for width in (1340,390):
        page=browser.new_page(viewport={'width':width,'height':900},locale='zh-CN')
        page.set_default_timeout(15000)
        errors=[]
        page.on('pageerror',lambda exc:errors.append(exc))
        url="http://127.0.0.1:%d/" % int(os.getenv("DEMO_PORT","9135"))
        page.goto(url)
        shot(page,f'login{width}')
        page.fill('[name=username]','demo_teacher')
        page.fill('[name=password]',os.environ['DEMO_TEACHER_PASSWORD'])
        page.click('.login-btn')
        page.wait_for_url('**/teacher/home')
        shot(page,f'campus{width}')
        for path in ['students','courses','logs','homework/publish','homework/1/submissions','submission/grade/1']:
            resp=page.goto(url+'teacher/'+path)
            assert resp.status==200,(path,resp.status)
            shot(page,path.split('/')[-1]+str(width))
        page.goto(url+'logout')
        page.fill('[name=username]', '0001' if width>400 else '0003')
        page.fill('[name=password]',os.environ['DEMO_STUDENT_PASSWORD'])
        page.click('.login-btn')
        page.wait_for_url('**/change-password')
        shot(page, 'password'+str(width))
        import secrets
        new='Abc9'+secrets.token_hex(9)
        page.fill('[name=newPassword]',new)
        page.fill('[name=confirmPassword]',new)
        page.click('button[type=submit]')
        page.wait_for_url('**/student/home')
        shot(page, 'student'+str(width))
        for path in ['detail','upload']:
            assert page.goto(url+'student/homework/1/'+path).status==200
            shot(page,path+str(width))
        page.goto("http://127.0.0.1:%d" % int(os.getenv("HOME_PORT","9136")))
        page.wait_for_selector('article')
        shot(page,'home'+str(width))
        page.get_by_text('离家',exact=True).click()
        assert page.locator('.switch[aria-checked=true]').count()==0
        page.get_by_text('书房',exact=True).click()
        assert page.locator('article').count()==2
        page.locator('.switch').first.click()
        page.reload()
        assert page.locator('.switch[aria-checked=true]').count()==1
        page.get_by_text('定时与记录').click()
        page.fill('[type=time]','20:30')
        page.get_by_text('添加定时').click()
        page.get_by_text('取消',exact=True).click()
        page.on('dialog',lambda d:d.accept())
        page.get_by_text('重置',exact=True).click()
        page.get_by_text('返回设备').click()
        assert page.locator('.switch[aria-checked=true]').count()==3
        assert not errors, errors
        page.close()
    browser.close()
