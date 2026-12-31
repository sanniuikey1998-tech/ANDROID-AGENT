package com.example.learning.mapper

import com.example.data.db.entities.KnowledgeEntityDb
import com.example.data.db.entities.SkillEntity
import com.example.learning.model.KnowledgeConcept
import com.example.learning.model.KnowledgeEntity
import com.example.learning.model.Skill
import com.example.learning.model.SkillProcedureStep
import com.example.learning.model.VerificationStatus
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object LearningMappers {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val procedureListType = Types.newParameterizedType(List::class.java, SkillProcedureStep::class.java)
    private val conceptListType = Types.newParameterizedType(List::class.java, KnowledgeConcept::class.java)

    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)
    private val procedureListAdapter = moshi.adapter<List<SkillProcedureStep>>(procedureListType)
    private val conceptListAdapter = moshi.adapter<List<KnowledgeConcept>>(conceptListType)

    fun toDomain(entity: SkillEntity): Skill {
        val prereqs = try { stringListAdapter.fromJson(entity.prerequisitesJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val knowledgeIds = try { stringListAdapter.fromJson(entity.knowledgeIdsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val sourceUrls = try { stringListAdapter.fromJson(entity.sourceUrlsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val procedures = try { procedureListAdapter.fromJson(entity.proceduresJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val vStatus = try { VerificationStatus.valueOf(entity.verificationStatus) } catch (e: Exception) { VerificationStatus.UNVERIFIED }

        return Skill(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            domain = entity.domain,
            version = entity.version,
            prerequisites = prereqs,
            knowledgeIds = knowledgeIds,
            sourceUrls = sourceUrls,
            procedures = procedures,
            confidence = entity.confidence,
            verificationStatus = vStatus,
            executionCount = entity.executionCount,
            successRate = entity.successRate,
            userCorrections = entity.userCorrections,
            requiresExplicitConfirmation = entity.requiresExplicitConfirmation,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            parentSkillId = entity.parentSkillId
        )
    }

    fun toEntity(domain: Skill): SkillEntity {
        return SkillEntity(
            id = domain.id,
            name = domain.name,
            description = domain.description,
            domain = domain.domain,
            version = domain.version,
            prerequisitesJson = stringListAdapter.toJson(domain.prerequisites),
            knowledgeIdsJson = stringListAdapter.toJson(domain.knowledgeIds),
            sourceUrlsJson = stringListAdapter.toJson(domain.sourceUrls),
            proceduresJson = procedureListAdapter.toJson(domain.procedures),
            confidence = domain.confidence,
            verificationStatus = domain.verificationStatus.name,
            executionCount = domain.executionCount,
            successRate = domain.successRate,
            userCorrections = domain.userCorrections,
            requiresExplicitConfirmation = domain.requiresExplicitConfirmation,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
            parentSkillId = domain.parentSkillId
        )
    }

    fun toDomain(entity: KnowledgeEntityDb): KnowledgeEntity {
        val concepts = try { conceptListAdapter.fromJson(entity.conceptsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val patterns = try { stringListAdapter.fromJson(entity.patternsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val rules = try { stringListAdapter.fromJson(entity.detectionRulesJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val sources = try { stringListAdapter.fromJson(entity.sourceUrlsJson) ?: emptyList() } catch (e: Exception) { emptyList() }
        val tags = try { stringListAdapter.fromJson(entity.tagsJson) ?: emptyList() } catch (e: Exception) { emptyList() }

        return KnowledgeEntity(
            id = entity.id,
            topic = entity.topic,
            title = entity.title,
            summary = entity.summary,
            concepts = concepts,
            patterns = patterns,
            detectionRules = rules,
            sourceUrls = sources,
            confidence = entity.confidence,
            tags = tags,
            createdAt = entity.createdAt
        )
    }

    fun toEntity(domain: KnowledgeEntity): KnowledgeEntityDb {
        return KnowledgeEntityDb(
            id = domain.id,
            topic = domain.topic,
            title = domain.title,
            summary = domain.summary,
            conceptsJson = conceptListAdapter.toJson(domain.concepts),
            patternsJson = stringListAdapter.toJson(domain.patterns),
            detectionRulesJson = stringListAdapter.toJson(domain.detectionRules),
            sourceUrlsJson = stringListAdapter.toJson(domain.sourceUrls),
            confidence = domain.confidence,
            tagsJson = stringListAdapter.toJson(domain.tags),
            createdAt = domain.createdAt
        )
    }
}
