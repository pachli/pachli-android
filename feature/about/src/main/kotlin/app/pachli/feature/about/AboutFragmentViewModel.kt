/*
 * Copyright 2024 Pachli Association
 *
 * This file is a part of Pachli.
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
import app.pachli.core.common.util.versionName
import app.pachli.core.data.repository.AccountManager
import app.pachli.core.data.repository.Loadable
import app.pachli.core.preferences.LinksToUnderline
import app.pachli.core.preferences.SharedPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class AboutFragmentViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val accountManager: AccountManager,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel() {

    /**
     * @property versionName Pachli version name, e.g., "3.11.0"
     * @property underlineLinks True if links should be underlined.
     * @property customInstance Build Config "customInstance" flavour
     * value. Empty if no custom instance was defined.
     * @property accountInfo Information about the user's account.
     */
    internal data class UiState(
        val versionName: String,
        val underlineLinks: Boolean,
        val customInstance: String,
        val accountInfo: Loadable<AccountInfo> = Loadable.Loading,
    )

    /**
     * Information about the user's account.
     *
     * @property username Username.
     * @property domain Domain.
     * @property serverVersion Server's version string, as reported by the server.
     */
    internal data class AccountInfo(
        val username: String,
        val domain: String,
        val serverVersion: String,
    )

    private val pachliAccountId = MutableSharedFlow<Long>(replay = 1)

    internal val uiState = pachliAccountId.flatMapLatest {
        accountManager.getPachliAccountFlow(it).filterNotNull().map { pachliAccount ->
            UiState(
                versionName = versionName(context),
                underlineLinks = sharedPreferencesRepository.linksToUnderline.contains(LinksToUnderline.LINKS),
                customInstance = BuildConfig.CUSTOM_INSTANCE,
                accountInfo = Loadable.Loaded(
                    AccountInfo(
                        username = pachliAccount.config.username,
                        domain = pachliAccount.config.domain,
                        serverVersion = pachliAccount.server.rawVersion,
                    ),
                ),
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null,
    )

    internal fun setPachliAccountId(pachliAccountId: Long) {
        viewModelScope.launch { this@AboutFragmentViewModel.pachliAccountId.emit(pachliAccountId) }
    }
}
