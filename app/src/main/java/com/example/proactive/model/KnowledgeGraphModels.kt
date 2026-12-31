package com.example.proactive.model

import java.util.UUID

enum class NodeType(val displayName: String) {
    PROJECT("Project"),
    GOAL("Goal"),
    KNOWLEDGE("Knowledge Node"),
    SKILL("Skill"),
    ROUTINE("Routine"),
    PREFERENCE("Preference"),
    EXPERIENCE("Experience"),
    DOCUMENT("Document"),
    APPLICATION("Application")
}

enum class RelationType(val label: String) {
    USES_SKILL("uses skill"),
    REQUIRES_APP("requires app"),
    REFERENCES_DOC("references document"),
    CONTAINS_GOAL("contains goal"),
    PRODUCES_KNOWLEDGE("produces knowledge"),
    BELONGS_TO_PROJECT("belongs to project"),
    PART_OF_ROUTINE("part of routine"),
    DERIVED_FROM_EXPERIENCE("derived from experience")
}

data class GraphNode(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val type: NodeType,
    val summary: String = "",
    val confidence: Float = 0.9f,
    val properties: Map<String, String> = emptyMap(),
    val accessCount: Int = 1,
    val lastAccessed: Long = System.currentTimeMillis()
)

data class GraphEdge(
    val id: String = UUID.randomUUID().toString(),
    val sourceId: String,
    val targetId: String,
    val relation: RelationType,
    val weight: Float = 1.0f
)

data class AutonomousKnowledgeGraph(
    val nodes: Map<String, GraphNode> = emptyMap(),
    val edges: List<GraphEdge> = emptyList(),
    val version: Long = System.currentTimeMillis()
) {
    fun findConnectedNodes(nodeId: String): List<Pair<RelationType, GraphNode>> {
        val connected = mutableListOf<Pair<RelationType, GraphNode>>()
        for (edge in edges) {
            if (edge.sourceId == nodeId) {
                nodes[edge.targetId]?.let { connected.add(edge.relation to it) }
            } else if (edge.targetId == nodeId) {
                nodes[edge.sourceId]?.let { connected.add(edge.relation to it) }
            }
        }
        return connected
    }
}
