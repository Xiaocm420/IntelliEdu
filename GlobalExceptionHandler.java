package com.intelliedu.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 全局异常处理：把异常统一转换为 {code, message, data}，避免前端拿到 Tomcat 错误页。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResult<Void>> handleBusiness(BusinessException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatus());
        if (status == null) {
            status = HttpStatus.BAD_REQUEST;
        }
        return ResponseEntity.status(status).body(ApiResult.error(ex.getStatus(), ex.getMessage()));
    }

    /** 唯一约束冲突：学号、教师编号、课程编号重复，或重复选课 */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiResult<Void>> handleDuplicate(DuplicateKeyException ex) {
        LOG.log(Level.WARNING, "唯一约束冲突", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResult.error(409, "数据已存在，请检查学号、编号或重复选课"));
    }

    /** 外键、检查约束冲突：例如删除仍有选课记录的学生 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResult<Void>> handleIntegrity(DataIntegrityViolationException ex) {
        LOG.log(Level.WARNING, "数据完整性冲突", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResult.error(409, "数据存在关联记录或取值不合法，操作未执行"));
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<ApiResult<Void>> handleBadRequest(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResult.error(400, "请求参数格式不正确"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Void>> handleOther(Exception ex) {
        LOG.log(Level.SEVERE, "未处理异常", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResult.error(500, "服务器内部错误，请查看 Tomcat 日志"));
    }
}
