package cloud.chenh.bacman.security.repository;

import cloud.chenh.bacman.data.base.BaseRepository;
import cloud.chenh.bacman.security.entity.Permission;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface PermissionRepository extends BaseRepository<Permission> {

    Set<Permission> findAllByIdIn(Long[] ids);

    Set<Permission> findAllByNameIn(Set<String> permissions);

}
