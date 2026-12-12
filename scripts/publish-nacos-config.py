"""
作者：心飞为你飞
主页：https://gitee.com/itxinfei
仓库：https://gitee.com/itxinfei/itxinfei-auth
描述：向 88 Nacos 的 itxinfei-auth 命名空间发布 Boot 4 兼容配置集，端点按变体试探
"""
import urllib.request
import urllib.parse
import json
import time
import sys

BASE = 'http://192.168.20.88:8848'
NS = '78149618-da54-4184-81a6-43b68d18d529'
GROUP = 'DEFAULT_GROUP'
CONFIG_DIR = r'D:\MyCode\itxinfei-auth\scripts\nacos-config-boot4'

CONFIGS = [
    'common.yml',
    'mysql.yml',
    'redis.yml',
    'itxinfei-auth-gateway.yml',
    'itxinfei-auth-auth-server.yml',
    'itxinfei-auth-goods-server.yml',
]


def http(method, url, data=None, headers=None):
    req = urllib.request.Request(url, data=data, method=method)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            return resp.status, resp.read().decode('utf-8', errors='ignore')
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode('utf-8', errors='ignore')


def login():
    body = urllib.parse.urlencode({'username': 'nacos', 'password': '123456'}).encode()
    status, text = http('POST', BASE + '/nacos/v1/auth/login', data=body)
    token = json.loads(text)['accessToken']
    print('login OK, token len=%d' % len(token))
    return token


def publish(token, data_id, content):
    """发布变体按序试探，第一个 200 即成功。content 的位置是关键变量。"""
    candidates = [
        # 变体1：v3 admin，参数名按报错修正为 groupName
        ('POST', BASE + '/nacos/v3/admin/cs/config',
         {'dataId': data_id, 'groupName': GROUP, 'namespaceId': NS, 'content': content}),
    ]
    for tag, (method, url, params) in enumerate(candidates, 1):
        query = params
        body = None
        full = url + '?' + urllib.parse.urlencode(query)
        if full.endswith('?') or '&' in full.split('?')[0]:
            pass
        try:
            status, text = http(method, full, data=body,
                               headers={'Authorization': 'Bearer ' + token})
            if status in (200, 201):
                print('  published via variant %d (%s)' % (tag, url.split('/nacos')[1]))
                return True, tag
            else:
                print('  variant %d => HTTP %s: %s' % (tag, status, text[:100]))
        except Exception as e:
            print('  variant %d => %s' % (tag, str(e)[:100]))
    return False, None


def verify(token, data_id, variant):
    """回读校验。"""
    for url in ['%s/nacos/v3/admin/cs/config?dataId=%s&groupName=%s&namespaceId=%s' % (BASE, data_id, GROUP, NS),
                '%s/nacos/v3/admin/cs/config?dataId=%s&group=%s&namespaceId=%s' % (BASE, data_id, GROUP, NS)]:
        try:
            status, text = http('GET', url, headers={'Authorization': 'Bearer ' + token})
            if status == 200 and len(text) > 50:
                with open(CONFIG_DIR + '\\' + data_id, 'r', encoding='utf-8') as f:
                    source = f.read()
                match = text.strip() == source.strip()
                print('  readback len=%d match=%s (via %s)' % (
                    len(text), match, url.split('/nacos')[1].split('?')[0]))
                return True
        except Exception:
            continue
    return False


def main():
    token = login()
    ok = fail = 0
    # 先单点试探，只试 variants 1/2（content query vs body）
    for name in CONFIGS:
        print('publish %s ...' % name)
        with open(CONFIG_DIR + '\\' + name, 'r', encoding='utf-8') as f:
            content = f.read()
        success, variant = publish(token, name, content)
        if success:
            if verify(token, name, variant):
                ok += 1
            else:
                print('  WARN: readback failed')
                fail += 1
        else:
            print('  FAIL: all variants rejected')
            fail += 1
        time.sleep(0.3)
    print('DONE: ok=%d fail=%d' % (ok, fail))
    sys.exit(0 if fail == 0 else 1)


if __name__ == '__main__':
    main()
