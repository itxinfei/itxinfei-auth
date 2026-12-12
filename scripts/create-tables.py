"""
作者：心飞为你飞
主页：https://gitee.com/itxinfei
仓库：https://gitee.com/itxinfei/itxinfei-auth
描述：在 88 pd_auth 库执行 dump 建表（状态机切分语句，正确跳过字符串与注释）
"""
import pymysql


def split_statements(sql):
    """状态机切分：只在字符串/注释外的分号处切分。"""
    stmts, buf = [], ''
    in_str = in_line = in_block = False
    i = 0
    n = len(sql)
    while i < n:
        c = sql[i]
        nxt = sql[i + 1] if i + 1 < n else ''
        if in_line:
            # 注释内容直接丢弃，不进 buf（避免 -- 被拆成 - 导致语法错）
            if c == '\n':
                in_line = False
                buf += '\n'
        elif in_block:
            if c == '*' and nxt == '/':
                in_block = False
                i += 1
        elif in_str:
            buf += c
            if c == '\\':
                buf += sql[i + 1]
                i += 1
            elif c == "'":
                in_str = False
        else:
            if c == '-' and nxt == '-':
                in_line = True
                i += 1
            elif c == '/' and nxt == '*':
                in_block = True
                i += 1
            elif c == "'":
                in_str = True
                buf += c
            elif c == ';':
                s = buf.strip()
                if s:
                    stmts.append(s)
                buf = ''
            else:
                buf += c
        i += 1
    s = buf.strip()
    if s:
        stmts.append(s)
    return stmts


conn = pymysql.connect(host='192.168.20.88', port=3306, user='root', password='123456',
                       database='itxinfei_auth', connect_timeout=10)
cur = conn.cursor()
try:
    with open('itxinfei_auth.sql', 'rb') as f:
        sql = f.read().decode('utf-8', errors='ignore')
    sql = sql.replace('\r\n', '\n')  # CRLF 会让 MySQL 的 -- 注释失效（要求 -- 后跟空格）
    stmts = split_statements(sql)
    print('stmt count=%d' % len(stmts))
    for idx, s in enumerate(stmts[:3]):
        print('--- stmt[%d] head ---' % idx)
        print(repr(s[:200]))
    for s in stmts:
        cur.execute(s)
    conn.commit()
    print('executed OK, %d statements' % len(stmts))
except Exception as e:
    conn.rollback()
    print('FAIL:', str(e)[:300])
    raise
finally:
    cur.execute("SELECT TABLE_NAME FROM information_schema.tables WHERE table_schema='itxinfei_auth' ORDER BY TABLE_NAME")
    tables = [r[0] for r in cur.fetchall()]
    print('tables now (%d):' % len(tables))
    print(tables)
    conn.close()
