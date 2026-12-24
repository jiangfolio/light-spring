package io.github.jiangbyte.light.system.domain.resource.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.jiangbyte.light.system.domain.resource.adapter.repository.IResourceRepository;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IProtectPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IRbacCachePort;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    @Mock
    private IResourceRepository repository;
    @Mock
    private ICurrentUserPort currentUser;
    @Mock
    private IProtectPort protectSupport;
    @Mock
    private IRbacCachePort rbacCache;

    private ResourceService resourceService;

    @BeforeEach
    void setUp() {
        resourceService =
                new ResourceService(repository, currentUser, protectSupport, rbacCache);
    }

    @Test
    void treeQueriesAllTypesWhenTypeBlank() {
        when(repository.findTree(null, null, null)).thenReturn(List.of());

        assertThat(resourceService.tree(null, null, null)).isEmpty();

        verify(repository).findTree(null, null, null);
    }

    @Test
    void treeQueriesButtonsWhenTypeIsButton() {
        when(repository.findTree(null, "button", null)).thenReturn(List.of());

        assertThat(resourceService.tree(null, "button", null)).isEmpty();

        verify(repository).findTree(null, "button", null);
    }
}
