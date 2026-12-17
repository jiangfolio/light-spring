#!/usr/bin/env python3
"""IdResp → void (case/API), repository PoConvert → BeanUtil."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def fix_idresp(path: Path) -> bool:
    text = path.read_text(encoding="utf-8")
    if "IdResp_DELETED" not in text:
        return False
    orig = text
    text = re.sub(
        r"import io\.github\.jiangbyte\.light\.types\.response\.IdResp_DELETED;\n", "", text
    )
    text = text.replace("IdResp_DELETED", "VOID_PLACEHOLDER")
    text = text.replace("VOID_PLACEHOLDER create", "void create")
    text = text.replace("ApiResponse<VOID_PLACEHOLDER>", "ApiResponse<Void>")
    text = re.sub(r"\s*return VOID_PLACEHOLDER\.of\([^)]*\);\s*", "\n", text)
    text = re.sub(
        r"return ApiResponse\.ok\(VOID_PLACEHOLDER\.of\([^)]*\)\);",
        "return ApiResponse.ok();",
        text,
    )
    text = re.sub(
        r"return ApiResponse\.ok\(\s*VOID_PLACEHOLDER\.of\(\s*",
        "VOID_MARKER(",
        text,
    )
    # broken partial - fix resource/notice patterns manually after
    text = text.replace("VOID_PLACEHOLDER", "Void")

    text = re.sub(
        r"return ApiResponse\.ok\((\w+Case)\.create\(([^)]*)\)\);",
        r"\1.create(\2);\n        return ApiResponse.ok();",
        text,
    )
    if text != orig:
        path.write_text(text, encoding="utf-8")
        return True
    return False


def load_po_methods(convert_path: Path) -> dict[str, str]:
    """method name -> return type FQCN simple name (unqualified)."""
    text = convert_path.read_text(encoding="utf-8")
    out: dict[str, str] = {}
    for m in re.finditer(r"^    ([\w.]+) (\w+)\(", text, re.M):
        out[m.group(2)] = m.group(1)
    return out


def inline_po_convert_in_repo(repo_path: Path) -> bool:
    text = repo_path.read_text(encoding="utf-8")
    imports = re.findall(
        r"import ([\w.]+)\.infrastructure\.convert\.(\w+);", text
    )
    if not imports:
        return False
    orig = text
    convert_dir = repo_path.parent.parent.parent / "convert"

    # var name -> methods
    var_methods: dict[str, dict[str, str]] = {}
    for _pkg, cname in imports:
        cf = convert_dir / f"{cname}.java"
        if not cf.exists():
            continue
        methods = load_po_methods(cf)
        # find field name
        fm = re.search(rf"private final {cname} (\w+);", text)
        if fm:
            var_methods[fm.group(1)] = methods

    for var, methods in var_methods.items():
        for method, ret in methods.items():
            # convert.toX(arg)
            pat = rf"\b{var}\.{method}\("
            repl = f"BeanUtil.toBean("
            # We'll fix class in next step - store ret type on stack
            text = re.sub(pat, f"__BEAN__{ret}__", text)

    # Fix __BEAN__Type__(arg) -> BeanUtil.toBean(arg, Type.class)
    def bean_fix(m: re.Match) -> str:
        ret = m.group(1)
        arg = m.group(2)
        simple = ret.split(".")[-1]
        return f"BeanUtil.toBean({arg}, {simple}.class)"

    text = re.sub(r"__BEAN__([\w.]+)__\(([^)]+)\)", bean_fix, text)

    # Method references: convert::toEntity on typed streams
    for var, methods in var_methods.items():
        for method, ret in methods.items():
            simple = ret.split(".")[-1]
            text = text.replace(
                f"{var}::{method}",
                f"po -> BeanUtil.toBean(po, {simple}.class)",
            )

    text = re.sub(
        r"import [\w.]+\.infrastructure\.convert\.\w+;\n", "", text
    )
    text = re.sub(r"\n    private final \w+PoConvert \w+;\n", "\n", text)

    if "BeanUtil.toBean" in text and "import cn.hutool.core.bean.BeanUtil;" not in text:
        if "import cn.hutool" in text:
            text = text.replace(
                "import cn.hutool",
                "import cn.hutool.core.bean.BeanUtil;\nimport cn.hutool",
                1,
            )
        else:
            text = re.sub(
                r"(package [^\n]+\n)",
                r"\1\nimport cn.hutool.core.bean.BeanUtil;\n",
                text,
                count=1,
            )

    if text != orig:
        repo_path.write_text(text, encoding="utf-8")
        return True
    return False


def main() -> None:
    n = 0
    for path in ROOT.rglob("*.java"):
        rel = path.relative_to(ROOT)
        if str(rel).startswith("scripts/"):
            continue
        if fix_idresp(path):
            print("idresp", rel)
            n += 1
    for path in ROOT.rglob("*Repository.java"):
        if "infrastructure" not in str(path):
            continue
        if inline_po_convert_in_repo(path):
            print("repo", path.relative_to(ROOT))
            n += 1
    print("done", n)


if __name__ == "__main__":
    main()