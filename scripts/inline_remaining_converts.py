#!/usr/bin/env python3
"""Inline remaining *Convert usages at call sites (BeanUtil + special fills)."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def patch(path: Path, old: str, new: str) -> None:
    text = path.read_text(encoding="utf-8")
    if old not in text:
        return
    path.write_text(text.replace(old, new), encoding="utf-8")
    print("patched", path.relative_to(ROOT))


# --- BizUserCase ---
p = ROOT / "dev-service/dev-system/dev-system-case/src/main/java/io/github/jiangbyte/light/system/cases/biz/user/service/BizUserCase.java"
patch(
    p,
    """import io.github.jiangbyte.light.system.cases.biz.user.convert.BizUserConvert;
""",
    "import cn.hutool.core.bean.BeanUtil;\n",
)
patch(p, "    private final BizUserConvert convert;\n", "")
patch(
    p,
    "        return convert.toItem(user);",
    "        return BeanUtil.toBean(user, BizUserResult.class);",
)

# --- UserCase ---
p = ROOT / "dev-service/dev-system/dev-system-case/src/main/java/io/github/jiangbyte/light/system/cases/user/service/UserCase.java"
patch(
    p,
    """import io.github.jiangbyte.light.system.cases.user.convert.UserConvert;
""",
    "import cn.hutool.core.bean.BeanUtil;\nimport io.github.jiangbyte.light.system.api.resource.result.ResourceNodeResult;\n",
)
patch(p, "    private final UserConvert userConvert;\n", "")
patch(
    p,
    "        return userConvert.toItem(user, roleIdsOfUsers(List.of(id)).getOrDefault(id, List.of()));",
    """        UserResult item = BeanUtil.toBean(user, UserResult.class);
        item.setRoleIds(roleIdsOfUsers(List.of(id)).getOrDefault(id, List.of()));
        return item;""",
)
patch(
    p,
    """                                        userConvert.toItem(
                                                user,
                                                roleMap.getOrDefault(user.getId(), List.of()))""",
    """toUserResult(user, roleMap.getOrDefault(user.getId(), List.of()))""",
)
# add helper method before assertUserInScope if not present
text = p.read_text(encoding="utf-8")
if "toUserResult(" in text and "private UserResult toUserResult" not in text:
    text = text.replace(
        "    /**\n     * 目标用户须在操作者数据范围内。\n     */",
        """    private UserResult toUserResult(UserEntity user, List<Long> roleIds) {
        UserResult item = BeanUtil.toBean(user, UserResult.class);
        item.setRoleIds(roleIds);
        return item;
    }

    /**
     * 目标用户须在操作者数据范围内。
     */""",
    )
    p.write_text(text, encoding="utf-8")

# --- UserResourceCase ---
p = ROOT / "dev-service/dev-system/dev-system-case/src/main/java/io/github/jiangbyte/light/system/cases/user/service/UserResourceCase.java"
patch(
    p,
    """import io.github.jiangbyte.light.system.cases.user.convert.UserConvert;
""",
    "import cn.hutool.core.bean.BeanUtil;\n",
)
patch(p, "    private final UserConvert userConvert;\n", "")
patch(
    p,
    "        ResourceNodeResult node = userConvert.toNode(row);",
    """        ResourceNodeResult node = BeanUtil.toBean(row, ResourceNodeResult.class);
        node.setPermCode(cn.hutool.core.util.StrUtil.blankToDefault(row.getPermCode(), ""));
        node.setChildren(new java.util.ArrayList<>());""",
)

# --- ShortcutCase ---
p = ROOT / "dev-service/dev-system/dev-system-case/src/main/java/io/github/jiangbyte/light/system/cases/shortcut/service/ShortcutCase.java"
patch(
    p,
    """import io.github.jiangbyte.light.system.cases.shortcut.convert.ShortcutConvert;
""",
    "import cn.hutool.core.bean.BeanUtil;\nimport io.github.jiangbyte.light.system.api.shortcut.result.ShortcutResult;\n",
)
patch(p, "    private final ShortcutConvert shortcutConvert;\n", "")
text = p.read_text(encoding="utf-8")
patch(
    p,
    "            ShortcutResult item = shortcutConvert.toItem(shortcut, res);",
    """            ShortcutResult item = BeanUtil.toBean(shortcut, ShortcutResult.class);
            item.setTitle(res == null ? "" : StrUtil.blankToDefault(res.getName(), ""));
            item.setPath(res == null ? "" : res.getPath());
            item.setIcon(res == null ? "" : res.getIcon());""",
)

print("done")