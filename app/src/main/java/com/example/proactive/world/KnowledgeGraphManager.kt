package com.example.proactive.world

import android.util.Log
import com.example.proactive.model.AutonomousKnowledgeGraph
import com.example.proactive.model.GraphEdge
import com.example.proactive.model.GraphNode
import com.example.proactive.model.NodeType
import com.example.proactive.model.RelationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Manages the Dynamic Autonomous Knowledge Graph connecting Projects, Goals, Skills, Routines, and Apps.
 */
class KnowledgeGraphManager {
    companion object {
        private const val TAG = "KnowledgeGraphManager"
    }

    private val _graph = MutableStateFlow(buildDefaultGraph())
    val graph: StateFlow<AutonomousKnowledgeGraph> = _graph.asStateFlow()

    private fun buildDefaultGraph(): AutonomousKnowledgeGraph {
        val nodes = mutableMapOf<String, GraphNode>()
        val edges = mutableListOf<GraphEdge>()

        fun addNode(label: String, type: NodeType, summary: String = ""): GraphNode {
            val node = GraphNode(
                id = label.lowercase().replace(" ", "_"),
                label = label,
                type = type,
                summary = summary
            )
            nodes[node.id] = node
            return node
        }

        fun link(src: GraphNode, dst: GraphNode, relation: RelationType) {
            edges.add(GraphEdge(sourceId = src.id, targetId = dst.id, relation = relation))
        }

        val projResearch = addNode("Research & Learning", NodeType.PROJECT, "Deep investigation on AI and topics")
        val appChrome = addNode("Chrome", NodeType.APPLICATION, "Web browser for online articles")
        val appYouTube = addNode("YouTube", NodeType.APPLICATION, "Video search and tutorials")
        val appObsidian = addNode("Obsidian", NodeType.APPLICATION, "Markdown knowledge repository")
        val skillSummary = addNode("Summarize Article", NodeType.SKILL, "Extracts key highlights from text")
        val docNotes = addNode("Daily Notes", NodeType.DOCUMENT, "Local markdown journal and summaries")
        val routineMorning = addNode("Morning Briefing", NodeType.ROUTINE, "Checks weather, calendar, and active goals")

        link(projResearch, appChrome, RelationType.REQUIRES_APP)
        link(projResearch, appObsidian, RelationType.REQUIRES_APP)
        link(projResearch, skillSummary, RelationType.USES_SKILL)
        link(projResearch, docNotes, RelationType.REFERENCES_DOC)
        link(routineMorning, appYouTube, RelationType.PART_OF_ROUTINE)

        return AutonomousKnowledgeGraph(nodes = nodes, edges = edges)
    }

    fun upsertNode(label: String, type: NodeType, summary: String = "", properties: Map<String, String> = emptyMap()): GraphNode {
        val id = label.lowercase().replace(" ", "_")
        val current = _graph.value
        val existing = current.nodes[id]

        val node = if (existing != null) {
            existing.copy(
                summary = summary.ifBlank { existing.summary },
                accessCount = existing.accessCount + 1,
                lastAccessed = System.currentTimeMillis(),
                properties = existing.properties + properties
            )
        } else {
            GraphNode(
                id = id,
                label = label,
                type = type,
                summary = summary,
                properties = properties
            )
        }

        val updatedNodes = current.nodes.toMutableMap()
        updatedNodes[id] = node

        _graph.value = current.copy(nodes = updatedNodes, version = System.currentTimeMillis())
        Log.d(TAG, "Knowledge Graph upserted node: $label (${type.displayName})")
        return node
    }

    fun linkNodes(sourceId: String, targetId: String, relation: RelationType) {
        val current = _graph.value
        if (!current.nodes.containsKey(sourceId) || !current.nodes.containsKey(targetId)) return

        val alreadyExists = current.edges.any { it.sourceId == sourceId && it.targetId == targetId && it.relation == relation }
        if (!alreadyExists) {
            val edge = GraphEdge(sourceId = sourceId, targetId = targetId, relation = relation)
            _graph.value = current.copy(edges = current.edges + edge, version = System.currentTimeMillis())
            Log.d(TAG, "Linked: $sourceId -[${relation.label}]-> $targetId")
        }
    }

    fun getRelatedEntities(nodeId: String): List<Pair<RelationType, GraphNode>> {
        return _graph.value.findConnectedNodes(nodeId)
    }
}
