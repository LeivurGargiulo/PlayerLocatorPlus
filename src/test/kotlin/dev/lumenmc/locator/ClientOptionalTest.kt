package dev.lumenmc.locator

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import dev.lumenmc.locator.color.Messages

class ClientOptionalTest {
    private fun lang(name: String): Map<String, String> {
        val text = File("src/main/resources/assets/lumenlocator/lang/$name.json").readText()
        return Regex("\"((?:[^\"\\\\]|\\\\.)*)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"")
            .findAll(text).associate { it.groupValues[1] to it.groupValues[2] }
    }

    @Test
    fun clothConfigIsNeverNeededByCommonCode() {
        File("src/main").walk().filter { it.extension == "kt" || it.extension == "java" }.forEach {
            assertFalse(it.readText().contains("me.shedaniel"), it.path)
        }
        val depends = File("src/main/resources/fabric.mod.json").readText().substringAfter("\"depends\"").substringBefore("}")
        assertFalse(depends.contains("cloth"))
    }

    @Test
    fun translationsMatchAndFallbacksAreTheEnglishText() {
        val en = lang("en_us")
        assertEquals(en.keys, lang("es_ar").keys)
        Messages.FALLBACKS.forEach { (key, text) -> assertEquals(en[key], text, key) }
    }
}
