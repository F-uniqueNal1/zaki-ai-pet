package app.zaki.pet.feature.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AiWorkerUrlTest {

    @Test
    fun acceptsHttpsOriginsAndAddsMissingScheme() {
        assertEquals("https://worker.example.workers.dev", normalizeAiWorkerUrl("worker.example.workers.dev"))
        assertEquals(
            "https://worker.example.workers.dev",
            normalizeAiWorkerUrl("  https://worker.example.workers.dev/  ")
        )
        assertEquals(
            "https://worker.example.workers.dev",
            normalizeAiWorkerUrl("HTTPS://Worker.Example.Workers.dev:443")
        )
        assertEquals(
            "https://worker.example.workers.dev:8443",
            normalizeAiWorkerUrl("https://worker.example.workers.dev:8443/")
        )
        assertEquals("https://a-b.c1.example.org", normalizeAiWorkerUrl("https://A-B.C1.Example.ORG"))
    }

    @Test
    fun rejectsBlankOversizedAndMissingHosts() {
        assertNull(normalizeAiWorkerUrl(null))
        assertNull(normalizeAiWorkerUrl(""))
        assertNull(normalizeAiWorkerUrl("   "))
        assertNull(normalizeAiWorkerUrl("https://"))
        assertNull(normalizeAiWorkerUrl("https://${"a".repeat(2049)}.example.dev"))
        assertNull(normalizeAiWorkerUrl("localhost"))
        assertNull(normalizeAiWorkerUrl("https://localhost"))
        assertNull(normalizeAiWorkerUrl("https://example"))
    }

    @Test
    fun rejectsNonHttpsCredentialsPathsQueriesAndFragments() {
        assertNull(normalizeAiWorkerUrl("http://worker.example.workers.dev"))
        assertNull(normalizeAiWorkerUrl("ftp://worker.example.workers.dev"))
        assertNull(normalizeAiWorkerUrl("https://user:pass@worker.example.workers.dev"))
        assertNull(normalizeAiWorkerUrl("https://worker.example.workers.dev/v1/chat"))
        assertNull(normalizeAiWorkerUrl("https://worker.example.workers.dev/?a=1"))
        assertNull(normalizeAiWorkerUrl("https://worker.example.workers.dev/#section"))
    }

    @Test
    fun rejectsMalformedHostsAndPorts() {
        assertNull(normalizeAiWorkerUrl("https://-bad.example.dev"))
        assertNull(normalizeAiWorkerUrl("https://bad-.example.dev"))
        assertNull(normalizeAiWorkerUrl("https://bad_host.example.dev"))
        assertNull(normalizeAiWorkerUrl("https://example..dev"))
        assertNull(normalizeAiWorkerUrl("https://${"a".repeat(64)}.example.dev"))
        assertNull(normalizeAiWorkerUrl("https://worker.example.dev:0"))
        assertNull(normalizeAiWorkerUrl("https://worker.example.dev:70000"))
        assertNull(normalizeAiWorkerUrl("https://worker.example.dev:abc"))
    }
}
