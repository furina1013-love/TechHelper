#!/usr/bin/env python3
"""Pull the built jar assets of a GitHub Release into ./dist.

Usage: python3 tools/pull_release.py [tag]   (no tag = latest release)
Reads the token from ../_private/tokens/githubtoken.txt or GITHUB_TOKEN.
"""
import hashlib
import json
import os
import subprocess
import sys
import urllib.request

REPO = 'furina1013-love/TechHelper'
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def token():
    path = os.path.join(os.path.dirname(ROOT), '_private', 'tokens', 'githubtoken.txt')
    if not os.path.isfile(path):
        path = os.path.join(os.path.dirname(ROOT), '_private', 'tokens', 'githubtoken.txt')
    if os.path.isfile(path):
        return open(path, encoding='utf-8').read().strip()
    return os.environ.get('GITHUB_TOKEN')


def get(url, accept):
    req = urllib.request.Request(url, headers={'User-Agent': 'tech_helper', 'Accept': accept})
    if token():
        req.add_header('Authorization', 'Bearer ' + token())
    return urllib.request.urlopen(req, timeout=60).read()


def download(url, target):
    cmd = ['curl', '-sL', '--max-time', '300', '-H', 'Accept: application/octet-stream', '-o', target]
    if token():
        cmd += ['-H', 'Authorization: Bearer ' + token()]
    cmd.append(url)
    subprocess.run(cmd, check=True)


def main():
    tag = sys.argv[1] if len(sys.argv) > 1 else None
    dest = os.environ.get('DEST', os.path.join(ROOT, 'dist'))
    if tag is None:
        tag = json.loads(get(f'https://api.github.com/repos/{REPO}/releases/latest', 'application/vnd.github+json'))['tag_name']
    release = json.loads(get(f'https://api.github.com/repos/{REPO}/releases/tags/{tag}', 'application/vnd.github+json'))
    os.makedirs(dest, exist_ok=True)
    print(release['tag_name'], '->', dest)
    sums = []
    for asset in release.get('assets', []):
        if not asset['name'].endswith('.jar'):
            continue
        target = os.path.join(dest, asset['name'])
        download(asset['url'], target)
        data = open(target, 'rb').read()
        digest = hashlib.sha256(data).hexdigest()
        sums.append(f'{digest}  {asset["name"]}')
        print('  ' + asset['name'].ljust(45) + f' {len(data)} bytes  sha256:{digest[:16]}')
    with open(os.path.join(dest, 'SHA256SUMS.txt'), 'w', encoding='utf-8') as f:
        f.write('\n'.join(sums) + '\n')


if __name__ == '__main__':
    main()
