package com.ll.framework.ioc;

import com.ll.framework.ioc.annotations.Component;
import com.ll.framework.ioc.annotations.Repository;
import com.ll.framework.ioc.annotations.Service;
import com.ll.standard.util.Ut;
import lombok.SneakyThrows;
import org.reflections.Reflections;
import org.reflections.scanners.Scanners;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.Arrays;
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
    private static final Map<String,Object> beans = new HashMap<>();

    public ApplicationContext(String basePackage) {
        packageName = basePackage;
    }

    @SneakyThrows
    public void init() {
        reflections = new Reflections(packageName);
        Set<Class<?>> RepositoryClasses = reflections.getTypesAnnotatedWith(Repository.class);
        for(Class<?> clazz : RepositoryClasses){
            beans.put(
                    Ut.str.lcfirst(clazz.getSimpleName()),
                    createBeanInstance(clazz));
        }

        Set<Class<?>> ServiceClasses = reflections.getTypesAnnotatedWith(Service.class);
        for(Class<?> clazz : ServiceClasses){
            beans.put(
                    Ut.str.lcfirst(clazz.getSimpleName()),
                    createBeanInstance(clazz));
        }

    }

    public <T> T genBean(String beanName) {
        Object bean = beans.get(beanName);
        return (T) bean;
    }

    @SneakyThrows
    public Object createBeanInstance(Class<?> clazz){
        //FIX : final붙은 필드의 생성자만 가져오도록
        Constructor<?> constructor = clazz.getDeclaredConstructors()[0];
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++){
            Object bean = beans.get(Ut.str.lcfirst(parameterTypes[i].getSimpleName()));
            arguments[i] = bean;
        }
        return constructor.newInstance(arguments);
    }
}
