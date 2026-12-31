package com.example.accessibility

import com.example.data.model.ActionTarget
import com.example.data.model.UIElement

object UIElementFinder {

    fun findBestMatch(target: ActionTarget, elements: List<UIElement>): UIElement? {
        // 1. Match by Resource ID
        if (!target.resourceId.isNullOrBlank()) {
            val match = elements.firstOrNull { it.resourceId.contains(target.resourceId, ignoreCase = true) }
            if (match != null) return match
        }

        // 2. Match by exact text
        if (!target.text.isNullOrBlank()) {
            val exact = elements.firstOrNull { it.text.equals(target.text, ignoreCase = true) }
            if (exact != null) return exact

            // Contains text
            val contains = elements.firstOrNull { it.text.contains(target.text, ignoreCase = true) }
            if (contains != null) return contains
        }

        // 3. Match by Content Description
        if (!target.contentDescription.isNullOrBlank()) {
            val exactDesc = elements.firstOrNull { it.contentDescription.equals(target.contentDescription, ignoreCase = true) }
            if (exactDesc != null) return exactDesc

            val containsDesc = elements.firstOrNull { it.contentDescription.contains(target.contentDescription, ignoreCase = true) }
            if (containsDesc != null) return containsDesc
        }

        // 4. Match by fuzzy keywords
        val search = target.text ?: target.contentDescription
        if (!search.isNullOrBlank()) {
            val words = search.split(" ").filter { it.length > 2 }
            for (word in words) {
                val match = elements.firstOrNull {
                    it.text.contains(word, ignoreCase = true) ||
                    it.contentDescription.contains(word, ignoreCase = true)
                }
                if (match != null) return match
            }
        }

        // 5. Match by coordinates
        if (target.x != null && target.y != null) {
            val x = target.x.toInt()
            val y = target.y.toInt()
            return elements.firstOrNull {
                x in it.bounds.left..it.bounds.right && y in it.bounds.top..it.bounds.bottom
            }
        }

        return null
    }
}
