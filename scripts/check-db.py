import pymysql

conn = pymysql.connect(host='192.168.20.88', port=3306, user='root', password='123456', connect_timeout=10)
cur = conn.cursor()
cur.execute("SELECT TABLE_NAME FROM information_schema.tables WHERE table_schema='itxinfei_auth' ORDER BY TABLE_NAME")
tables = [r[0] for r in cur.fetchall()]
print('pd_auth tables (%d):' % len(tables))
print(tables)
# 对照 SQL dump 里的表
import re
dump = open('itxinfei_auth.sql', 'rb').read().decode('utf-8', errors='ignore')
dump_tables = re.findall(r'CREATE TABLE `([a-z_]+)`', dump)
print('dump tables (%d):' % len(dump_tables))
print(dump_tables)
missing = [t for t in dump_tables if t not in tables]
extra = [t for t in tables if t not in dump_tables]
print('MISSING on server:', missing)
print('EXTRA on server:', extra)
conn.close()
