package io.github.jiangbyte.light.portal.cases.config.service;

import io.github.jiangbyte.light.portal.domain.config.model.entity.ConfigEntity;
import io.github.jiangbyte.light.portal.domain.config.service.IConfigService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 门户公开配置用例：委托领域服务返回公开白名单配置。
 */
@Service
@RequiredArgsConstructor
public class ConfigPublicCase implements IConfigPublicCase {

    private final IConfigService domainService;

    /**
     * 按白名单顺序返回启用中的公开配置（缺失项跳过）。
     */
    @Override
    public List<ConfigEntity> listPublic() {
        return domainService.listPublic();
    }
}
