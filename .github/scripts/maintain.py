"""Reconcile generated files; explicit repair never replaces solutions."""
import argparse
import sys
from datetime import date, datetime
from pathlib import Path
from urllib.parse import urlsplit

import generate_daily as daily
import update_duty
import update_grass
from member_config import ordered_members, sync_readme

# 문제 등록만 실패하고 담당/잔디는 갱신된 상태. publish.sh와 맞춰야 한다.
REGISTRATION_FAILED = 3


def validate_links(links):
    if not links:
        raise ValueError('No problem links')
    names, urls = set(), set()
    for title, url in links:
        if not title.strip() or urlsplit(url).scheme not in {'http','https'} or not urlsplit(url).hostname:
            raise ValueError(f'Invalid problem: {title} {url}')
        name=daily.build_problem_folder_name(title,url)
        norm=daily.normalize_problem_url(url)
        if name.casefold() in names or norm in urls:
            raise ValueError(f'Duplicate problem or folder: {title}')
        names.add(name.casefold()); urls.add(norm)


def existing_links(target):
    """Support both legacy and current date directories."""
    day=target.strftime('%m-%d')
    paths=[daily.TARGET_ROOT/target.strftime('%Y-%m')/day/'README.md']
    legacy=daily.TARGET_ROOT/day/'README.md'
    if legacy.is_file() and daily.daily_date_from_path(legacy)==target:
        paths.append(legacy)
    return [(p, daily.extract_all_links(p.read_text(encoding='utf-8'))) for p in paths if p.is_file()]


def generate(target, links, members, history, repair=False):
    validate_links(links)
    current=existing_links(target)
    wanted={daily.normalize_problem_url(url) for _,url in links}
    titles={daily.normalize_problem_url(url): title for title,url in links}
    if current:
        for p, old in current:
            old_urls={daily.normalize_problem_url(url) for _,url in old}
            if any(titles.get(daily.normalize_problem_url(u), t) != t for t,u in old):
                raise ValueError(f'Refusing to rename existing problem: {p}')
            if not old_urls.issubset(wanted):
                raise ValueError(f'Refusing to replace existing assignment: {p}')
            if p.parent.parent==daily.TARGET_ROOT:
                if old_urls==wanted:
                    return
                raise ValueError(f'Legacy date requires manual migration: {p}')
    for title,url in links:
        norm=daily.normalize_problem_url(url)
        for old in history.get(norm,[]):
            if old['date']!=target.isoformat():
                raise ValueError(f'이미 출제된 문제: {title} / {old["date"]}')
    # generate_daily_folder accepts explicit date after installer patch.
    daily.generate_daily_folder(target.strftime('%m-%d'), links, members, target_date=target)
    for title,url in links:
        norm=daily.normalize_problem_url(url)
        history.setdefault(norm,[])
        if not any(x['date']==target.isoformat() for x in history[norm]):
            history[norm].append({'date':target.isoformat(),'title':title,'url':url})


def reconcile(mode, repair_date=None, repair_title=None, repair_url=None):
    readme=daily.ROOT_README.read_text(encoding='utf-8')
    members=ordered_members(daily.load_duty_order())
    history=daily.collect_problem_history()
    today=datetime.now(daily.KST).date()
    errors=[]
    if mode=='repair':
        if not repair_date or not repair_title or not repair_url:
            raise ValueError('repair requires target_date, problem_title and problem_url')
        target=date.fromisoformat(repair_date)
        if target>today:
            raise ValueError('Repair date cannot be in the future')
        prior=existing_links(target)
        # Preserve all previously registered links when repairing one missing problem.
        links=[]
        for _, old in prior:
            for title,url in old:
                if daily.normalize_problem_url(url) not in {daily.normalize_problem_url(u) for _,u in links}:
                    links.append((title,url))
        if daily.normalize_problem_url(repair_url) not in {daily.normalize_problem_url(u) for _,u in links}:
            links.append((repair_title,repair_url))
        generate(target,links,members,history,repair=True)
    elif mode=='normal':
        blocks=daily.extract_daily_blocks(readme)
        daily.validate_daily_titles(blocks)
        for title,body in blocks:
            # One bad block must not stop duty/grass updates or other blocks.
            try:
                target=daily.resolve_daily_date(title,today)
                links=daily.extract_links(body)
                if target<today:
                    wanted={daily.normalize_problem_url(u) for _,u in links}
                    recorded={daily.normalize_problem_url(u) for _,old in existing_links(target) for _,u in old}
                    if wanted and wanted.issubset(recorded):
                        print(f'Previously registered date: {target}; no historical changes')
                        continue
                    raise ValueError(f'Past date with missing registration: {target}; use repair mode')
                generate(target,links,members,history)
            except ValueError as error:
                errors.append(f'{title}: {error}')
    elif mode!='refresh':
        raise ValueError(f'Unknown mode: {mode}')
    daily.write_if_changed(daily.HISTORY_FILE,daily.build_history_markdown())
    daily.write_if_changed(daily.ROOT_README,sync_readme(readme))
    update_duty.main()
    update_grass.main()
    return errors


def main():
    p=argparse.ArgumentParser()
    p.add_argument('--mode',choices=['normal','repair','refresh'],default='normal')
    p.add_argument('--target-date'); p.add_argument('--problem-title'); p.add_argument('--problem-url')
    a=p.parse_args()
    errors=reconcile(a.mode,a.target_date,a.problem_title,a.problem_url)
    for message in errors:
        print('::error title=문제 생성 실패::'+daily.escape_github_annotation(message))
    if errors:
        sys.exit(REGISTRATION_FAILED)


if __name__=='__main__':
    main()
