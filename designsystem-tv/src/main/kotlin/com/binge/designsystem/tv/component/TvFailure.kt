package com.binge.designsystem.tv.component

import com.binge.designsystem.ErrorKind

/**
 * Why a load failed, as a TV screen says it: the [kind] picks the shared glyph and copy, and a [title] or [message] overrides
 * that copy for a failure only the caller can name (a rejected key is not "Not allowed"). One shape for every TV state type
 * that carries a failure, so a screen builds it once and each template draws it the same way.
 */
data class TvFailure(
    val kind: ErrorKind,
    val title: String? = null,
    val message: String? = null,
)
