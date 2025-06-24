package com.codehck.BooksWave.PluginSystem.BookWavePlugin;

import java.util.Map;

public interface PluginInformation {
    public String getPackageName(); //unique name for package.
    public int getVersionNumber(); //version of package. if two packages with same name found, higher Version used.
    public Map<String,String> getPackageInfo(); // info about dev,Description, Company, Contacts.
    public Map<String,ReportPluginData> getMetaData(); //Map of all Modules inside. String is the key name of Module.
    public ReportPlugin getPlugin(String pluginID); // return plugin using Key.
    public void closePlugin();
}
