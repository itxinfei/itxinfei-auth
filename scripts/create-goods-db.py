"""
作者：心飞为你飞
主页：https://gitee.com/itxinfei
仓库：https://gitee.com/itxinfei/itxinfei-auth
描述：在 88 MySQL 建 itxinfei_goods 库并导入商品表（复用状态机切分脚本的解法，CRLF 规范化）
"""
import pymysql


def split_statements(sql):
    stmts, buf = [], ''
    in_str = in_line = in_block = False
    i, n = 0, len(sql)
    while i < n:
        c = sql[i]
        nxt = sql[i + 1] if i + 1 < n else ''
        if in_line:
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
                      connect_timeout=10)
cur = conn.cursor()
try:
    cur.execute("CREATE DATABASE IF NOT EXISTS itxinfei_goods DEFAULT CHARACTER SET utf8mb4")
    cur.execute("USE pd_goods")
    with open('itxinfei_goods_info.sql', 'rb') as f:
        sql = f.read().decode('utf-8', errors='ignore').replace('\r\n', '\n')
    for s in split_statements(sql):
        cur.execute(s)
    conn.commit()
    cur.execute("SELECT TABLE_NAME FROM information_schema.tables WHERE table_schema='itxinfei_goods'")
    print('pd_goods tables:', [r[0] for r in cur.fetchall()])
except Exception as e:
    conn.rollback()
    print('FAIL:', str(e)[:300])
    raise
finally:
    conn.close()
