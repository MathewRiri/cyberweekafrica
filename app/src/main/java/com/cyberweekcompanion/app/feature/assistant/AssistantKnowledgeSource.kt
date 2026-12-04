package com.cyberweekcompanion.app.feature.assistant

import android.content.Context
import com.cyberweekcompanion.app.data.local.AgendaProgramSource
import com.cyberweekcompanion.app.data.local.PartnerCatalogSource
import com.cyberweekcompanion.app.data.local.SpeakerDirectorySource
import com.cyberweekcompanion.app.data.model.Exhibitor

/** Adapts the existing event catalogues for local answers; it does not maintain duplicate data. */
object AssistantKnowledgeSource {
    fun load(context: Context, exhibitors: List<Exhibitor> = emptyList()): AssistantKnowledge {
        val agenda = runCatching { AgendaProgramSource.load(context) }
        val speakers = runCatching { SpeakerDirectorySource.load(context) }
        val partners = runCatching { PartnerCatalogSource.load(context) }
        val partnerCatalog = partners.getOrNull()
        return AssistantKnowledge(
            sessions = agenda.getOrDefault(emptyList()),
            speakers = speakers.getOrDefault(emptyList()),
            partners = partnerCatalog?.records.orEmpty(),
            exhibitors = exhibitors,
            partnerSourceAvailable = partnerCatalog?.loadError == false,
            speakerSourceAvailable = speakers.isSuccess,
            agendaSourceAvailable = agenda.isSuccess
        )
    }
}
