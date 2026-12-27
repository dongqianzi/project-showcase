"""Local single-desk simulation. Python 3.9+, no third-party modules."""
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
import json
import sqlite3

ROOT = Path(__file__).resolve().parents[1] / 'portfolio' / 'hotel'
TRANSITIONS = ((1, 2), (2, 0), (3,), (0,))


def seed(db):
    db.execute('DELETE FROM rooms')
    db.execute('DELETE FROM bills')
    for i, s in enumerate((0, 2, 1, 0, 3, 2, 0, 2, 1, 0, 2, 0)):
        t = i % 3
        db.execute('INSERT INTO rooms VALUES(?,?,?,?,?)',
                   (101 + i//4*100 + i%4, s, t, (268, 328, 568)[t], 1+t if s in (1, 2) else 0))


def setup(db):
    db.row_factory = sqlite3.Row
    with db:
        db.execute('CREATE TABLE IF NOT EXISTS rooms(id INTEGER PRIMARY KEY,s INTEGER,t INTEGER,rate INTEGER,n INTEGER)')
        db.execute('CREATE TABLE IF NOT EXISTS bills(id INTEGER,n INTEGER,amount INTEGER)')
        db.execute('CREATE TABLE IF NOT EXISTS meta(version INTEGER)')
        if not db.execute('SELECT version FROM meta').fetchone():
            db.execute('INSERT INTO meta VALUES(0)')
            seed(db)


def snapshot(db):
    return dict(version=db.execute('SELECT version FROM meta').fetchone()[0],
                rooms=list(map(dict, db.execute('SELECT * FROM rooms ORDER BY id'))),
                bills=list(map(dict, db.execute('SELECT * FROM bills ORDER BY rowid DESC'))))


def change(db, data):
    if not isinstance(data, dict) or any(type(data.get(k)) is not int for k in ('version','id','action','n')):
        raise ValueError
    room, action, n = data['id'], data['action'], data['n']
    if not 1 <= n <= 14 or action < 0:
        raise ValueError
    with db:
        if not db.execute('UPDATE meta SET version=version+1 WHERE version=?', (data['version'],)).rowcount:
            raise ValueError
        if room == 0 and action == 0:
            seed(db)
        else:
            r = db.execute('SELECT * FROM rooms WHERE id=?', (room,)).fetchone()
            if not r or action >= len(TRANSITIONS[r['s']]):
                raise ValueError
            target = TRANSITIONS[r['s']][action]
            if r['s'] == 2:
                db.execute('INSERT INTO bills VALUES(?,?,?)', (room, r['n'], r['rate']*r['n']))
            nights = (r['n'] or n) if target in (1, 2) else 0
            db.execute('UPDATE rooms SET s=?,n=? WHERE id=?', (target,nights,room))
        return snapshot(db)


class Handler(BaseHTTPRequestHandler):
    def reply(self, body, mime='application/json'):
        self.send_response(200)
        self.send_header('Content-Type', mime+'; charset=utf-8')
        self.send_header('Cache-Control', 'no-store')
        self.end_headers()
        self.wfile.write(body if isinstance(body, bytes) else json.dumps(body).encode())

    def do_GET(self):
        if self.headers.get('Host') != '127.0.0.1:8765':
            return self.send_error(403)
        if self.path == '/api':
            return self.reply(snapshot(db))
        if self.path == '/':
            return self.reply((ROOT/'index.html').read_bytes().replace(b'<body>', b'<body data-sqlite="yes">'), 'text/html')
        if self.path in ('/hotel.js','/hotel.css'):
            return self.reply((ROOT/self.path[1:]).read_bytes(), 'text/javascript' if self.path.endswith('js') else 'text/css')
        self.send_error(404)

    def do_POST(self):
        if (self.path != '/api' or self.headers.get('Host') != '127.0.0.1:8765'
                or self.headers.get('Origin') != 'http://127.0.0.1:8765'
                or self.headers.get_content_type() != 'application/json'):
            return self.send_error(403)
        try:
            size = int(self.headers.get('Content-Length', '0'))
            if not 0 < size <= 1024:
                raise ValueError
            result = change(db, json.loads(self.rfile.read(size)))
        except (ValueError, OverflowError):
            return self.send_error(409)
        self.reply(result)


if __name__ == '__main__':
    db = sqlite3.connect(Path(__file__).with_name('demo.sqlite'))
    setup(db)
    HTTPServer(('127.0.0.1', 8765), Handler).serve_forever()
