package com.example.agi.learning

import android.util.Log
import com.example.agi.model.AbstractConceptNode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages abstract concept memory and cross-domain transfer learning.
 * Stores general concepts and rules rather than fixed app-specific coordinates.
 */
class AbstractConceptManager {
    companion object {
        private const val TAG = "AbstractConceptManager"
    }

    private val _concepts = MutableStateFlow<List<AbstractConceptNode>>(buildInitialConcepts())
    val concepts: StateFlow<List<AbstractConceptNode>> = _concepts.asStateFlow()

    private fun buildInitialConcepts(): List<AbstractConceptNode> {
        return listOf(
            AbstractConceptNode(
                conceptName = "Scrollable Accessibility Traversal",
                description = "Android scrollable views expose ACTION_SCROLL_FORWARD and child accessibility nodes",
                domain = "Android UI Automation",
                generalizedRule = "When list element is not in viewport, dispatch scroll action rather than guessing screen coordinates.",
                concreteApplications = listOf("WhatsApp Contact List", "System Settings", "Chrome Web View", "File Manager", "Obsidian Note List"),
                confidence = 0.98f
            ),
            AbstractConceptNode(
                conceptName = "Input Form State Confirmation",
                description = "Text fields require focus acquisition before programmatic text insertion",
                domain = "Input Synthesis",
                generalizedRule = "Verify accessibility focus and editability flag before dispatching ACTION_SET_TEXT.",
                concreteApplications = listOf("Search Bars", "Messaging Input", "Obsidian Search", "Calendar Event Title"),
                confidence = 0.96f
            ),
            AbstractConceptNode(
                conceptName = "Information Disambiguation Rule",
                description = "Ambiguous target entities with equal confidence must trigger user clarification",
                domain = "Curiosity & Safety",
                generalizedRule = "If candidate entity matches > 1 without distinct metadata, ask user rather than executing arbitrary choice.",
                concreteApplications = listOf("Contact Disambiguation", "File Overwrite Confirmation", "Payment Recipients"),
                confidence = 0.99f
            )
        )
    }

    fun addConcept(
        conceptName: String,
        description: String,
        domain: String,
        generalizedRule: String,
        concreteApplications: List<String>
    ) {
        val node = AbstractConceptNode(
            conceptName = conceptName,
            description = description,
            domain = domain,
            generalizedRule = generalizedRule,
            concreteApplications = concreteApplications
        )
        _concepts.value = listOf(node) + _concepts.value
        Log.i(TAG, "Added abstract concept: $conceptName ($domain)")
    }

    fun findRelevantConceptsForDomain(domainOrApp: String): List<AbstractConceptNode> {
        return _concepts.value.filter {
            it.domain.contains(domainOrApp, ignoreCase = true) ||
            it.concreteApplications.any { app -> app.contains(domainOrApp, ignoreCase = true) }
        }
    }
}
