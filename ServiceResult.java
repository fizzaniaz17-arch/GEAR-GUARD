package com.gearguard.service;

/**
 * Generic result wrapper for service layer operations.
 * Encapsulates success/failure state, message, and payload.
 *
 * Pattern: Result Object (avoids checked exception propagation to UI layer)
 */
public class ServiceResult<T> {

    private final boolean success;
    private final String message;
    private final T data;

    private ServiceResult(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
    }

    public static <T> ServiceResult<T> success(T data, String message) {
        return new ServiceResult<>(true, data, message);
    }

    public static <T> ServiceResult<T> success(T data) {
        return new ServiceResult<>(true, data, "Success");
    }

    public static <T> ServiceResult<T> failure(String message) {
        return new ServiceResult<>(false, null, message);
    }

    public boolean isSuccess()  { return success; }
    public boolean isFailure()  { return !success; }
    public String  getMessage() { return message; }
    public T       getData()    { return data; }

    @Override
    public String toString() {
        return "ServiceResult{success=" + success + ", message='" + message + "'}";
    }
}