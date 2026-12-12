package io.github.jiangbyte.light.system.modular.config.convert;

import io.github.jiangbyte.light.common.convert.NumberStringConvert;
import io.github.jiangbyte.light.system.core.support.ConfigValidator;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigItem;
import io.github.jiangbyte.light.system.modular.config.dto.ConfigPublicItem;
import io.github.jiangbyte.light.system.modular.config.entity.SysConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 系统配置实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ConfigConvert {

    /**
     * 明文映射（内部）。
     */
    ConfigItem toItemRaw(SysConfig row);

    /**
     * 公开白名单条目（无 id / 审计字段）。
     */
    ConfigPublicItem toPublicItem(SysConfig row);

    /**
     * 代际缓存配置项 → 公开白名单条目（纯字段映射）。
     */
    ConfigPublicItem toPublicItem(io.github.jiangbyte.light.common.appcfg.AppConfigItem item);

    /**
     * 配置列表/详情行：密钥类配置读脱敏（对齐 gozero ToConfigItem MaskTail）。
     */
    default ConfigItem toItem(SysConfig row) {
        ConfigItem item = toItemRaw(row);
        if (item != null && ConfigValidator.isSecretConfigKey(row.getConfigKey())) {
            item.setConfigValue(ConfigValidator.maskTail(item.getConfigValue(), 4));
        }
        return item;
    }
}
