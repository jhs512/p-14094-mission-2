package com.ll.framework.ioc;

import com.ll.framework.ioc.annotations.Component;
import com.ll.standard.util.Ut;
import lombok.SneakyThrows;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApplicationContext {
    private static final Logger log = LoggerFactory.getLogger(ApplicationContext.class);
    private final String packageName;
    private Reflections reflections;
    public ApplicationContext(String basePackage) {
        packageName = basePackage;
    }

    public void init() {
        reflections = new Reflections(packageName);

    }

    @SneakyThrows
    public <T> T genBean(String beanName) {
        Set<Class<?>> allClasses = reflections.getTypesAnnotatedWith(Component.class);
        Class<?> clazz = allClasses.stream()
                .filter(c->beanName.equals(
                        Ut.str.lcfirst(c.getSimpleName()))
                )
                .findFirst()
                .orElseThrow();

        return (T) clazz.getDeclaredConstructor().newInstance();
    }
}
