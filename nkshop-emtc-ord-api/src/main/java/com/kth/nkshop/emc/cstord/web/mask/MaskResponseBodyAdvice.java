package com.kth.nkshop.emc.cstord.web.mask;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@ControllerAdvice
public class MaskResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private static final Logger LOG = LoggerFactory.getLogger(MaskResponseBodyAdvice.class);

    @Autowired
    private MaskFieldConfig maskFieldConfig;

    private final Map<Class<?>, Field[]> fieldCache = new ConcurrentHashMap<>();

    @Override
    public boolean supports(MethodParameter returnType,
                           Class<? extends HttpMessageConverter<?>> converterType) {
        return returnType.hasMethodAnnotation(MaskResponse.class);
    }

    @Override
    public Object beforeBodyWrite(Object body,
                                  MethodParameter returnType,
                                  MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request,
                                  ServerHttpResponse response) {
        if (body == null) {
            return null;
        }
        try {
            Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
            processValue(body, visited);
        } catch (Exception e) {
            LOG.error("응답 데이터 마스킹 실패", e);
        }
        return body;
    }

    private void processValue(Object obj, Set<Object> visited) {
        if (obj == null) {
            return;
        }

        Class<?> clazz = obj.getClass();

        if (clazz.isArray()) {
            if (obj instanceof Object[]) {
                for (Object item : (Object[]) obj) {
                    processValue(item, visited);
                }
            }
            return;
        }

        if (obj instanceof Collection) {
            for (Object item : (Collection<?>) obj) {
                processValue(item, visited);
            }
            return;
        }

        if (obj instanceof Map) {
            processMap((Map<?, ?>) obj, visited);
            return;
        }

        if (!isTargetClass(clazz)) {
            return;
        }

        if (!visited.add(obj)) {
            return;
        }

        processFields(obj, clazz, visited);
    }

    @SuppressWarnings("unchecked")
    private void processMap(Map<?, ?> map, Set<Object> visited) {
        if (!visited.add(map)) {
            return;
        }

        for (Map.Entry<?, ?> entry : map.entrySet()) {
            Object key = entry.getKey();
            Object value = entry.getValue();

            if (value == null) {
                continue;
            }

            if (key instanceof String && value instanceof String) {
                String fieldName = (String) key;
                if (maskFieldConfig.isMaskField(fieldName)) {
                    String strValue = (String) value;
                    if (!strValue.isEmpty()) {
                        try {
                            ((Map<Object, Object>) map).put(key, maskFieldConfig.mask(fieldName, strValue));
                        } catch (Exception e) {
                            LOG.warn("Map 필드 마스킹 실패: {}", fieldName, e);
                        }
                    }
                }
            } else {
                processValue(value, visited);
            }
        }
    }

    private void processFields(Object obj, Class<?> objClass, Set<Object> visited) {
        Class<?> clazz = objClass;

        while (clazz != null && clazz != Object.class) {
            Field[] fields = fieldCache.computeIfAbsent(clazz, c -> c.getDeclaredFields());

            for (Field field : fields) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }

                try {
                    field.setAccessible(true);
                    Object fieldValue = field.get(obj);

                    if (fieldValue == null) {
                        continue;
                    }

                    String fieldName = field.getName();

                    if (fieldValue instanceof String) {
                        if (maskFieldConfig.isMaskField(fieldName)) {
                            String strValue = (String) fieldValue;
                            if (!strValue.isEmpty()) {
                                field.set(obj, maskFieldConfig.mask(fieldName, strValue));
                            }
                        }
                    } else {
                        processValue(fieldValue, visited);
                    }
                } catch (Exception e) {
                    LOG.warn("필드 처리 실패: {}.{}", clazz.getSimpleName(), field.getName(), e);
                }
            }

            clazz = clazz.getSuperclass();
        }
    }

    private boolean isTargetClass(Class<?> clazz) {
        if (clazz == null) {
            return false;
        }

        String packageName = clazz.getPackage() != null ? clazz.getPackage().getName() : "";

        return packageName.startsWith("com.kth.nkshop");
    }
}
