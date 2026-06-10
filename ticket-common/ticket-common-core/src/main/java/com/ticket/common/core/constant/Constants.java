package com.ticket.common.core.constant;

/**
 * 全局常量
 */
public final class Constants {

    private Constants() {
    }

    // ==================== HTTP Header ====================
    /** 用户ID（网关解析JWT后透传给下游） */
    public static final String HEADER_USER_ID = "X-User-Id";
    /** 用户名 */
    public static final String HEADER_USERNAME = "X-Username";
    /** 用户手机号 */
    public static final String HEADER_USER_PHONE = "X-User-Phone";
    /** 用户角色 */
    public static final String HEADER_USER_ROLE = "X-User-Role";
    /** 链路追踪ID */
    public static final String HEADER_TRACE_ID = "X-Trace-Id";
    /** 内部调用标识（只有网关能设置，防止外部伪造） */
    public static final String HEADER_FROM_GATEWAY = "X-From-Gateway";

    // ==================== Redis Key 前缀 ====================
    public static final String REDIS_PREFIX = "ticket:";

    /** 用户Token ticket:token:{userId} */
    public static final String REDIS_TOKEN = REDIS_PREFIX + "token:";
    /** 验证码 ticket:captcha:{captchaId} */
    public static final String REDIS_CAPTCHA = REDIS_PREFIX + "captcha:";
    /** 库存 ticket:stock:{showId}:{ticketLevelId} */
    public static final String REDIS_STOCK = REDIS_PREFIX + "stock:";
    /** 幂等Token ticket:idempotent:{token} */
    public static final String REDIS_IDEMPOTENT = REDIS_PREFIX + "idempotent:";
    /** 用户限购计数 ticket:limit:{showId}:{userId} */
    public static final String REDIS_PURCHASE_LIMIT = REDIS_PREFIX + "limit:";
    /** 分布式锁前缀 ticket:lock: */
    public static final String REDIS_LOCK = REDIS_PREFIX + "lock:";
    /** 节目信息缓存 ticket:show:{showId} */
    public static final String REDIS_SHOW_INFO = REDIS_PREFIX + "show:";
    /** 场次信息缓存 ticket:session:{sessionId} */
    public static final String REDIS_SESSION_INFO = REDIS_PREFIX + "session:";
    /** 分类缓存 ticket:category:{categoryId} */
    public static final String REDIS_CATEGORY = REDIS_PREFIX + "category:";
    /** 限流计数 ticket:rate:{userId}:{api} */
    public static final String REDIS_RATE_LIMIT = REDIS_PREFIX + "rate:";

    // ==================== Kafka Topic ====================
    public static final String TOPIC_ORDER_CREATE = "ticket-order-create";
    public static final String TOPIC_ORDER_PAY = "ticket-order-pay";
    public static final String TOPIC_ORDER_CANCEL = "ticket-order-cancel";
    public static final String TOPIC_PURCHASE_RESULT = "ticket-purchase-result";
    public static final String TOPIC_NOTIFICATION = "ticket-notification";

    // ==================== 通用状态 ====================
    /** 未删除 */
    public static final int NOT_DELETED = 0;
    /** 已删除 */
    public static final int DELETED = 1;

    /** 启用 */
    public static final int STATUS_ENABLE = 1;
    /** 禁用 */
    public static final int STATUS_DISABLE = 0;

    /** 默认分页大小 */
    public static final int DEFAULT_PAGE_SIZE = 10;
    /** 最大分页大小 */
    public static final int MAX_PAGE_SIZE = 100;

    // ==================== 订单状态 ====================
    public static final int ORDER_PENDING = 0;      // 待支付
    public static final int ORDER_PAID = 1;          // 已支付
    public static final int ORDER_ISSUED = 2;        // 已出票
    public static final int ORDER_CANCELLED = 3;     // 已取消
    public static final int ORDER_REFUNDED = 4;      // 已退款
    public static final int ORDER_TIMEOUT = 5;       // 超时关闭

    // ==================== 支付状态 ====================
    public static final int PAY_PENDING = 0;         // 待支付
    public static final int PAY_SUCCESS = 1;         // 支付成功
    public static final int PAY_FAIL = 2;            // 支付失败
    public static final int PAY_REFUND = 3;          // 已退款

    // ==================== 消息状态（本地消息表） ====================
    public static final String MSG_PENDING = "PENDING";
    public static final String MSG_SUCCESS = "SUCCESS";
    public static final String MSG_FAILED = "FAILED";

    // ==================== 用户角色 ====================
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    // ==================== 业务规则 ====================
    /** 订单超时时间（分钟） */
    public static final int ORDER_TIMEOUT_MINUTES = 15;
    /** 单用户单场次默认限购数量 */
    public static final int MAX_TICKETS_PER_USER = 4;
    /** 本地消息最大重试次数 */
    public static final int MAX_RETRY_COUNT = 5;
    /** Token有效期（小时） */
    public static final int TOKEN_EXPIRE_HOURS = 24;
}
