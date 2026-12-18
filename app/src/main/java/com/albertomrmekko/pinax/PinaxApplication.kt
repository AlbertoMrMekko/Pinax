package com.albertomrmekko.pinax

import android.app.Application
import com.albertomrmekko.pinax.data.PinaxContainer

internal class PinaxApplication : Application() {
    val container by lazy { PinaxContainer(this) }
}
