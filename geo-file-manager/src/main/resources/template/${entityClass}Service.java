package ${parentPackage}.service;

import cloud.chenh.bacman.data.base.BaseService;
import ${parentPackage}.entity.${entityClass};
import ${parentPackage}.repository.${entityClass}Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ${entityClass}Service extends BaseService<${entityClass}> {

    @Autowired
    private ${entityClass}Repository ${entityBean}Repository;

    @Override
    public ${entityClass}Repository getRepository() {
        return ${entityBean}Repository;
    }

}
