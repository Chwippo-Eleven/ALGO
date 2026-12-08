"""Validated roster shared by folder generation, duty and grass."""
import html
import json
import re
from pathlib import Path

SUPPORTED = {"java", "python", "swift", "c++", "cpp", "c", "javascript", "typescript", "kotlin"}


def load_members(path=Path('members.json')):
    rows = json.loads(path.read_text(encoding='utf-8'))['members']
    if not isinstance(rows, list) or not rows:
        raise ValueError('members.json: members must be a nonempty list')
    seen = set()
    for row in rows:
        username = row.get('username')
        if not isinstance(username, str) or not re.fullmatch(r'[A-Za-z0-9-]{1,39}', username):
            raise ValueError(f'Invalid username: {username!r}')
        if username.casefold() in seen:
            raise ValueError(f'Duplicate member: {username}')
        seen.add(username.casefold())
        if not isinstance(row.get('name'), str) or not row['name'].strip():
            raise ValueError(f'Missing name: {username}')
        if type(row.get('active')) is not bool:
            raise ValueError(f'Missing active flag: {username}')
        langs = row.get('languages')
        if not isinstance(langs, list) or not langs or any(not isinstance(x, str) or x not in SUPPORTED for x in langs) or len(set(langs)) != len(langs):
            raise ValueError(f'Invalid languages: {username}')
    return rows


def active_members():
    return {r['username']: r['name'] for r in load_members() if r['active']}


def ordered_members(order):
    rows = {r['username'].casefold(): r for r in load_members()}
    unknown = [u for u in order if u.casefold() not in rows]
    if unknown:
        raise ValueError(f'Unknown duty members: {unknown}')
    result = [rows[u.casefold()] for u in order if rows[u.casefold()]['active']]
    if not result:
        raise ValueError('No active duty members')
    return result


def sync_readme(text):
    # Keep the original member-table layout (five members per row).
    start, end = '<!-- ALGO_MEMBERS:START -->', '<!-- ALGO_MEMBERS:END -->'
    colors = {'java': ('Java','007396','openjdk'), 'python': ('Python','3776AB','python'),
              'swift': ('Swift','F05138','swift'), 'c++': ('C%2B%2B','00599C','cplusplus'),
              'cpp': ('C%2B%2B','00599C','cplusplus'), 'c': ('C','A8B9CC','c'),
              'javascript': ('JavaScript','F7DF1E','javascript'), 'typescript': ('TypeScript','3178C6','typescript'),
              'kotlin': ('Kotlin','7F52FF','kotlin')}
    rows = load_members()
    table = ['<table>']
    for i in range(0,len(rows),5):
        group = rows[i:i+5]
        table.append('  <tr>')
        for r in group:
            u=r['username']; table.append(f'    <td align="center"><a href="https://github.com/{u}"><img src="https://avatars.githubusercontent.com/{u}" width="150px;" alt="{u}"></a></td>')
        table.extend(['  </tr>','  <tr>'])
        for r in group:
            u=r['username']; name=html.escape(r['name']); table.append(f'    <td align="center"><a href="https://github.com/{u}"><b>{name}</b></a></td>')
        table.extend(['  </tr>','  <tr>'])
        for r in group:
            badges=[]
            for lang in r['languages']:
                label,color,logo=colors[lang]
                badges.append(f'<img src="https://img.shields.io/badge/{label}-{color}.svg?&style=for-the-badge&logo={logo}&logoColor=white">')
            table.append('    <td align="center">'+' '.join(badges)+'</td>')
        table.append('  </tr>')
    table.append('</table>')
    block=start+'\n'+'\n'.join(table)+'\n'+end
    if start in text or end in text:
        if text.count(start)!=1 or text.count(end)!=1 or text.index(start)>text.index(end):
            raise ValueError('Invalid member section markers')
        return text[:text.index(start)]+block+text[text.index(end)+len(end):]
    pattern=r'(<table\b[^>]*>[\s\S]*?</table>)'
    matches=[m for m in re.finditer(pattern,text,re.I) if 'github.com/' in m.group()]
    if len(matches)!=1:
        raise ValueError('Expected exactly one README member table')
    m=matches[0]
    return text[:m.start()]+block+text[m.end():]
