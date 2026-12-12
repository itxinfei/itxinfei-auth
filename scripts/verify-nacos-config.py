"""
作者：心飞为你飞
主页：https://gitee.com/itxinfei
仓库：https://gitee.com/itxinfei/itxinfei-auth
描述：回读 88 Nacos 中 itxinfei-auth 配置，与本地源文件做规范化 diff（去尾部空白/换行差异）
"""
import urllib.request
import urllib.parse
import json
import difflib

BASE = 'http://192.168.20.88:8848'
NS = '78149618-da54-4184-81a6-43b68d18d529'
GROUP = 'DEFAULT_GROUP'
CONFIG_DIR = r'D:\MyCode\itxinfei-auth\scripts\nacos-config-boot4'

CONFIGS = ['common.yml', 'mysql.yml', 'redis.yml', 'itxinfei-auth-gateway.yml',
           'itxinfei-auth-auth-server.yml', 'itxinfei-auth-goods-server.yml']


def norm(s):
    return '\n'.join(line.rstrip() for line in s.split('\n')).strip()


body = urllib.parse.urlencode({'username': 'nacos', 'password': '123456'}).encode()
req = urllib.request.Request(BASE + '/nacos/v1/auth/login', data=body, method='POST')
token = json.loads(urllib.request.urlopen(req, timeout=15).read().decode())['accessToken']

all_ok = True
for name in CONFIGS:
    url = ('%s/nacos/v3/admin/cs/config?dataId=%s&groupName=%s&namespaceId=%s'
           % (BASE, name, GROUP, NS))
    req = urllib.request.Request(url)
    req.add_header('Authorization', 'Bearer ' + token)
    raw = urllib.request.urlopen(req, timeout=15).read().decode('utf-8', errors='ignore')
    try:
        remote = json.loads(raw)['data']['content']
    except Exception:
        remote = raw
    with open(CONFIG_DIR + '\\' + name, 'r', encoding='utf-8') as f:
        local = f.read()
    same = norm(remote) == norm(local)
    print('%s: len remote=%d local=%d normalized-match=%s' % (name, len(remote), len(local), same))
    if not same:
        all_ok = False
        import difflib
        for line in list(difflib.unified_diff(local.splitlines(), remote.splitlines(), 'local', 'remote', lineterm=''))[:20]:
            print('   ', line)

print('RESULT:', 'ALL MATCH' if all_ok else 'DIFF FOUND')
