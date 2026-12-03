import importlib
import json
import os
import sys
import tempfile
import unittest
from datetime import date
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'scripts'))
import member_config
import generate_daily as daily
import maintain


class MaintenanceTests(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory()
        self.old=Path.cwd()
        os.chdir(self.tmp.name)
        self.addCleanup(self.tmp.cleanup)
        self.addCleanup(os.chdir,self.old)
        self.members=[{'username':'java-user','name':'Java','languages':['java'],'active':True},
                      {'username':'py-user','name':'Python','languages':['python'],'active':True},
                      {'username':'inactive','name':'Inactive','languages':['java'],'active':False}]
        Path('members.json').write_text(json.dumps({'members':self.members}),encoding='utf-8')
        self.target=date(2026,12,2)
        self.links=[('베스트앨범','https://school.programmers.co.kr/learn/courses/30/lessons/42579')]

    def test_member_languages_and_active(self):
        result=member_config.ordered_members(['py-user','inactive','java-user'])
        self.assertEqual([x['username'] for x in result],['py-user','java-user'])
        self.assertEqual(result[0]['languages'],['python'])
        self.assertRaises(ValueError,member_config.ordered_members,['unknown'])

    def test_member_readme_idempotent(self):
        text='<table><tr><td>https://github.com/java-user</td></tr></table>\n### daily\n'
        first=member_config.sync_readme(text)
        self.assertEqual(member_config.sync_readme(first),first)
        self.assertIn('Python-3776AB',first)
        self.assertTrue(first.endswith('### daily\n'))

    def test_duplicate_members(self):
        Path('members.json').write_text(json.dumps({'members':self.members+[self.members[0]]}),encoding='utf-8')
        with self.assertRaises(ValueError): member_config.load_members()

    def test_repair_preserves_solution_and_extensions(self):
        active=member_config.ordered_members(['java-user','py-user'])
        history={}
        maintain.generate(self.target,self.links,active,history,repair=True)
        folder=Path('problem_solve/2026-12/12-02/[PGS] 베스트앨범')
        self.assertTrue((folder/'java-user.java').exists())
        self.assertTrue((folder/'py-user.py').exists())
        self.assertFalse((folder/'py-user.java').exists())
        path=folder/'java-user.java'
        path.write_text('submitted solution',encoding='utf-8')
        maintain.generate(self.target,self.links,active,history,repair=True)
        self.assertEqual(path.read_text(encoding='utf-8'),'submitted solution')
        self.assertEqual(len(history[self.links[0][1]]),1)

    def test_duplicate_problem_other_date(self):
        history={self.links[0][1]:[{'date':'2026-11-01','title':'Earlier','url':self.links[0][1]}]}
        with self.assertRaises(ValueError): maintain.generate(self.target,self.links,self.members,history)
        self.assertFalse(Path('problem_solve').exists())

    def test_refuse_replacing_existing_problem(self):
        active=member_config.ordered_members(['java-user','py-user'])
        maintain.generate(self.target,self.links,active,{})
        with self.assertRaises(ValueError): maintain.generate(self.target,[('Other','https://acmicpc.net/problem/1000')],active,{})

    def test_bad_links(self):
        for links in [[('A','not-a-url')], self.links*2]:
            with self.assertRaises(ValueError): maintain.validate_links(links)

    def test_explicit_year(self):
        active=member_config.ordered_members(['java-user'])
        maintain.generate(date(2025,12,31),self.links,active,{},repair=True)
        self.assertTrue(Path('problem_solve/2025-12/12-31/README.md').exists())


    def test_missing_past_block_still_refreshes(self):
        Path('README.md').write_text(chr(10).join([
            '<table><tr><td>https://github.com/java-user</td></tr></table>',
            '### 🟨 01-01 데일리 문제',
            '[A](https://acmicpc.net/problem/1000)', '']),encoding='utf-8')
        Path('problem-duty.json').write_text(json.dumps({'order':['java-user']}),encoding='utf-8')
        with patch.object(maintain,'datetime') as clock, \
             patch.object(maintain.update_duty,'main') as duty, patch.object(maintain.update_grass,'main') as grass:
            clock.now.return_value.date.return_value=date(2026,1,2)
            with patch.object(daily,'resolve_daily_date',return_value=date(2026,1,1)):
                errors=maintain.reconcile('normal')
        self.assertIn('use repair mode',errors[0])
        duty.assert_called_once()
        grass.assert_called_once()
        self.assertFalse(Path('problem_solve/2026-01').exists())


if __name__=='__main__': unittest.main()
