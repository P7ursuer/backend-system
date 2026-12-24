package com.backend.backend_system.common.result;

import lombok.Getter;

/**
 * 统一响应状态码（管理端 Result 包装）
 *
 * 分段约定（与移动端共用同一份语义）：
 * 0/2xx     成功与 HTTP 语义码（保留给管理端前端既有判断）
 * 1xxxx     通用错误
 * 2xxxx     鉴权
 * 3xxxx     业务
 * 4xxxx     配置 / 定位
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有操作权限"),
    NOT_FOUND(404, "资源不存在"),
    ERROR(500, "系统异常"),

    // ---------- 1xxxx 通用 ----------
    PARAM_INVALID(10001, "参数校验失败"),
    SYSTEM_ERROR(10002, "系统内部错误"),

    // ---------- 2xxxx 鉴权 ----------
    TOKEN_INVALID(20001, "未登录或令牌无效"),
    TOKEN_EXPIRED(20002, "令牌已过期"),
    NO_PERMISSION(20003, "无权访问该资源"),

    // ---------- 3xxxx 业务 ----------
    SPOT_OCCUPIED(30001, "车位已被占用"),
    HAS_ACTIVE_RESERVATION(30002, "已有进行中的预约"),
    LOT_DISABLED(30003, "车场已停用"),
    SPOT_NOT_RESERVABLE(30004, "该车位不可预约"),

    // ---------- 4xxxx 配置 / 定位 ----------
    PLAN_MISSING(40001, "楼层未配置平面图"),
    GRAPH_UNPUBLISHED(40002, "路网未发布"),
    BEACON_MISSING(40003, "信标未登记");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
