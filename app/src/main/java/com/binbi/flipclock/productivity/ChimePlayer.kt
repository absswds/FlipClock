package com.binbi.flipclock.productivity

/** Interface for playing completion chimes. Decoupled from Android AudioTrack for testability. */
interface ChimePlayer {
    fun play()
}
