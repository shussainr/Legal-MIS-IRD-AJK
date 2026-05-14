package com.ajklaw.casemanager.model

enum class CourtTier(val displayName: String) {
    SUPREME_COURT("Supreme Court of AJK"),
    HIGH_COURT("High Court of AJK"),
    SHARIAT_COURT("Shariat Court of AJK"),
    SERVICE_TRIBUNAL("Service Tribunal AJK"),
    ENVIRONMENTAL_TRIBUNAL("Environmental Tribunal AJK"),
    SESSION_DISTRICT_COURT("Session / District Courts Muzaffarabad"),
    CIVIL_COURT("Civil / Senior Civil Courts Muzaffarabad"),
    COMMISSION_APPEALS("Commission Appeals (Inland Revenue / Custom Appeals)")
}

enum class CaseStatus(val displayName: String) {
    PENDING("Pending"),
    RESERVED("Reserved for Judgment"),
    DISPOSED("Disposed"),
    CONSIGNED("Consigned")
}
