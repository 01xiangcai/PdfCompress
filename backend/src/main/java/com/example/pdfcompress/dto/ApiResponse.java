package com.example.pdfcompress.dto;

/**
 * 统一接口响应对象。
 *
 * @param <T> 响应数据类型
 */
public class ApiResponse<T> {
  private int code;
  private String msg;
  private T data;

  /**
   * 创建空响应对象。
   */
  public ApiResponse() {
  }

  /**
   * 创建完整响应对象。
   *
   * @param code 业务状态码，0 表示成功
   * @param msg 响应消息
   * @param data 响应数据
   */
  public ApiResponse(int code, String msg, T data) {
    this.code = code;
    this.msg = msg;
    this.data = data;
  }

  /**
   * 构造成功响应。
   *
   * @param data 响应数据
   * @param <T> 响应数据类型
   * @return 成功响应
   */
  public static <T> ApiResponse<T> success(T data) {
    return new ApiResponse<T>(0, "success", data);
  }

  /**
   * 构造成功响应。
   *
   * @param msg 响应消息
   * @param data 响应数据
   * @param <T> 响应数据类型
   * @return 成功响应
   */
  public static <T> ApiResponse<T> success(String msg, T data) {
    return new ApiResponse<T>(0, msg, data);
  }

  /**
   * 构造失败响应。
   *
   * @param msg 错误消息
   * @param <T> 响应数据类型
   * @return 失败响应
   */
  public static <T> ApiResponse<T> error(String msg) {
    return new ApiResponse<T>(1, msg, null);
  }

  /**
   * 获取业务状态码。
   *
   * @return 业务状态码
   */
  public int getCode() {
    return code;
  }

  /**
   * 设置业务状态码。
   *
   * @param code 业务状态码
   */
  public void setCode(int code) {
    this.code = code;
  }

  /**
   * 获取响应消息。
   *
   * @return 响应消息
   */
  public String getMsg() {
    return msg;
  }

  /**
   * 设置响应消息。
   *
   * @param msg 响应消息
   */
  public void setMsg(String msg) {
    this.msg = msg;
  }

  /**
   * 获取响应数据。
   *
   * @return 响应数据
   */
  public T getData() {
    return data;
  }

  /**
   * 设置响应数据。
   *
   * @param data 响应数据
   */
  public void setData(T data) {
    this.data = data;
  }
}
