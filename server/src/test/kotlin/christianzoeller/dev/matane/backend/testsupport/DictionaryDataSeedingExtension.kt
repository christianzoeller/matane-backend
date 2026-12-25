package christianzoeller.dev.matane.backend.testsupport

import org.junit.jupiter.api.extension.BeforeAllCallback
import org.junit.jupiter.api.extension.ExtensionContext

class DictionaryDataSeedingExtension : BeforeAllCallback {
    override fun beforeAll(context: ExtensionContext) {
        DictionaryDataSeeder.seed()
    }
}
