package com.vulmo.app.data.demo

/**
 * Process-wide toggle for demo mode. When on, repositories return canned [DemoData] instead of
 * hitting the backend, so every screen renders fully populated for a demo/screenshot. Flipped from
 * a debug-only control on the dashboard; stays off in release builds.
 */
object DemoMode {
    var enabled: Boolean = false
}
