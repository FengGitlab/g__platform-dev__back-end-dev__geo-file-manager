package cloud.chenh.bacman.record.aop;

import cloud.chenh.bacman.record.entity.ExceptionRecord;
import cloud.chenh.bacman.record.service.ExceptionRecordService;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExceptionRecorder {

    @Autowired
    private ExceptionRecordService exceptionRecordService;

    @AfterThrowing(pointcut = "execution(* cloud.chenh.bacman..*.*(..))", throwing = "e")
    public void handlerException(Throwable e) {
        ExceptionRecord record = new ExceptionRecord();
        record.setName(e.getClass().getSimpleName());
        record.setContent(ExceptionUtils.getStackTrace(e));
        exceptionRecordService.save(record);
    }

}
