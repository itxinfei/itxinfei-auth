#!/usr/bin/env bash
echo "== TABLES =="
mysql -h127.0.0.1 -uroot -p123456 itxinfei_auth -e "SHOW TABLES;" 2>&1 | grep pd_
echo "== COUNTS =="
mysql -h127.0.0.1 -uroot -p123456 itxinfei_auth -e "SELECT COUNT(*) menu FROM pd_auth_menu; SELECT COUNT(*) resource FROM pd_auth_resource; SELECT COUNT(*) role FROM pd_auth_role;" 2>&1
