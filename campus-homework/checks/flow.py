"""Run only against a freshly started, empty local demo database."""
from io import BytesIO
import os, secrets, zipfile
from playwright.sync_api import sync_playwright
from openpyxl import Workbook, load_workbook

URL = "http://127.0.0.1:" + str(int(os.getenv("DEMO_PORT", "9134")))
T = "/teacher/"
S = "/student/homework/1/"
H = T + "homework/1/"
answer = b"SELECT * FROM course;"
new_password = secrets.token_hex(12) + "Ab4"


def post(client, path, **fields):
    if "file" in fields:
        res = client.post(path, multipart=fields, max_redirects=0)
    else:
        res = client.post(path, form=fields, max_redirects=0)
    assert res.status == 302, (path, res.status, res.text()[:200])
    return res.headers["location"].split(";")[0]


def file(name, content):
    return dict(name=name, mimeType="application/octet-stream", buffer=content)


def roster(rows):
    book = Workbook()
    book.active.append(["专业", "班级", "学号", "姓名"])
    for number, group in rows:
        book.active.append(["计算机", group, number, "示例" + number])
    stream = BytesIO()
    book.save(stream)
    return file("roster.xlsx", stream.getvalue())


def get(client, path):
    r = client.get(path, max_redirects=0)
    assert r.status == 200, (path, r.status, r.body()[:150])
    return r.body()


def run(play):
    def login(number):
        c = play.request.new_context(base_url=URL)
        assert c.get(T+"home", max_redirects=0).status == 302
        get(c, "/")
        teacher = number == "demo_teacher"
        password = os.environ["DEMO_" + ("TEACHER" if teacher else "STUDENT") + "_PASSWORD"]
        location = post(c, "/login", username=number, password=password)
        if not teacher:
            assert location.endswith("/change-password")
            assert c.get("/student/home", max_redirects=0).headers["location"].endswith("/change-password")
            assert post(c, "/change-password", newPassword=new_password,
                        confirmPassword=new_password).endswith("/student/home")
            assert c.get(T+"home").status == 403
            get(c, "/student/home")
        return c

    t = login("demo_teacher")
    for path in ["home", "students", "courses", "logs", "homework/publish"]:
        get(t, T+path)
    assert t.get("/student/home").status == 403
    post(t, T+"courses/add", courseName="数据库系统", className="软件一班", description="实验课")
    add = T+"students/import"
    undo = T+"students/undo-import"
    post(t, add, file=roster([("0099", "软件二班")]))
    assert b"0099" in get(t, T+"students")
    post(t, undo)
    assert b"0099" not in get(t, T+"students")
    post(t, add, file=roster([("0001", "软件一班"), ("0002", "软件二班"), ("0003", "软件一班")]))
    post(t, T+"homework/publish", courseId="1", title="实验一 · 数据库查询",
         deadline="2030-05-20T18:00", requirement="完成课程查询并提交 SQL 文件", file=file("实验.txt", b"task"))
    a, b = login("0001"), login("0002")
    assert b.get(S+"attachment").status == 404
    assert post(b, S+"upload", file=file("b.txt", b"b")).endswith("/student/home")
    assert get(a, S+"attachment") == b"task"
    get(a, S+"upload")
    post(a, S+"upload", file=file("query.sql", answer))
    assert "undoBlocked=true" in post(t, undo)
    assert get(t, T+"submission/download/1") == answer
    with zipfile.ZipFile(BytesIO(get(t, H+"download-zip"))) as z:
        assert len(z.namelist()) == 1 and z.read(z.namelist()[0]) == answer
    grade = T+"submission/grade/1"
    get(t, grade)
    post(t, grade, score="92", comment="CLEAR")
    assert b"CLEAR" in get(a, S+"detail")
    assert b"0002" not in get(t, H+"submissions")
    sheet = load_workbook(BytesIO(get(t, H+"export-score"))).active
    numbers = [r[4] for r in sheet.iter_rows(min_row=4, values_only=True)]
    print("Excel student numbers", numbers, flush=True)
    assert numbers == ["0001", "0003"]
    assert sheet["I4"].value == 92 and sheet["J4"].value == "CLEAR"
    assert t.post(grade, form=dict(score="101", comment="bad")).status == 400
    assert b"CLEAR" in get(a, S+"detail")
    post(t, add, file=roster([("0003","软件一班"),("0088","软件一班")]))
    post(t, undo)
    page = get(t, T+"students")
    assert b"0003" in page and b"0088" not in page
    assert load_workbook(BytesIO(get(t,T+"logs/export"))).active.max_row > 3
    post(t, T+"students/reset-passwords")
    assert a.get(S+"attachment", max_redirects=0).status == 302
    assert b.get("/student/home", max_redirects=0).status == 302
    print("PASS HTTP roles, roster, rollback, class scope, files, grading, logs")


if __name__ == "__main__":
    with sync_playwright() as p:
        run(p)
