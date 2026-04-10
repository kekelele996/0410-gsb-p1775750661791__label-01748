package com.warehouse.aspect;

import com.warehouse.annotation.Log;
import com.warehouse.dto.ProductDTO;
import com.warehouse.dto.StockInDTO;
import com.warehouse.dto.StockOutDTO;
import com.warehouse.dto.UserDTO;
import com.warehouse.entity.OperationLog;
import com.warehouse.entity.Product;
import com.warehouse.mapper.OperationLogMapper;
import com.warehouse.mapper.ProductMapper;
import com.warehouse.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final OperationLogMapper operationLogMapper;
    private final ProductMapper productMapper;

    @Around("@annotation(com.warehouse.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        Object result = point.proceed();
        try {
            saveLog(point);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
        return result;
    }

    private void saveLog(ProceedingJoinPoint point) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Log logAnnotation = signature.getMethod().getAnnotation(Log.class);
        
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(UserContext.getUserId());
        operationLog.setUsername(UserContext.getUsername());
        operationLog.setModule(logAnnotation.module());
        operationLog.setAction(logAnnotation.action());
        operationLog.setContent(buildContent(logAnnotation, point.getArgs()));
        operationLog.setIp(getIp());
        operationLog.setCreateTime(LocalDateTime.now());
        
        operationLogMapper.insert(operationLog);
    }

    private String buildContent(Log logAnnotation, Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        
        String module = logAnnotation.module();
        String action = logAnnotation.action();
        Object arg = args[0];
        
        try {
            switch (module) {
                case "商品管理":
                    return buildProductContent(action, arg);
                case "用户管理":
                    return buildUserContent(action, arg);
                case "入库管理":
                    return buildStockInContent(arg);
                case "出库管理":
                    return buildStockOutContent(arg);
                default:
                    return String.valueOf(arg);
            }
        } catch (Exception e) {
            log.warn("构建日志内容失败", e);
            return String.valueOf(arg);
        }
    }

    private String buildProductContent(String action, Object arg) {
        if ("删除".equals(action) && arg instanceof Long) {
            Product product = productMapper.selectById((Long) arg);
            if (product != null) {
                return String.format("删除商品: %s (%s)", product.getName(), product.getCode());
            }
            return "删除商品ID: " + arg;
        }
        
        if (arg instanceof ProductDTO dto) {
            if ("新增".equals(action)) {
                return String.format("新增商品: %s (%s)", dto.getName(), dto.getCode());
            } else if ("更新".equals(action)) {
                return String.format("更新商品: %s (%s)", dto.getName(), dto.getCode());
            }
        }
        return String.valueOf(arg);
    }

    private String buildUserContent(String action, Object arg) {
        if ("删除".equals(action) && arg instanceof Long) {
            return "删除用户ID: " + arg;
        }
        
        if (arg instanceof UserDTO dto) {
            if ("新增".equals(action)) {
                return String.format("新增用户: %s (%s)", dto.getRealName(), dto.getUsername());
            } else if ("更新".equals(action)) {
                return String.format("更新用户: %s (%s)", dto.getRealName(), dto.getUsername());
            }
        }
        return String.valueOf(arg);
    }

    private String buildStockInContent(Object arg) {
        if (arg instanceof StockInDTO dto) {
            Product product = productMapper.selectById(dto.getProductId());
            String productName = product != null ? product.getName() : "未知商品";
            return String.format("入库商品: %s, 数量: %d", productName, dto.getQuantity());
        }
        return String.valueOf(arg);
    }

    private String buildStockOutContent(Object arg) {
        if (arg instanceof StockOutDTO dto) {
            Product product = productMapper.selectById(dto.getProductId());
            String productName = product != null ? product.getName() : "未知商品";
            String receiver = dto.getReceiver() != null ? dto.getReceiver() : "";
            return String.format("出库商品: %s, 数量: %d, 领用人: %s", productName, dto.getQuantity(), receiver);
        }
        return String.valueOf(arg);
    }

    private String getIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return "";
        HttpServletRequest request = attributes.getRequest();
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
