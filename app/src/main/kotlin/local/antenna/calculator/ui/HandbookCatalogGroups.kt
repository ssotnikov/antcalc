package local.antenna.calculator.ui

import local.antenna.calculator.R

private class HandbookCatalogGroup(val title: Int, val variants: List<HandbookAntenna>)

private val handbookGroups = listOf(
    HandbookCatalogGroup(
        R.string.handbook_group_t2fd_title,
        listOf(
            HandbookAntenna.T2FD,
            HandbookAntenna.VERTICAL_T2FD,
        ),
    ),
    HandbookCatalogGroup(
        R.string.handbook_group_twelve_element_title,
        listOf(
            HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY,
            HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY,
        ),
    ),
    HandbookCatalogGroup(
        R.string.handbook_group_tv_uhf_yagi_title,
        listOf(
            HandbookAntenna.TV_UHF_EIGHT_ELEMENT,
            HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT,
            HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT,
        ),
    ),
).flatMap { group -> group.variants.map { it to group } }.toMap()

internal val HandbookAntenna.catalogCard: HandbookAntenna
    get() = handbookGroups[this]?.variants?.first() ?: this

internal val HandbookAntenna.catalogVariants: List<HandbookAntenna>
    get() = handbookGroups[this]?.variants ?: listOf(this)

internal val HandbookAntenna.catalogTitle: Int
    get() = handbookGroups[this]?.title ?: title

internal val HandbookAntenna.catalogVariantLabel: Int
    get() = when (this) {
        HandbookAntenna.T2FD -> R.string.handbook_variant_t2fd
        HandbookAntenna.VERTICAL_T2FD -> R.string.handbook_variant_vertical_t2fd
        HandbookAntenna.TWELVE_ELEMENT_VHF_ARRAY -> R.string.handbook_variant_twelve_element_vhf_array
        HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY -> R.string.handbook_variant_twelve_element_uhf_array
        HandbookAntenna.TV_UHF_EIGHT_ELEMENT -> R.string.handbook_variant_tv_uhf_eight_element
        HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT -> R.string.handbook_variant_tv_uhf_sixteen_element
        HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT -> R.string.handbook_variant_tv_uhf_twenty_four_element
        else -> title
    }

internal val HandbookAntenna.catalogVariantSearch: Int?
    get() = when (this) {
        HandbookAntenna.VERTICAL_T2FD -> R.string.handbook_variant_search_vertical_t2fd
        HandbookAntenna.TWELVE_ELEMENT_UHF_ARRAY -> R.string.handbook_variant_search_twelve_element_uhf_array
        HandbookAntenna.TV_UHF_SIXTEEN_ELEMENT -> R.string.handbook_variant_search_tv_uhf_sixteen_element
        HandbookAntenna.TV_UHF_TWENTY_FOUR_ELEMENT -> R.string.handbook_variant_search_tv_uhf_twenty_four_element
        else -> null
    }
