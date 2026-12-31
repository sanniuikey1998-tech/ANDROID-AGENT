package com.example.memory.mapper

import com.example.data.db.entities.ComposedMemoryEntity
import com.example.data.db.entities.MemoryEntity
import com.example.data.db.entities.MemoryRelationshipEntity
import com.example.memory.embedding.LocalSemanticVectorizer
import com.example.memory.model.ComposedMemory
import com.example.memory.model.Memory
import com.example.memory.model.MemoryRelationship
import com.example.memory.model.MemorySource
import com.example.memory.model.MemorySourceType
import com.example.memory.model.MemoryType
import com.example.memory.model.RelationType
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object MemoryMappers {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val floatListType = Types.newParameterizedType(List::class.java, java.lang.Float::class.java)

    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)
    private val floatListAdapter = moshi.adapter<List<Float>>(floatListType)

    fun toDomain(entity: MemoryEntity): Memory {
        val tags = try { stringListAdapter.fromJson(entity.tagsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val urls = try { stringListAdapter.fromJson(entity.urlsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val embedding = try {
            entity.embeddingJson?.let { floatListAdapter.fromJson(it) }
        } catch (e: Exception) { null }
        val relatedIds = try { stringListAdapter.fromJson(entity.relatedMemoryIdsJson) ?: emptyList() } catch (e: Exception) { emptyList() }

        val sourceType = try { MemorySourceType.valueOf(entity.sourceType) } catch (e: Exception) { MemorySourceType.USER }
        val memType = MemoryType.fromString(entity.type)

        return Memory(
            id = entity.id,
            type = memType,
            title = entity.title,
            content = entity.content,
            summary = entity.summary,
            tags = tags,
            urls = urls,
            source = MemorySource(
                sourceType = sourceType,
                url = entity.sourceUrl,
                title = entity.sourceTitle,
                confidence = entity.confidence
            ),
            confidence = entity.confidence,
            importance = entity.importance,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            embedding = embedding,
            relatedMemoryIds = relatedIds,
            isArchived = entity.isArchived,
            supersededById = entity.supersededById
        )
    }

    fun toEntity(domain: Memory): MemoryEntity {
        val tagsJson = stringListAdapter.toJson(domain.tags)
        val urlsJson = stringListAdapter.toJson(domain.urls)
        val embedding = domain.embedding ?: LocalSemanticVectorizer.vectorize("${domain.title} ${domain.content} ${domain.tags.joinToString(" ")}")
        val embeddingJson = floatListAdapter.toJson(embedding)
        val relatedIdsJson = stringListAdapter.toJson(domain.relatedMemoryIds)

        return MemoryEntity(
            id = domain.id,
            type = domain.type.name,
            title = domain.title,
            content = domain.content,
            summary = domain.summary,
            tagsJson = tagsJson,
            urlsJson = urlsJson,
            sourceType = domain.source.sourceType.name,
            sourceUrl = domain.source.url,
            sourceTitle = domain.source.title,
            confidence = domain.confidence,
            importance = domain.importance,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
            embeddingJson = embeddingJson,
            relatedMemoryIdsJson = relatedIdsJson,
            isArchived = domain.isArchived,
            supersededById = domain.supersededById
        )
    }

    fun toDomain(entity: MemoryRelationshipEntity): MemoryRelationship {
        val relType = try { RelationType.valueOf(entity.relationType) } catch (e: Exception) { RelationType.RELATED_TO }
        return MemoryRelationship(
            id = entity.id,
            sourceId = entity.sourceId,
            targetId = entity.targetId,
            relationType = relType,
            strength = entity.strength,
            description = entity.description
        )
    }

    fun toEntity(domain: MemoryRelationship): MemoryRelationshipEntity {
        return MemoryRelationshipEntity(
            id = domain.id,
            sourceId = domain.sourceId,
            targetId = domain.targetId,
            relationType = domain.relationType.name,
            strength = domain.strength,
            description = domain.description
        )
    }

    fun toDomain(entity: ComposedMemoryEntity): ComposedMemory {
        val goals = try { stringListAdapter.fromJson(entity.highLevelGoalsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val features = try { stringListAdapter.fromJson(entity.keyFeaturesJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val sourceIds = try { stringListAdapter.fromJson(entity.sourceMemoryIdsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val links = try { stringListAdapter.fromJson(entity.relatedLinksJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val tags = try { stringListAdapter.fromJson(entity.tagsJson) ?: emptyList() } catch (e: Exception) { emptyList() }

        return ComposedMemory(
            id = entity.id,
            title = entity.title,
            topic = entity.topic,
            summary = entity.summary,
            highLevelGoals = goals,
            keyFeatures = features,
            sourceMemoryIds = sourceIds,
            relatedLinks = links,
            tags = tags,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    fun toEntity(domain: ComposedMemory): ComposedMemoryEntity {
        return ComposedMemoryEntity(
            id = domain.id,
            title = domain.title,
            topic = domain.topic,
            summary = domain.summary,
            highLevelGoalsJson = stringListAdapter.toJson(domain.highLevelGoals),
            keyFeaturesJson = stringListAdapter.toJson(domain.keyFeatures),
            sourceMemoryIdsJson = stringListAdapter.toJson(domain.sourceMemoryIds),
            relatedLinksJson = stringListAdapter.toJson(domain.relatedLinks),
            tagsJson = stringListAdapter.toJson(domain.tags),
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt
        )
    }
}
