package com.codehck.BooksWave.DTO;

import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class ReqestDTO {
     public record LoginInitRequest(@NotNull String userName){}

    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private PageInfo page;

        public ApiResponse(boolean success,String massage,T data,int pageNo,int totalPages,int Entities){
            this.success=success;
            this.message= massage;
            this.data=data;
            this.page =new PageInfo(pageNo,totalPages,Entities);
        }
        public static ResponseEntity<ApiResponse<?>> NO_PERMISSION(){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ReqestDTO.ApiResponse<>(false,"NO_PERMISSION",null,0,0,0));
        }
        public static ResponseEntity<ApiResponse<?>> ERROR(HttpStatus status,String massage){
            return ResponseEntity.status(status).body(new ApiResponse<>(false,massage,null,0,0,0));
        }
        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }

        public PageInfo getPage() {
            return page;
        }

        public void setPage(PageInfo page) {
            this.page = page;
        }
// getters + setters
    }

    public static class PageInfo{
        private int pageNo;
        private int totalPages;
        private int entities;

        public PageInfo(int pageNo,int pages,int entities){
            this.pageNo = pageNo;
            this.totalPages = pages;
            this.entities=entities;
        }

        public int getPageNo() {
            return pageNo;
        }

        public void setPageNo(int pageNo) {
            this.pageNo = pageNo;
        }

        public int getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(int totalPages) {
            this.totalPages = totalPages;
        }

        public int getEntities() {
            return entities;
        }

        public void setEntities(int entities) {
            this.entities = entities;
        }
    }

    public record LoginRequest(@NotNull String userName,@NotNull String password){}
}
