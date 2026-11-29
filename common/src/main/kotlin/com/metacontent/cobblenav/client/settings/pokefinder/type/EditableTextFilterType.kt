package com.metacontent.cobblenav.client.settings.pokefinder.type

import com.metacontent.cobblenav.api.generalresources.ColorRepository
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderScreen.Companion.FIELD
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderScreen.Companion.LINE_HEIGHT
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderScreen.Companion.LINE_WIDTH
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderScreen.Companion.WIDGET_HEIGHT
import com.metacontent.cobblenav.client.gui.pokefinder.PokefinderScreen.Companion.WIDGET_WIDTH
import com.metacontent.cobblenav.client.gui.widget.TextFieldWidget
import com.metacontent.cobblenav.client.gui.widget.pokefinder.SuggestingTextFieldWidget
import com.metacontent.cobblenav.client.settings.pokefinder.filter.EditableTextFilter
import net.minecraft.client.gui.components.AbstractWidget

abstract class EditableTextFilterType<T : EditableTextFilter> : RadarFilterType<T> {
	open fun suggestions(): List<String> = emptyList()

	override fun createWidget(filter: T): AbstractWidget {
		val textField = TextFieldWidget(
			x = 0,
			y = 0,
			width = WIDGET_WIDTH,
			height = WIDGET_HEIGHT,
			lineWidth = LINE_WIDTH,
			lineHeight = LINE_HEIGHT,
			lineX = 5,
			// TODO: Look into making translatable
			default = filter.asString(),
			textColor = ColorRepository.get("pokefinder_text"),
			textureSheet = FIELD,
			onChange = filter::update,
		)
		val suggestions = suggestions()
		if (suggestions.isEmpty()) return textField
		return SuggestingTextFieldWidget(
			textField = textField,
			suggestions = suggestions,
			separator = filter.separator,
		)
	}
}
