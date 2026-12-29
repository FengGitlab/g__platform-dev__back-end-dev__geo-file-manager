package cloud.chenh.bacman.data.view;

import cloud.chenh.bacman.data.annotation.DataInfo;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OperationResult<T> {

    private Integer code;

    private T data;

    @Getter
    public enum Type {
        @DataInfo("成功")
        OK(200),

        @DataInfo("拒绝")
        NO(201),

        @DataInfo("丢失")
        LOST(400),

        @DataInfo("不支持")
        UNSOPPORT(401),

        @DataInfo("异常")
        ERROR(500),

        @DataInfo("空")
        EMPTY(501),

        @DataInfo("无权限")
        UNAUTH(300),

        @DataInfo("未登录")
        STRANGER(301);

        private Integer code;

        Type(Integer code) {
            this.code = code;
        }

    }

    public static <T> OperationResult<T> build(Type type, T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(type.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> ok() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.OK.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> ok(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.OK.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> no() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.NO.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> no(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.NO.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> lost() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.LOST.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> lost(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.LOST.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> unsupport() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.UNSOPPORT.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> unsupport(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.UNSOPPORT.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> error() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.ERROR.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> error(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.ERROR.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> empty() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.EMPTY.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> empty(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.EMPTY.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> unauth() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.UNAUTH.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> unauth(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.UNAUTH.getCode());
        operationResult.setData(data);
        return operationResult;
    }

    public static <T> OperationResult<T> stranger() {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.STRANGER.getCode());
        return operationResult;
    }

    public static <T> OperationResult<T> stranger(T data) {
        OperationResult<T> operationResult = new OperationResult<>();
        operationResult.setCode(Type.STRANGER.getCode());
        operationResult.setData(data);
        return operationResult;
    }

}
