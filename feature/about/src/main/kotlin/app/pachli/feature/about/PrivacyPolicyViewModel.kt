/*
 * Copyright (c) 2026 Pachli Association
 *
 * This file is part of Pachli.
 *
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 3 of the
 * License, or (at your option) any later version.
 *
 * Pachli is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even
 * the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with Pachli; if not,
 * see <http://www.gnu.org/licenses>.
 */

package app.pachli.feature.about

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mikepenz.markdown.model.State
import com.mikepenz.markdown.model.parseMarkdownFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class PrivacyPolicyViewModel @Inject constructor(
    @ApplicationContext val context: Context,
) : ViewModel() {
    /**
     * Hot flow of [State] parsing the Markdown in `assets/PRIVACY.md`.
     */
    val policyMarkdownState: StateFlow<State> =
        flow {
            val policy = try {
                context.assets.open("PRIVACY.md").bufferedReader().use { it.readText() }
            } catch (_: IOException) {
                "[Pachli Privacy Policy](https://pachli.app/privacy/)"
            }
            emit(policy)
        }
            .flowOn(Dispatchers.IO)
            .flatMapLatest { parseMarkdownFlow(it) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, State.Loading())
}
