package io.github.jiangbyte.light.shared.config;

import jakarta.servlet.ServletRequest;
import java.util.List;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.PropertyValue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.autoconfigure.WebMvcRegistrations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.web.bind.support.WebBindingInitializer;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.annotation.InitBinderDataBinderFactory;
import org.springframework.web.method.support.InvocableHandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.ServletRequestDataBinderFactory;

/**
 * 将 Spring MVC 查询对象绑定命名与 Jackson 属性命名策略对齐。
 */
@Configuration
public class JacksonQueryBindingConfig {

    private final PropertyNames propertyNames;

    public JacksonQueryBindingConfig(
            @Value("${spring.jackson.property-naming-strategy:}") String propertyNamingStrategy) {
        this.propertyNames = new PropertyNames(propertyNamingStrategy);
    }

    @Bean
    public WebMvcRegistrations jacksonNamingWebMvcRegistrations() {
        return new WebMvcRegistrations() {
            @Override
            public RequestMappingHandlerAdapter getRequestMappingHandlerAdapter() {
                return new JacksonNamingRequestMappingHandlerAdapter(propertyNames);
            }
        };
    }

    static final class PropertyNames {

        private final String strategy;

        PropertyNames(String strategy) {
            this.strategy = strategy == null ? "" : strategy.trim();
        }

        String toJavaName(String externalName) {
            if (matches("UPPER_SNAKE_CASE", "UpperSnakeCaseStrategy")
                    || matches("SNAKE_CASE", "SnakeCaseStrategy")) {
                return toCamelCase(externalName, '_');
            }
            if (matches("KEBAB_CASE", "KebabCaseStrategy")) {
                return toCamelCase(externalName, '-');
            }
            return externalName;
        }

        private boolean matches(String enumName, String className) {
            return strategy.equalsIgnoreCase(enumName) || strategy.endsWith(className);
        }

        private static String toCamelCase(String name, char separator) {
            if (name.indexOf(separator) < 0) {
                return name;
            }
            StringBuilder result = new StringBuilder(name.length());
            boolean upperNext = false;
            for (int i = 0; i < name.length(); i++) {
                char c = name.charAt(i);
                if (c == separator) {
                    upperNext = true;
                } else if (c == '.' || c == '[' || c == ']') {
                    result.append(c);
                    upperNext = false;
                } else {
                    result.append(upperNext ? Character.toUpperCase(c) : Character.toLowerCase(c));
                    upperNext = false;
                }
            }
            return result.toString();
        }
    }

    static final class JacksonNamingRequestMappingHandlerAdapter
            extends RequestMappingHandlerAdapter {

        private final PropertyNames propertyNames;

        JacksonNamingRequestMappingHandlerAdapter(PropertyNames propertyNames) {
            this.propertyNames = propertyNames;
        }

        @Override
        protected InitBinderDataBinderFactory createDataBinderFactory(
                List<InvocableHandlerMethod> binderMethods) throws Exception {
            return new JacksonNamingDataBinderFactory(
                    binderMethods, getWebBindingInitializer(), propertyNames);
        }
    }

    static final class JacksonNamingDataBinderFactory extends ServletRequestDataBinderFactory {

        private final PropertyNames propertyNames;

        JacksonNamingDataBinderFactory(
                List<InvocableHandlerMethod> binderMethods,
                WebBindingInitializer initializer,
                PropertyNames propertyNames) {
            super(binderMethods, initializer);
            this.propertyNames = propertyNames;
        }

        @Override
        protected ServletRequestDataBinder createBinderInstance(
                Object target, String objectName, NativeWebRequest webRequest) {
            return new JacksonNamingServletRequestDataBinder(
                    target, objectName, propertyNames);
        }
    }

    static final class JacksonNamingServletRequestDataBinder extends ServletRequestDataBinder {

        private final PropertyNames propertyNames;

        JacksonNamingServletRequestDataBinder(
                Object target, String objectName, PropertyNames propertyNames) {
            super(target, objectName);
            this.propertyNames = propertyNames;
        }

        @Override
        protected void addBindValues(MutablePropertyValues values, ServletRequest request) {
            super.addBindValues(values, request);
            for (PropertyValue property : values.getPropertyValues()) {
                String targetName = propertyNames.toJavaName(property.getName());
                if (targetName.equals(property.getName()) || values.contains(targetName)) {
                    continue;
                }
                values.removePropertyValue(property);
                values.add(targetName, property.getValue());
            }
        }
    }
}
