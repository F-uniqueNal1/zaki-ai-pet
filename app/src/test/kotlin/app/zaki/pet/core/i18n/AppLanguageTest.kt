package app.zaki.pet.core.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguageTest {

    @Test
    fun storedValuesMapToLanguages() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored("system"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromStored("en"))
        assertEquals(AppLanguage.ARABIC, AppLanguage.fromStored("ar"))
    }

    @Test
    fun unknownStoredValueFallsBackToSystem() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored("fr"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStored(""))
    }

    @Test
    fun rtlDetectionHandlesRegionAndScriptSuffixes() {
        assertTrue(AppLanguage.isRtlLanguageTag("ar"))
        assertTrue(AppLanguage.isRtlLanguageTag("ar-EG"))
        assertTrue(AppLanguage.isRtlLanguageTag("ar_SA"))
        assertFalse(AppLanguage.isRtlLanguageTag("en-US"))
        assertFalse(AppLanguage.isRtlLanguageTag(null))
    }

    @Test
    fun explicitLanguagesExposeAppCompatTags() {
        assertEquals("en", AppLanguage.ENGLISH.languageTag)
        assertEquals("ar", AppLanguage.ARABIC.languageTag)
        assertEquals(null, AppLanguage.SYSTEM.languageTag)
    }
}
