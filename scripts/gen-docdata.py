#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""扫 auth 仓库真实 Controller 注解，生成 docs/site/doc-data.js（不编数据）。

用法：python scripts/gen-docdata.py
产物：docs/site/doc-data.js（window.__DOC_DATA__，含 README.md 与「模块与接口.md」两个键）
注意：通用发布脚本 publish-site.ps1 只收 md，不会扫 Controller，不要用它覆盖本产物。
"""
import re
import os
import io
import sys

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(REPO, "docs", "site", "doc-data.js")

java_files = []
for root, dirs, files in os.walk(REPO):
    dirs[:] = [d for d in dirs if d not in ("target", ".git", "node_modules", "dist", ".site-publish")]
    for f in files:
        if f.endswith(".java") and "controller" in root.replace("\\", "/").lower() \
                and "demo" not in root.replace("\\", "/").lower():
            java_files.append(os.path.join(root, f))

# 解析每个文件：类级 @RequestMapping + 方法级映射 + Swagger 注释
modules = []  # {name, base, endpoints:[(method, path, desc)]}
for path in java_files:
    text = io.open(path, encoding="utf-8").read()
    m = re.search(r'class\s+(\w+)', text)
    if not m:
        continue
    cls = m.group(1)
    base = ""
    bm = re.search(r'@RequestMapping\(\s*(?:value\s*=\s*)?["\']([^"\']*)["\']', text)
    if bm:
        base = bm.group(1)
    # 类上方注释块
    pre = text[:m.start()]
    title = cls
    tm = re.findall(r'^\s*\*\s*(.+)$', pre)
    if tm:
        title = tm[-1].strip() or cls
    eps = []
    # 逐行扫方法映射注解
    lines = text.splitlines()
    i = 0
    while i < len(lines):
        ln = lines[i]
        mm = re.match(r'\s*@(Get|Post|Put|Delete|Patch)Mapping(?:\(\s*(?:value\s*=\s*)?["\']([^"\']*)["\'])?', ln)
        if mm:
            method, sub = mm.group(1).upper(), mm.group(2) or ""
            # 向上找最近的方法签名（跳过其它注解行）
            j = i + 1
            sig = ""
            while j < len(lines) and j < i + 12:
                s = lines[j].strip()
                if s.startswith("public ") or s.startswith("private ") or s.startswith("protected "):
                    sig = s
                    break
                if s.startswith("@"):
                    j += 1
                    continue
                break
            # 摘方法名
            mn = re.search(r'\b(\w+)\s*\(', sig)
            method_name = mn.group(1) if mn else ""
            # 摘 Swagger 注释（@ApiOperation）
            desc = ""
            api = re.search(r'@ApiOperation\(\s*(?:value\s*=\s*)?["\']([^"\']*)["\']', "\n".join(lines[max(0, i - 6):i + 1]))
            if api:
                desc = api.group(1)
            full = (base.rstrip("/") + "/" + sub.lstrip("/")) if sub else base
            full = re.sub(r"/+", "/", full)
            if full:
                eps.append((method, full, desc or method_name))
        i += 1
    if eps:
        modules.append({"title": title, "base": base, "eps": eps})

# 生成 md
md = ["# 模块与接口", "",
      "> 数据由脚本从仓库真实 Controller 注解扫描生成，无手工编造。",
      "", "| Method | Path | 说明 |", "|---|---|---|"]
for mod in modules:
    md.append(f"## {mod['title']}" + (f"（`{mod['base']}`）" if mod['base'] else ""))
    md.append("")
    for method, path, desc in mod["eps"]:
        md.append(f"| {method} | {path} | {desc} |")

api_md = "\n".join(md)

readme = io.open(os.path.join(REPO, "README.md"), encoding="utf-8").read()

js = f"""// 作者：心飞为你飞
// 主页：https://gitee.com/itxinfei
// 仓库：https://github.com/itxinfei/itxinfei-auth
// 描述：文档数据包——README 与接口清单，由脚本从仓库真实内容生成
window.__DOC_DATA__ = {{
  "README.md": {readme!r},
  "模块与接口.md": {api_md!r}
}};
"""
if not api_md.strip():
    print("NO_ENDPOINTS", file=sys.stderr)
    sys.exit(1)
io.open(OUT, "w", encoding="utf-8", newline="\n").write(js)
print(f"OK modules={len(modules)} endpoints={sum(len(m['eps']) for m in modules)} bytes={os.path.getsize(OUT)}")
