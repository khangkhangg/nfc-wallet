package com.tapvault.nfc

import android.nfc.Tag
import kotlinx.coroutines.flow.MutableSharedFlow

/** App-wide bus: MainActivity's reader-mode callback emits tags; screens collect them. */
object TagEvents {
    val tags = MutableSharedFlow<Tag>(extraBufferCapacity = 1)
}
