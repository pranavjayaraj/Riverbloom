package com.base.model.domain

import com.base.model.domain.model.ChimeKind

/**
 * Plays the soft chimes. One-shot audio is triggered from the UI layer in response to a
 * feature side effect, never held in State.
 *
 * The shipped implementation is intentionally minimal (see
 * [com.base.repository.data.AndroidSoundController]) and swappable.
 */
interface SoundController {
    fun playChime(kind: ChimeKind)
}
