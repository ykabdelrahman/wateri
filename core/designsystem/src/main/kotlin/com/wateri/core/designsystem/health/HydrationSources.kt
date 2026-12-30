package com.wateri.core.designsystem.health

import androidx.annotation.StringRes
import com.wateri.core.designsystem.R

/** What a source backs up: the goal explainer, the drink-factor explainer, or both. */
enum class SourceTopic { GOAL, DRINKS }

/**
 * One published reference. [title] stays in its original language (English); [publisher] is translated.
 * Only links that were checked to open the named page are listed (see `docs/PRIVACY_POLICY.md` for how links open).
 */
data class HydrationSource(
    val title: String,
    @param:StringRes val publisher: Int,
    /** Publication year; null for web pages that are updated over time. */
    val year: Int?,
    val url: String,
    val topics: Set<SourceTopic>,
)

/**
 * The scientific and public-health sources behind the goal and drink explainers, also listed in Settings › About.
 *
 * Checked in December 2026: the NHS, CDC and EFSA pages opened and said what the explainers quote; Polhuis 2017 on
 * PubMed Central was confirmed by the feedback investigation. Not listed as links: the Maughan 2016 Beverage Hydration
 * Index paper, whose DOI only reached a publisher redirect, never the article (the drink explainer cites it as plain
 * text, see [BHI_CITATION_YEAR]); the EFSA 2010 opinion and the National Academies 2005 report, whose pages could not
 * be opened to check.
 */
object HydrationSources {
    val all: List<HydrationSource> = listOf(
        HydrationSource(
            title = "Water, drinks and hydration",
            publisher = R.string.ds_source_nhs,
            year = null,
            url = "https://www.nhs.uk/live-well/eat-well/food-guidelines-and-food-labels/water-drinks-nutrition/",
            topics = setOf(SourceTopic.GOAL, SourceTopic.DRINKS),
        ),
        HydrationSource(
            title = "EFSA sets European dietary reference values for nutrient intakes",
            publisher = R.string.ds_source_efsa,
            year = 2010,
            url = "https://www.efsa.europa.eu/en/press/news/nda100326",
            topics = setOf(SourceTopic.GOAL),
        ),
        HydrationSource(
            title = "About Water and Healthier Drinks",
            publisher = R.string.ds_source_cdc,
            year = null,
            url = "https://www.cdc.gov/healthy-weight-growth/water-healthy-drinks/index.html",
            topics = setOf(SourceTopic.GOAL),
        ),
        HydrationSource(
            title = "The Diuretic Action of Weak and Strong Alcoholic Beverages in Elderly Men",
            publisher = R.string.ds_source_polhuis,
            year = 2017,
            url = "https://pmc.ncbi.nlm.nih.gov/articles/PMC5537780/",
            topics = setOf(SourceTopic.DRINKS),
        ),
    )

    fun about(topic: SourceTopic): List<HydrationSource> = all.filter { topic in it.topics }

    /** Year of the Maughan et al. Beverage Hydration Index study, cited without a link in the drink explainer. */
    const val BHI_CITATION_YEAR = 2016
}
