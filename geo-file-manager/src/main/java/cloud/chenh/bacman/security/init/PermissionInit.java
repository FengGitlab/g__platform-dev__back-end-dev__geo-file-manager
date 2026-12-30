package cloud.chenh.bacman.security.init;

import cloud.chenh.bacman.security.entity.Permission;
import cloud.chenh.bacman.security.service.PermissionService;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class PermissionInit implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private PermissionService permissionService;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        Map<String, Object> beans = new HashMap<>();
        beans.putAll(contextRefreshedEvent.getApplicationContext().getBeansWithAnnotation(RestController.class));
        beans.putAll(contextRefreshedEvent.getApplicationContext().getBeansWithAnnotation(Controller.class));
        beans.putAll(contextRefreshedEvent.getApplicationContext().getBeansWithAnnotation(RestControllerAdvice.class));
        beans.putAll(contextRefreshedEvent.getApplicationContext().getBeansWithAnnotation(ControllerAdvice.class));
        beans.putAll(contextRefreshedEvent.getApplicationContext().getBeansWithAnnotation(Service.class));
        beans.putAll(contextRefreshedEvent.getApplicationContext().getBeansWithAnnotation(Component.class));

        Set<String> permissions = new HashSet<>();
        beans.forEach((name, bean) -> {
            RequiresPermissions annotationOfClass = AnnotationUtils.findAnnotation(bean.getClass(), RequiresPermissions.class);
            if (annotationOfClass != null) {
                Collections.addAll(permissions, annotationOfClass.value());
            }

            Method[] methods = bean.getClass().getMethods();
            for (Method method : methods) {
                RequiresPermissions annotationOfMethod = AnnotationUtils.findAnnotation(method, RequiresPermissions.class);
                if (annotationOfMethod != null) {
                    Collections.addAll(permissions, annotationOfMethod.value());
                }
            }
        });

        Set<Permission> existPermissions = permissionService.findAllExist(permissions);
        permissions.removeIf(
                permission ->
                        existPermissions.stream().anyMatch(existPermission ->
                                permission.equals(existPermission.getName()))
        );
        Set<Permission> newPermissions = permissions.parallelStream().map(name -> {
            Permission permission = new Permission();
            permission.setName(name);
            return permission;
        }).collect(Collectors.toSet());
        permissionService.save(newPermissions);
    }

}