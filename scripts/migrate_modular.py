#!/usr/bin/env python3
"""将应用包迁到 core + modular/{domain}/{layer}（保留 contract/dto 命名）。"""
from __future__ import annotations

import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def layer_of(rel: Path) -> str | None:
    """根据相对路径判断落层；返回 controller/service/entity/mapper/dto/enums 或 None。"""
    name = rel.name
    parts = rel.parts
    if name.endswith("Controller.java"):
        return "controller"
    if name.endswith("Mapper.java"):
        return "mapper"
    if "entity" in parts:
        return "entity"
    if "mapper" in parts:
        return "mapper"
    if "dto" in parts:
        return "dto"
    if "enums" in parts or name.endswith("Enum.java"):
        return "enums"
    if name.endswith("Service.java") or name.endswith("Aspect.java") or name.endswith("Filter.java") or name.endswith("Writer.java") or name.endswith("Provider.java"):
        return "service"
    # UploadSession / FileMeta / FileUrls 等域内辅助 → service 旁的同层用 util 归入 service 包旁：放 dto 不合适，放 service 同目录外用 helper
    if name.endswith(".java"):
        # 非 controller 的普通类：会话模型、工具放 dto 旁的同域根下 → 归 service 同包不理想；统一放 dto 外用 support 层名 `model`
        if any(x in name for x in ("Req", "Resp", "Query", "Item", "Part", "Info")):
            return "dto"
        return "model"
    return None


SYSTEM_DOMAIN = {
    # (path prefix under com/.../system/, domain)
    "user": "user",
    "role": "role",
    "resource": "resource",
    "org": "org",
    "auth": "auth",
    "profile": "profile",
    "dict": "dict",
    "file": "file",
    "notice": "notice",
    "audit": "audit",
    "session": "session",
    "shortcut": "shortcut",
    "biz": "bizuser",
    "config/manage": "config",
    "config/security": "config",
}

SYSTEM_CORE = {
    "support": "support",
}

SYSTEM_CORE_CONFIG_FILES = {
    "config/StorageConfig.java",
    "config/SystemBeanConfig.java",
}


def migrate_app(app: str, domain_map: dict[str, str], core_map: dict[str, str], core_config_files: set[str]):
    base = ROOT / f"service/{app}/src/main/java/com/jiangbyte/light/{app}"
    if not base.exists():
        raise SystemExit(f"missing {base}")

    moves: list[tuple[Path, Path, str, str]] = []  # old, new, old_pkg, new_pkg

    for java in sorted(base.rglob("*.java")):
        rel = java.relative_to(base)
        rel_s = str(rel).replace("\\", "/")
        if rel.name.endswith("Application.java"):
            continue
        # contract/* 已废弃：域契约应落在 modular/{域}/dto，勿再集中保留

        # core config files
        if rel_s in core_config_files:
            new_rel = Path("core/config") / rel.name
            old_pkg = package_of(java)
            new_pkg = f"io.github.jiangbyte.light.{app}.core.config"
            moves.append((java, base / new_rel, old_pkg, new_pkg))
            continue

        # core support etc.
        top = rel.parts[0] if rel.parts else ""
        if top in core_map:
            layer = core_map[top]
            new_rel = Path("core") / layer / rel.name
            # keep nested under support? flatten
            old_pkg = package_of(java)
            new_pkg = f"io.github.jiangbyte.light.{app}.core.{layer}"
            moves.append((java, base / new_rel, old_pkg, new_pkg))
            continue

        # skip already modular/core
        if top in ("modular", "core"):
            continue

        # domain match: longest prefix
        domain = None
        for prefix, dom in sorted(domain_map.items(), key=lambda x: -len(x[0])):
            if rel_s == prefix or rel_s.startswith(prefix + "/"):
                domain = dom
                break
        if domain is None:
            # leftover config package empty dirs etc.
            if top == "config":
                # remaining config files → core.config
                new_rel = Path("core/config") / rel.name
                old_pkg = package_of(java)
                new_pkg = f"io.github.jiangbyte.light.{app}.core.config"
                moves.append((java, base / new_rel, old_pkg, new_pkg))
            continue

        layer = layer_of(rel) or "model"
        if layer == "model":
            # 域内辅助类放到 model/
            pass
        new_rel = Path("modular") / domain / layer / rel.name
        old_pkg = package_of(java)
        new_pkg = f"io.github.jiangbyte.light.{app}.modular.{domain}.{layer}"
        moves.append((java, base / new_rel, old_pkg, new_pkg))

    # execute moves
    pkg_rewrite: dict[str, str] = {}
    for old, new, old_pkg, new_pkg in moves:
        new.parent.mkdir(parents=True, exist_ok=True)
        if old.resolve() == new.resolve():
            continue
        if new.exists() and old.resolve() != new.resolve():
            # collision: append domain disambiguation already by name
            raise SystemExit(f"collision: {new} from {old}")
        shutil.move(str(old), str(new))
        pkg_rewrite[old_pkg] = new_pkg
        # rewrite package declaration
        text = new.read_text(encoding="utf-8")
        text2 = re.sub(r"^package\s+[\w.]+;", f"package {new_pkg};", text, count=1, flags=re.M)
        new.write_text(text2, encoding="utf-8")

    # rewrite imports across entire app java tree
    # longer packages first
    ordered = sorted(pkg_rewrite.items(), key=lambda x: -len(x[0]))
    for java in base.rglob("*.java"):
        text = java.read_text(encoding="utf-8")
        orig = text
        for old_pkg, new_pkg in ordered:
            text = text.replace(f"import {old_pkg}.", f"import {new_pkg}.")
            # same-package references don't use import; FQCNs rare
            text = text.replace(f"{old_pkg}.", f"{new_pkg}.")
        if text != orig:
            java.write_text(text, encoding="utf-8")

    # prune empty dirs
    for d in sorted(base.rglob("*"), reverse=True):
        if d.is_dir() and not any(d.iterdir()):
            d.rmdir()

    print(f"{app}: moved {len(moves)} files")


def package_of(java: Path) -> str:
    text = java.read_text(encoding="utf-8")
    m = re.search(r"^package\s+([\w.]+);", text, re.M)
    if not m:
        raise SystemExit(f"no package in {java}")
    return m.group(1)


PORTAL_DOMAIN = {
    "auth": "auth",
    "profile": "profile",
    "dict": "dict",
    "file": "file",
    "biz": "bizuser",
    "audit": "audit",
    "config/manage": "config",
}

PORTAL_CORE = {}
PORTAL_CORE_CONFIG = {
    "config/StorageConfig.java",
    "config/PortalConfig.java",
    "config/SaTokenWebConfig.java",
    "config/SaTokenExceptionAdvice.java",
}

# config public controllers
PORTAL_DOMAIN["config"] = "config"  # ConfigPublic* under config/


DEMO_DOMAIN = {
    "hello": "hello",
    "file": "file",
}
DEMO_CORE_CONFIG = {
    "config/StorageConfig.java",
}


def main():
    app = sys.argv[1] if len(sys.argv) > 1 else "system"
    if app == "system":
        migrate_app("system", SYSTEM_DOMAIN, SYSTEM_CORE, SYSTEM_CORE_CONFIG_FILES)
    elif app == "portal":
        # ConfigPublic under config/ → modular config
        migrate_app("portal", PORTAL_DOMAIN, {"audit": "support"} if False else {}, PORTAL_CORE_CONFIG)
        # fix: portal audit should be modular
    elif app == "demoservice":
        migrate_app("demoservice", DEMO_DOMAIN, {}, DEMO_CORE_CONFIG)
    else:
        raise SystemExit("usage: migrate_modular.py system|portal|demoservice")


if __name__ == "__main__":
    main()
