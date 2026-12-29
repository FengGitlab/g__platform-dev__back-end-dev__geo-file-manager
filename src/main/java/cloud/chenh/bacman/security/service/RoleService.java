package cloud.chenh.bacman.security.service;

import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.security.entity.Role;
import cloud.chenh.bacman.security.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class RoleService extends BaseService<Role> {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public RoleRepository getRepository() {
        return roleRepository;
    }

    public Set<Role> findAllByIdIn(Long[] ids) {
        return getRepository().findAllByIdIn(ids);
    }

}
