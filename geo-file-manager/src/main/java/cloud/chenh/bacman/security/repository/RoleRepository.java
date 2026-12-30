package cloud.chenh.bacman.security.repository;

import cloud.chenh.bacman.data.base.BaseRepository;
import cloud.chenh.bacman.security.entity.Role;
import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public interface RoleRepository extends BaseRepository<Role> {

    Set<Role> findAllByIdIn(Long[] ids);

}
