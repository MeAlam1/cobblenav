package com.metacontent.cobblenav.client.settings.pokefinder.type

import com.metacontent.cobblenav.client.settings.pokefinder.filter.SizeFilter
import com.metacontent.cobblenav.utils.I18nUtil.label
import com.metacontent.cobblenav.utils.extensions.gui

object SizeFilterType : EditableTextFilterType<SizeFilter>() {
	override val filterClass = SizeFilter::class.java

	override val typeIcon = gui("pokefinder/size")

	override val displayedName = label("pokefinder.filter.size")

	override fun createFilter(): SizeFilter = SizeFilter()

	override fun suggestions(): List<String> = listOf("<0.5", "<1", "1", ">1", ">1.5", "0.8-1.2")
}
