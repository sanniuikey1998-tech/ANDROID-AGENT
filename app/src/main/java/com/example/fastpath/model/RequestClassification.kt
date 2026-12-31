package com.example.fastpath.model

enum class RequestCategory(val displayName: String, val complexityLevel: Int) {
    SIMPLE_CONVERSATION("Simple Conversation", 1),
    SIMPLE_QUESTION("Simple Question", 1),
    COMMAND("Single Direct Command", 2),
    TOOL_TASK("Tool Execution Task", 3),
    MULTI_STEP_TASK("Multi-Step Complex Task", 4),
    RESEARCH("Deep Research & Comparison", 5),
    COMPLEX_REASONING("Complex Multi-Modal Reasoning", 5),
    HIGH_RISK_ACTION("High Risk / Security Sensitive Action", 6)
}

data class ClassifiedRequest(
    val originalText: String,
    val category: RequestCategory,
    val confidence: Float,
    val isFastPathEligible: Boolean,
    val recommendedComplexityLevel: Int,
    val suggestedTool: String? = null,
    val targetApp: String? = null,
    val language: String = "en",
    val explanation: String = ""
)

enum class ComplexityLevel(val level: Int, val description: String) {
    LEVEL_1_SIMPLE_RESPONSE(1, "Direct fast response without multi-agent planning"),
    LEVEL_2_REASONING(2, "Single-turn focused reasoning / mathematical computation"),
    LEVEL_3_TOOL_EXECUTION(3, "Direct tool / Android UI interaction"),
    LEVEL_4_AGENT_PLANNING(4, "Multi-step decomposed task execution"),
    LEVEL_5_RESEARCH(5, "Multi-source research, search and synthesis"),
    LEVEL_6_FULL_COGNITIVE(6, "Full autonomous cognitive simulation and long-horizon goal")
}
