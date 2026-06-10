package com.ticket.common.feign;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticket.common.core.enums.ErrorCode;
import com.ticket.common.core.exception.BusinessException;
import com.ticket.common.core.result.R;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;

/**
 * Feign 错误解码器
 * <p>
 * 下游服务返回错误时，解析响应体中的 R 对象，
 * 将业务异常还原为 BusinessException 抛出（而非笼统的 FeignException）
 */
@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        try {
            if (response.body() != null) {
                InputStream is = response.body().asInputStream();
                R<?> result = objectMapper.readValue(is, R.class);

                if (result != null && result.isFail()) {
                    log.warn("Feign调用下游服务业务异常: method={}, code={}, msg={}",
                            methodKey, result.getCode(), result.getMessage());
                    return new BusinessException(result.getCode(), result.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Feign错误解码异常: method={}", methodKey, e);
        }

        return defaultDecoder.decode(methodKey, response);
    }
}
