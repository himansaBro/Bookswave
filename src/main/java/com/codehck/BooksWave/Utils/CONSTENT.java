package com.codehck.BooksWave.Utils;

import java.util.List;

public class CONSTENT {
    public static final Integer DEFAULT_PAGE_SIZE = 25;
    public static final Integer DEFAULT_MAX_PAGE_SIZE = 100;
    public static Integer MAX_LOGIN_ATTEMPTS = 5;
    public static List<String> PERMISSIONS = List.of
            (
            "CAN_GET_BOOK",
            "CAN_ADD_BOOK",
            "CAN_UPDATE_BOOK",
            "CAN_DELETE_BOOK",

            // Member Permissions
            "CAN_GET_MEMBER",
            "CAN_ADD_MEMBER",
            "CAN_UPDATE_MEMBER",
            "CAN_DELETE_MEMBER",

            // Member Level Permissions
            "CAN_GET_MEMBERLEVEL",
            "CAN_ADD_MEMBERLEVEL",
            "CAN_UPDATE_MEMBERLEVEL",
            "CAN_DELETE_MEMBERLEVEL",

            // User Permissions
            "CAN_GET_USER",
            "CAN_ADD_USER",
            "CAN_UPDATE_USER",
            "CAN_DELETE_USER",
            "CAN_DELETE_USERLEVEL",

            // Transaction Permissions
            "CAN_GET_TRANSACTION",
            "CAN_ADD_TRANSACTION",
            "CAN_RENEW_TRANSACTION",
            "CAN_END_TRANSACTION",

            // Borrow Permissions
            "CAN_GET_BORROW",

            // Importer Permissions
            "CAN_GET_IMPORTER",
            "CAN_ADD_IMPORTER",
            "CAN_UPDATE_IMPORTER",
            "CAN_DELETE_IMPORTER",

            // Publisher Permissions
            "CAN_GET_PUBLISHER",
            "CAN_ADD_PUBLISHER",
            "CAN_UPDATE_PUBLISHER",
            "CAN_DELETE_PUBLISHER",

            // Writer Permissions
            "CAN_GET_WRITER",
            "CAN_ADD_WRITER",
            "CAN_UPDATE_WRITER",
            "CAN_DELETE_WRITER",

            // Other Permissions
            "CAN_UPLOAD_IMAGE",
            "CAN_DELETE_ADMIN_SETUP");
    public static final String REPORT_PLUGIN_PATH ="./plugins/report";
    public static final String FEE_PLUGIN_PATH ="./plugins/feeCalculation";
}
