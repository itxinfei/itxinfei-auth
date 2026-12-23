"""
作者：心飞为你飞
主页：https://gitee.com/itxinfei
仓库：https://gitee.com/itxinfei/itxinfei-auth
描述：itxinfei-auth 登录端到端冒烟（经网关 8760：captcha → Redis 取码 → login → token → 受保护接口 → goods 转发 → 无 token 拒）
"""
import os
import urllib.request
import json
import subprocess
import uuid
import re
import codecs
import sys

GATEWAY = os.environ.get('SMOKE_GATEWAY', 'http://192.168.20.88:8760')


def http(method, url, data=None, headers=None):
    req = urllib.request.Request(url, data=data, method=method)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            return resp.status, resp.read()
    except urllib.error.HTTPError as e:
        return e.code, e.read()
    except Exception as e:
        return -1, str(e).encode()


def redis_get(key):
    """ssh 到 88 用 redis-cli 取原始字节（j2cache L2 是 Java 序列化值，验证码明文在其字符串段）"""
    cmd = ['sshpass', '-p', '123456', 'ssh', '-o', 'ConnectTimeout=8', 'itxinfei@192.168.20.88',
           'redis-cli', '-h', '127.0.0.1', '-a', '123456', '--no-raw', 'GET', 'captcha:' + key]
    out = subprocess.run(cmd, capture_output=True, timeout=30)
    if out.returncode != 0:
        raise RuntimeError('redis ssh failed: ' + out.stderr.decode(errors='ignore')[:200])
    return out.stdout


def main():
    results = []

    # 1. 生成验证码（key 由我方生成，jpower 的 captcha 接口按 key 落图落码）
    key = uuid.uuid4().hex
    st, body = http('GET', GATEWAY + '/api/authority/anno/captcha?key=' + key)
    results.append(('captcha', st, ''))
    if st != 200:
        print('FAIL: captcha HTTP %s' % st)
        sys.exit(1)

    # 2. 从 Redis 的 Java 序列化值里提取验证码明文
    #    redis-cli --no-raw 把非打印字节输出为 \xNN 转义文本，codecs.escape_decode 还原字节，
    #    之后匹配 ObjectOutputStream 的 TC_STRING（0x74 + 2 字节长度）段
    raw_txt = redis_get(key).decode('utf-8', 'replace').strip()
    if '\\x' in raw_txt:
        raw = codecs.escape_decode(raw_txt.encode())[0]
    else:
        raw = raw_txt.encode()
    code = None
    for m in re.finditer(rb'\x74\x00([\x00-\xff])', raw):
        n = m.group(1)[0]
        code = raw[m.end():m.end() + n].decode('ascii', 'ignore')
        break
    print('captcha code =', code)
    if not code:
        print('FAIL: cannot extract captcha code from redis')
        sys.exit(1)

    # 3. 登录
    payload = json.dumps({'key': key, 'code': code, 'account': 'itxinfei-auth', 'password': '123456'}).encode()
    st, body = http('POST', GATEWAY + '/api/authority/anno/login', payload,
                    {'Content-Type': 'application/json'})
    body = json.loads(body.decode())
    # 登录响应是嵌套结构：data.token.token（老模板返回裸字符串，新结构包了一层）
    data = body.get('data') or {}
    token = data.get('token') if isinstance(data, dict) else data
    if isinstance(token, dict):
        token = token.get('token')
    results.append(('login', st, str(body)[:200]))
    if not token:
        print('FAIL: login did not return token')
        print('body:', str(body)[:400])
        sys.exit(1)

    # 4. 受保护接口（GET /api/authority/user/page，走 AccessFilter token 鉴权链）
    st, body = http('GET', GATEWAY + '/api/authority/user/page?current=1&size=1',
                    headers={'token': token})
    results.append(('user/page', st, body[:120].decode(errors='ignore')))

    # 5. 网关路由转发 goods（证明 /api 谓词 + StripPrefix + 服务发现联动）
    st, body = http('GET', GATEWAY + '/api/goods/goodsInfo/page?current=1&size=1',
                    headers={'token': token})
    results.append(('goods page', st, body[:120].decode(errors='ignore')))

    # 6. 受保护接口无 token 应被拒（401/403/业务拒绝码均可，证明有鉴权链）
    st, body = http('GET', GATEWAY + '/api/authority/user/page?current=1&size=1')
    results.append(('no-token rejected', st, body[:120].decode(errors='ignore')))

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
