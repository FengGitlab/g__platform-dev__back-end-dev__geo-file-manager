package cloud.chenh.bacman.record.service;

import cloud.chenh.bacman.data.base.BaseService;
import cloud.chenh.bacman.record.dao.ExceptionRecordRepository;
import cloud.chenh.bacman.record.entity.ExceptionRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExceptionRecordService extends BaseService<ExceptionRecord> {

    @Autowired
    private ExceptionRecordRepository exceptionRecordRepository;

    @Override
    public ExceptionRecordRepository getRepository() {
        return exceptionRecordRepository;
    }

}
