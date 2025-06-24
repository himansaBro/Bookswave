package com.codehck.BooksWave.PluginSystem.Inplim;

import com.codehck.BooksWave.PluginSystem.BookWavePlugin.PluginInformation;
import com.codehck.BooksWave.PluginSystem.BookWavePlugin.PluginResponce;
import com.codehck.BooksWave.PluginSystem.BookWavePlugin.ReportPluginData;
import com.codehck.BooksWave.Utils.CONSTENT;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.logging.Logger;

public class PluginLoader {
    private static Map<String, ReportPluginData> pluginData=new HashMap<>();
    private static Map<String,PluginInformation> pluginJars = new HashMap<>();

    public static int loadPlugins(){
        System.out.println("[Plugin Loader][Info] Plugin Loader Started");
        List<File> jarFiles = findReportJarFiles();
        if (jarFiles.isEmpty()) return 0;
        for (File jarfile:jarFiles){
            try {
                System.out.println("[Plugin Loader][ Info] Loading Plugin :"+jarfile.getName());
                PluginInformation pluginJar = loadPlugin(jarfile);
                String packageName = pluginJar.getPackageName();
                if (!pluginJars.containsKey(packageName)){
                    pluginJars.put(packageName,pluginJar);
                    Map<String,ReportPluginData> datas = pluginJar.getMetaData();
                    List<String> dataKeys = datas.keySet().stream().toList();
                    for (String dataKey:dataKeys) {
                        if (datas.get(dataKey)!=null){
                            pluginData.put(packageName+"-"+datas.get(dataKey).pluginName(),datas.get(dataKey));
                            System.out.println("[Plugin Loader][ Info] Loaded Plugin :"+packageName+"-"+datas.get(dataKey).pluginName());
                        }
                    }
                }
            }catch (Exception e){
                System.err.println("[Plugin Loader][Error] "+e);
            }
        }
        System.out.println("[Plugin Loader][Info] plugin Loader Finished. "+pluginData.size()+" of total plugins Loaded.");
        return pluginData.size();
    }
    public static boolean isPluginExist(String pluginName){
        return pluginData.containsKey(pluginName);
    }
    public static Map<String,ReportPluginData> getPluginData(){
        List<String> keys = pluginData.keySet().stream().toList();
        Map<String,ReportPluginData> sendlist = new HashMap<>();
        for (String key:keys){
            sendlist.put(key,pluginData.get(key).getDTO());
        }
        return sendlist;
    }
    public static PluginResponce executePlugin(Map<String,Object> data, String pluginName,String username,String[] permissions,boolean isAdmin){
        if (!isPluginExist(pluginName)) return PluginResponce.ofError("INVALID_PLUGIN");
        return pluginData.get(pluginName).plugin().generateReport(username,permissions,isAdmin,data);
    }
    public static void closePlugins(){
        List<String> k = pluginJars.keySet().stream().toList();
        for (String kk:k){
            pluginJars.get(kk).closePlugin();
            pluginJars.remove(kk);
        }
    }
    public static List<File> findReportJarFiles(){
        File folder = new File(CONSTENT.REPORT_PLUGIN_PATH);
        File[] jarFiles = folder.listFiles(((dir, name) -> name.endsWith(".jar")));
        return jarFiles!=null ? Arrays.asList(jarFiles) : Collections.emptyList();
    }

    public static PluginInformation loadPlugin(File jarFile) throws Exception{
        URL[] urls = {jarFile.toURI().toURL() };
        URLClassLoader classLoader = new URLClassLoader(urls,PluginInformation.class.getClassLoader());

        try (JarFile jar = new JarFile(jarFile)){
            Manifest manifest = jar.getManifest();
            String mainClassName = manifest.getMainAttributes().getValue("Main-Class");
            if (mainClassName==null){
                throw new RuntimeException("MainClass not Defined in manifest of "+jarFile.getName());
            }
            Class<?> clazz = classLoader.loadClass(mainClassName);
            Object pluginInstance = clazz.getDeclaredConstructor().newInstance();
            if (!(pluginInstance instanceof PluginInformation)){
                throw new RuntimeException("Main class does not implement PluginInformation");
            }
            return (PluginInformation) pluginInstance;
        }
    }
}
