import sqlite3
import unittest
from server import setup, change, snapshot


class Hotel(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(':memory:')
        setup(self.db)
        self.addCleanup(self.db.close)

    def act(self, action=0, n=1, room=101, version=None):
        if version is None:
            version = snapshot(self.db)['version']
        return change(self.db,dict(id=room, action=action, n=n, version=version))

    def test_cycle(self):
        self.act(n=3)
        self.act()
        self.assertEqual(self.act()['bills'],[dict(id=101,n=3,amount=804)])
        self.assertEqual(self.act()['rooms'][0]['s'],0)

    def test_cancel(self):
        self.act()
        self.assertEqual(self.act(1)['rooms'][0]['n'],0)
        self.assertFalse(snapshot(self.db)['bills'])

    def test_stale_checkout(self):
        self.act(1)
        self.act()
        with self.assertRaises(ValueError):
            self.act(version=1)
        self.assertEqual(len(snapshot(self.db)['bills']),1)

    def test_invalid(self):
        before = snapshot(self.db)
        for kwargs in [dict(n=0),dict(n=15),dict(action=-1),dict(room=999),dict(action=1,room=102)]:
            with self.assertRaises(ValueError):
                self.act(**kwargs)
            self.assertEqual(before,snapshot(self.db))

    def test_reset(self):
        self.act(room=102)
        self.assertEqual(self.act(room=0)['bills'],[])
