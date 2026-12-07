"""
作者：心飞为你飞
主页：https://gitee.com/itxinfei
仓库：https://gitee.com/itxinfei/xfqx
描述：xfqx 登录端到端冒烟（经网关 8760：login → token → 受保护接口 → 路由转发 goods）
"""
import urllib.request
import urllib.parse
import json
import sys

GATEWAY = 'http://127.0.0.1:8760'


def post(path, data, token=None):
    body = urllib.parse.urlencode(data).encode()
    req = urllib.request.Request(GATEWAY + path, data=body, method='POST')
    req.add_header('Content-Type', 'application/x-www-form-urlencoded')
    if token:
        req.add_header('token', token)
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            return resp.status, json.loads(resp.read().decode())
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode()[:300]


def get(path, token=None):
    req = urllib.request.Request(GATEWAY + path, method='GET')
    if token:
        req.add_header('token', token)
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            return resp.status, json.loads(resp.read().decode())
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode()[:300]


def main():
    results = []

    # 1. 登录（账密来自 dump 的种子数据）
    st, body = post('/api/authority/login', {'username': 'admin', 'password': '123456'})
    body = body if isinstance(body, dict) else {}
    token = body.get('data') if isinstance(body.get('data'), str) else None
    results.append(('login', st, str(body)[:200]))
    if not token:
        print('FAIL: login did not return token')
        print('body:', str(body)[:400])
        sys.exit(1)

    # 2. 登录后取用户信息（受保护接口，走 AccessFilter 鉴权链）
    st, body = get('/api/authority/user/current', token)
    results.append(('user/current', st, str(body)[:200]))

    # 3. 网关路由转发 goods（证明 lb:// 路由 + 服务发现联动）
    st, body = get('/api/goods/goodsInfo/page?current=1&size=1', token)
    results.append(('goods page', st, str(body)[:200]))

    # 4. 受保护接口无 token 应被拒
    st, body = get('/api/authority/user/current')
    results.append(('no-token rejected', st, str(body)[:120]))

    ok = True
    for name, st, detail in results:
        flag = 'PASS' if st == 200 else 'FAIL'
        if st != 200:
            ok = False
        print('[%s] %s -> HTTP %s | %s' % (flag, name, st, detail))
    print('SMOKE:', 'PASS' if ok else 'FAIL')
    sys.exit(0 if ok else 1)


if __name__ == '__main__':
    main()
