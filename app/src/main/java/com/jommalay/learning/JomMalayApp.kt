package com.jommalay.learning

import android.app.Application

class JomMalayApp : Application() {

    /** Everything the app shares between screens. Created once, when first needed. */
    val container: AppContainer by lazy { AppContainer(this) }
}
