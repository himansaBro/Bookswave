package com.codehck.BooksWave.PluginSystem.BookWavePlugin;

public class PluginResponce {
    private boolean isFull;
    private String data;
    private String[] errors;
    public boolean isError(){
        return !isFull;
    }
    public boolean isSuccess(){
        return isFull;
    }
    private PluginResponce(String data){
        this.isFull=true;
        this.data=data;
    }
    private PluginResponce(String[] Errors){
        this.isFull=false;
        this.errors=Errors;
    }
    public static PluginResponce of(String data){
        return new PluginResponce(data);
    }
    public static PluginResponce ofError(String... Errors){
        return new PluginResponce(Errors);
    }

    public String getData() {
        return data;
    }

    public String[] getErrors() {
        return errors;
    }
}
