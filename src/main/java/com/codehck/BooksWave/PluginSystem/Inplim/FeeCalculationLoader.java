package com.codehck.BooksWave.PluginSystem.Inplim;

import com.codehck.BooksWave.PluginSystem.BookWavePlugin.FeeCalculator;
import com.codehck.BooksWave.Utils.CONSTENT;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.jar.JarFile;
import java.util.jar.Manifest;

public class FeeCalculationLoader {
    public static FeeCalculator feeCalculator;
    public static boolean LoadCalculator(){
        System.out.println("[Fee Calculator Loader][ Info] Fee Calculator Loader Started.");
        Optional<FeeCalculator> calculator = getCalculator();
        if (calculator.isEmpty()){
            feeCalculator = new DefaultCalculator();
            System.out.println("[Fee Calculator Loader][ Warn] No applicable Calculator found. fallback to default one.");
            return false;
        }else {
            feeCalculator = calculator.get();
            System.out.println("[Fee Calculator Loader][ Info] fee Calculator Loaded.");
            return true;
        }
    }
    public static Optional<FeeCalculator> getCalculator(){
        List<File> jarFiles = findFeeJarFiles();
        if (jarFiles.isEmpty()) return Optional.empty();
        for (File jarFile:jarFiles){
            try {
                FeeCalculator feeCalculator= loadPlugin(jarFile);
                return Optional.of(feeCalculator);
            }catch (Exception e){
                System.err.println("[Fee Calculator Loader][Error] "+e.getMessage());
            }
        }
        return Optional.empty();
    }
    public static List<File> findFeeJarFiles(){
        File folder = new File(CONSTENT.FEE_PLUGIN_PATH);
        File[] jarFiles = folder.listFiles(((dir, name) -> name.endsWith(".jar")));
        return jarFiles!=null ? Arrays.asList(jarFiles) : Collections.emptyList();
    }

    public static FeeCalculator loadPlugin(File jarFile) throws Exception{
        URL[] urls = {jarFile.toURI().toURL() };
        URLClassLoader classLoader = new URLClassLoader(urls,FeeCalculator.class.getClassLoader());

        try (JarFile jar = new JarFile(jarFile)){
            Manifest manifest = jar.getManifest();
            String mainClassName = manifest.getMainAttributes().getValue("Main-Class");
            if (mainClassName==null){
                throw new RuntimeException("MainClass not Defined in manifest of "+jarFile.getName());
            }
            Class<?> clazz = classLoader.loadClass(mainClassName);
            Object pluginInstance = clazz.getDeclaredConstructor().newInstance();
            if (!(pluginInstance instanceof FeeCalculator)){
                throw new RuntimeException("Main class does not implement PluginInformation");
            }
            return (FeeCalculator) pluginInstance;
        }
    }
}
