package dev.lumenmc.locator.color

import com.mojang.brigadier.LiteralMessage
import com.mojang.brigadier.StringReader
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.synchronization.SingletonArgumentInfo
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.TextColor
import java.util.concurrent.CompletableFuture

class ColorArgumentType : ArgumentType<Int> {
    companion object {
        private val ERROR_INVALID_VALUE = DynamicCommandExceptionType { value ->
            LiteralMessage("Invalid color: $value")
        }

        @JvmField
        val SERIALIZER = SingletonArgumentInfo.contextFree(::ColorArgumentType)

        @JvmField
        val suggestionProvider = SuggestionProvider<SharedSuggestionProvider> { commandContext, suggestionsBuilder ->
            ColorArgumentType().listSuggestions(commandContext, suggestionsBuilder)
        }
    }

    override fun parse(reader: StringReader): Int {
        val string = if (reader.peek() == '#') {
            reader.skip()
            "#" + reader.readUnquotedString()
        } else {
            reader.readUnquotedString()
        }
        val result = TextColor.parseColor(string).result()
        if (result.isPresent) {
            return result.get().value
        }
        throw ERROR_INVALID_VALUE.createWithContext(reader, string)
    }

    override fun <S> listSuggestions(
        context: CommandContext<S>,
        builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        if (builder.remaining.isBlank()) {
            builder.suggest("#")
        }
        if (builder.remaining.startsWith("#") && builder.remaining.length < 7) {
            for (c in "0123456789abcdef") {
                builder.suggest(builder.remaining + c.toString())
            }
        }

        val colorNames = ChatFormatting.values().take(16).map { it.name.lowercase() }
        return SharedSuggestionProvider.suggest(colorNames, builder)
    }
}
