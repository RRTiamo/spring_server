package com.myhouse.server.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.util.SaResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    public SaResult handlerNotLoginException(NotLoginException nle) {
        String msg = "登录状态已失效，请重新登录";
        if (NotLoginException.NOT_TOKEN.equals(nle.getType())) {
            msg = "未携带登录 Token，请先登录";
        } else if (NotLoginException.INVALID_TOKEN.equals(nle.getType())) {
            msg = "Token 无效，请重新登录";
        } else if (NotLoginException.TOKEN_TIMEOUT.equals(nle.getType())) {
            msg = "登录已超时，请重新登录";
        } else if (NotLoginException.BE_REPLACED.equals(nle.getType())) {
            msg = "您的账户已在其他地方登录，您已被迫下线";
        } else if (NotLoginException.KICK_OUT.equals(nle.getType())) {
            msg = "您已被管理员踢下线";
        }
        return SaResult.error(msg).setCode(401);
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public SaResult handlerNoResourceFoundException(org.springframework.web.servlet.resource.NoResourceFoundException nrfe) {
        System.out.println("[Static Resource] Not found: " + nrfe.getResourcePath());
        return SaResult.error("未找到指定的静态资源: " + nrfe.getResourcePath()).setCode(404);
    }

    @ExceptionHandler(Exception.class)
    public SaResult handlerException(Exception e) {
        if (isClientAbortException(e)) {
            System.out.println("[Client Abort] 客户端中断了连接 (如切换页面、暂停或拖动视频进度条): " + e.getMessage());
            return null;
        }
        System.err.println("[Global Exception Handler] Caught runtime exception: " + e.getMessage());
        e.printStackTrace();
        return SaResult.error("系统运行异常: " + e.getMessage()).setCode(500);
    }

    /**
     * 判断是否为客户端主动中断连接抛出的异常 (如 ClientAbortException / Connection reset by peer / Broken pipe)
     */
    private boolean isClientAbortException(Throwable e) {
        if (e == null) {
            return false;
        }
        String className = e.getClass().getName();
        if ("org.apache.catalina.connector.ClientAbortException".equals(className)) {
            return true;
        }
        String msg = e.getMessage();
        if (msg != null && (msg.contains("Connection reset by peer") || msg.contains("Broken pipe"))) {
            return true;
        }
        return isClientAbortException(e.getCause());
    }
}
