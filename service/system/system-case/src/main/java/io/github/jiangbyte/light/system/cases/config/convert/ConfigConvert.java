package io.github.jiangbyte.light.system.cases.config.convert;

import io.github.jiangbyte.light.system.api.config.dto.ConfigItem;
import io.github.jiangbyte.light.system.api.config.dto.ConfigPublicItem;
import io.github.jiangbyte.light.system.domain.config.model.entity.ConfigEntity;
import io.github.jiangbyte.light.system.domain.config.model.valobj.ConfigMasking;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.types.convert.NumberStringConvert;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * 系统配置领域实体 → 出站 DTO。
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, uses = NumberStringConvert.class)
public interface ConfigConvert {

    ConfigItem toItemRaw(ConfigEntity row);

    ConfigPublicItem toPublicItem(ConfigEntity row);

    /**
     * 代际缓存配置项 → 公开白名单条目（纯字段映射）。
     */
    ConfigPublicItem toPublicItem(IAppConfigPort.ConfigView item);

    /**
     * 配置列表/详情行：密钥类配置读脱敏。
     */
    default ConfigItem toItem(ConfigEntity row) {
        ConfigItem item = toItemRaw(row);
        if (item != null && ConfigMasking.isSecretConfigKey(row.getConfigKey())) {
            item.setConfigValue(ConfigMasking.maskTail(item.getConfigValue(), 4));
        }
        return item;
    }
}
