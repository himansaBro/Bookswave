package com.codehck.BooksWave.Rest;

public class AuditContext {
    private static final ThreadLocal<Integer> currentUser = new ThreadLocal<>();
    public static void set(Integer userID){
        currentUser.set(userID);
    }
    public static Integer getCurrentUser(){
        return currentUser.get();
    }
    public static void clear(){
        currentUser.remove();
    }
}
