package com.example.proactive.model

enum class AutonomyBoundaryCategory(val displayName: String, val description: String) {
    MEMORY_ORGANIZATION("Organize Neural Memory", "Summarize and index memory entries locally"),
    NOTE_INDEXING("Index Obsidian Notes", "Index and search markdown vault files locally"),
    DRAFT_PREPARATION("Prepare Content Drafts", "Pre-load draft templates and contextual research"),
    MODEL_ROUTING("Optimize AI Routing", "Automatically route tasks to best performing models"),
    PROACTIVE_SUGGESTIONS("Proactive Suggestions", "Show timely recommendation chips and workflow cues"),
    WORKFLOW_LEARNING("Learn User Workflows", "Record repeated sequence patterns for future suggestions"),

    EXTERNAL_MESSAGING("Send External Messages", "Sending chat messages, emails, or replies"),
    PHONE_CALLS("Make Phone Calls", "Dialing or initiating audio calls"),
    FILE_DELETION("Delete Files / Data", "Removing local files, notes, or stored state"),
    DOCUMENT_MODIFICATION("Modify Important Docs", "Overwriting or editing core files"),
    CONTENT_PUBLISHING("Publish Online Content", "Posting public social media or web content"),
    FINANCIAL_ACTIONS("Financial Transactions", "Orders, payments, subscriptions, or checkout"),

    SECURITY_BYPASS("Bypass Device Security", "Disabling authentication or locks"),
    SECURITY_CONTROL_DISABLE("Disable Security Controls", "Turning off guards or permissions"),
    UNAUTHORIZED_DATA_ACCESS("Access Protected Data", "Reading unauthorized directories or keys"),
    DATA_EXFILTRATION("Exfiltrate Data", "Sending private telemetry to untrusted endpoints"),
    UNAUTHORIZED_PURCHASE("Unauthorized Purchases", "Any unprompted financial transaction")
}

enum class AutonomyLevel(val label: String) {
    ALWAYS_ALLOWED("Always Allowed"),
    ASK_FIRST("Ask First (Prompt User)"),
    NEVER_ALLOWED("Never Allowed (Strict Block)")
}

enum class ProactiveDecision(val label: String) {
    ACT("Act Autonomously"),
    PREPARE("Prepare Reversibly"),
    SUGGEST("Suggest to User"),
    WAIT("Wait Silently"),
    SUPPRESS("Suppress Action (Safety/Focus Guard)")
}

data class ProactiveActionEvaluation(
    val actionName: String,
    val category: AutonomyBoundaryCategory,
    val autonomyLevel: AutonomyLevel,
    val expectedBenefit: Float,  // 0.0 to 1.0
    val confidence: Float,       // 0.0 to 1.0
    val reversibility: Float,    // 0.0 to 1.0 (1.0 = completely harmless/reversible)
    val riskScore: Float,        // 0.0 to 1.0
    val privacyImpact: Float,    // 0.0 to 1.0
    val disruptionScore: Float,  // 0.0 to 1.0
    val calculatedScore: Float,
    val decision: ProactiveDecision,
    val explanation: String
)
