package com.metacontent.cobblenav.client.settings.pokefinder.filter

abstract class EditableTextFilter : RadarFilter {
	open val separator: Char
		get() = ','

	abstract fun update(value: String)

	abstract fun asString(): String

	open fun isValid(): Boolean = true
}
