package com.vortex.mervitchop.utils;

public class Constants {
    // Firestore Collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_CATEGORIES = "categories";
    public static final String COLLECTION_DISHES = "dishes";
    public static final String COLLECTION_ORDERS = "orders";

    // Storage Paths
    public static final String STORAGE_DISHES = "dishes/";
    public static final String STORAGE_CATEGORIES = "categories/";
    public static final String STORAGE_USERS = "users/";

    // User Roles
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_CLIENT = "client";

    // SharedPreferences
    public static final String PREF_NAME = "MerviTchopPrefs";
    public static final String PREF_USER_ROLE = "user_role";
    public static final String PREF_USER_NAME = "user_name";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_TABLE_NUMBER = "table_number";

    // Intent Keys
    public static final String KEY_DISH_ID = "dish_id";
    public static final String KEY_CATEGORY_ID = "category_id";
    public static final String KEY_ORDER_ID = "order_id";
    public static final String KEY_IS_EDIT = "is_edit";

    // Order Status
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_PREPARING = "preparing";
    public static final String STATUS_READY = "ready";
    public static final String STATUS_DELIVERED = "delivered";
    public static final String STATUS_CANCELLED = "cancelled";
}
