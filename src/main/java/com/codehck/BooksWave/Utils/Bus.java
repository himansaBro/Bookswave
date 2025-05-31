package com.codehck.BooksWave.Utils;

public class Bus<T, S> {

    private T data = null;
    private S errs = null;
    private Integer errCode = null;

    public Bus<T, S> of(T data) {
        this.data = data;
        return this;
    }

    public static <T, S> Bus<T, S> empty() {
        return new Bus<>();
    }

    public boolean isPresent() {
        return data != null;
    }

    public boolean isEmpty() {
        return data == null;
    }

    public boolean isError() {
        return errCode != null;
    }

    public boolean isErrorNull() {
        return errs == null;
    }

    public S getErr() {
        return errs;
    }

    public T getData() {
        return data;
    }

    public Integer getErrCode() {
        return errCode;
    }

    public Bus<T, S> withError(S errs, Integer errCode) {
        this.errs = errs;
        this.errCode = errCode;
        return this;
    }
}