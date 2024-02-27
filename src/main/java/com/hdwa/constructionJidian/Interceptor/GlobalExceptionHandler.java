package com.hdwa.constructionJidian.Interceptor;

import cn.afterturn.easypoi.exception.excel.ExcelExportException;
import com.hdwa.constructionJidian.Exception.CustomException;
import com.redxun.common.base.entity.JsonResult;
import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.validation.ConstraintViolationException;
import javax.validation.ValidationException;

/**
 * @author 孙率众
 * @Description: 全局异常处理器
 */
@RestControllerAdvice
@Slf4j
@Order(9999)
public class GlobalExceptionHandler {

    /**
     * 方法参数校验
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public JsonResult handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);
        return JsonResult.Fail(e.getBindingResult().getFieldError().getDefaultMessage());
    }

    /**
     * ValidationException
     */
    @ExceptionHandler(ValidationException.class)
    public JsonResult handleValidationException(ValidationException e) {
        log.error(e.getMessage(), e);
        return JsonResult.Fail(e.getCause().getMessage());
    }

    /**
     * ConstraintViolationException
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public JsonResult handleConstraintViolationException(ConstraintViolationException e) {
        log.error(e.getMessage(), e);
        return JsonResult.Fail(e.getMessage());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public JsonResult handlerNoFoundException(Exception e) {
        log.error("路径不存在，请检查路径是否正确", e);
        return JsonResult.Fail("路径不存在，请检查路径是否正确");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public JsonResult handleDuplicateKeyException(DuplicateKeyException e) {
        log.error("数据重复，请检查后提交", e);
        return JsonResult.Fail("数据重复，请检查后提交");
    }

    @ExceptionHandler(ExcelExportException.class)
    public JsonResult handleExcelExportException(ExcelExportException e) {
        log.error(e.getMessage(), e);
        return JsonResult.Fail(e.getMessage());
    }


    @ExceptionHandler(CustomException.class)
    public JsonResult handleDuplicateKeyException(CustomException e) {
        log.error(e.getMessage(), e);
        return JsonResult.Fail(e.getMessage());
    }

    @ExceptionHandler(RetryableException.class)
    public JsonResult handleRetryableException(Exception e) {
        log.error("访问外部服务异常", e);
        return JsonResult.Fail("访问外部服务异常");
    }

    @ExceptionHandler(Exception.class)
    public JsonResult handleException(Exception e) {
        log.error("系统繁忙,请稍后再试", e);
        return JsonResult.Fail("系统繁忙,请稍后再试");
    }
}
