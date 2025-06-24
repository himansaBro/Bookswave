package com.codehck.BooksWave.PluginSystem.BookWavePlugin;

import java.util.Map;

public interface ReportPlugin {
    public PluginResponce generateReport(String userName, String[] UserPermissions, boolean isAdmin, Map<String,Object> params);
    public ReportPluginData UnitDetails();
}
