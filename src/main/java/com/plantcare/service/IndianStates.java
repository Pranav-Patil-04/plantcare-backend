package com.plantcare.service;

import java.util.List;

/** Same list and order as the old checkout dropdown. */
public final class IndianStates {
    private IndianStates() {}

    private static final List<String> ALL = List.of(
            "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh", "Goa", "Gujarat",
            "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka", "Kerala", "Madhya Pradesh",
            "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab",
            "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura", "Uttar Pradesh",
            "Uttarakhand", "West Bengal", "Delhi", "Jammu and Kashmir", "Ladakh", "Chandigarh",
            "Puducherry");

    public static List<String> all() { return ALL; }

    public static boolean isValid(String state) { return state != null && ALL.contains(state); }
}
