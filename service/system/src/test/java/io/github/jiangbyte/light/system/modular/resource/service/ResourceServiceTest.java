package io.github.jiangbyte.light.system.modular.resource.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import io.github.jiangbyte.light.system.core.support.ProtectSupport;
import io.github.jiangbyte.light.system.core.support.RbacCache;
import io.github.jiangbyte.light.system.modular.resource.convert.ResourceConvert;
import io.github.jiangbyte.light.system.modular.resource.dto.ResourceTreeQuery;
import io.github.jiangbyte.light.system.modular.resource.entity.SysResource;
import io.github.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import io.github.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResourceServiceTest {

    @Mock
    private SysResourceMapper resourceMapper;
    @Mock
    private RelRoleResourceMapper roleResourceMapper;
    @Mock
    private ResourceConvert resourceConvert;
    @Mock
    private ProtectSupport protectSupport;
    @Mock
    private RbacCache rbacCache;

    private ResourceService resourceService;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""), SysResource.class);
        resourceService =
                new ResourceService(
                        resourceMapper, roleResourceMapper, resourceConvert, protectSupport, rbacCache);
    }

    @Test
    @SuppressWarnings("unchecked")
    void treeDefaultsToDirectoriesAndMenus() {
        when(resourceMapper.selectList(any())).thenReturn(List.of());

        assertThat(resourceService.tree(new ResourceTreeQuery())).isEmpty();

        ArgumentCaptor<Wrapper<SysResource>> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(resourceMapper).selectList(wrapperCaptor.capture());
        assertThat(wrapperCaptor.getValue().getSqlSegment()).contains("type IN");
    }

    @Test
    void treeDoesNotQueryButtons() {
        ResourceTreeQuery query = new ResourceTreeQuery();
        query.setType("button");

        assertThat(resourceService.tree(query)).isEmpty();
        verifyNoInteractions(resourceMapper);
    }
}
