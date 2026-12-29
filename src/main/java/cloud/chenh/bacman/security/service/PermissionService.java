package cloud.chenh.bacman.security.service;

import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.security.entity.Permission;
import cloud.chenh.bacman.security.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class PermissionService extends BaseService<Permission> {

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    public PermissionRepository getRepository() {
        return permissionRepository;
    }

    public Set<Permission> findAllByIdIn(Long[] ids) {
        return getRepository().findAllByIdIn(ids);
    }

    public Set<Permission> findAllExist(Set<String> permissions) {
        return getRepository().findAllByNameIn(permissions);
    }

    public void deleteAll() {
        getRepository().deleteAll();
    }

}
