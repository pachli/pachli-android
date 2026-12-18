/* Copyright 2017 Andrew Dawson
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
package app.pachli.core.data.model

import android.os.Build
import app.pachli.core.common.util.shouldTrimStatus
import app.pachli.core.data.BuildConfig
import app.pachli.core.data.extensions.getAttachmentDisplayAction
import app.pachli.core.data.repository.PachliAccount
import app.pachli.core.database.model.TimelineStatusWithQuote
import app.pachli.core.model.AttachmentDisplayAction
import app.pachli.core.model.FilterAction
import app.pachli.core.model.FilterContext
import app.pachli.core.model.IStatus
import app.pachli.core.model.Status
import app.pachli.core.model.TimelineAccount
import app.pachli.core.model.TranslatedStatus
import app.pachli.core.model.TranslationState
import app.pachli.core.model.collection.CollectionCardViewData
import app.pachli.core.network.parseAsMastodonHtml
import app.pachli.core.network.replaceCrashingCharacters

/**
 * Interface for the data shown when viewing a status, or something that wraps
 * a status, like [NotificationViewData] or [ConversationViewData].
 *
 * See [IStatusItemViewData].
 *
 * @property pachliAccountId ID of the Pachli account that loaded this status.
 * @property id
 * @property username
 * @property rebloggedAvatar The avatar to show inset in the main avatar view. When viewing a
 * boosted status in a timeline this is avatar that boosted it, but when viewing a notification
 * about a boost or favourite this is the avatar that boosted/favourited it.
 * @property translation
 * @property isExpanded If the status includes a non-empty content warning ([spoilerText]),
 * specifies whether just the content warning is showing (false), or the whole status
 * content is showing (true). Ignored if there is no content warning.
 * @property isCollapsible True if the content of this status is long enough to be collapsed
 * (revealed with a "Show more" button).
 * @property isCollapsed True if [isCollapsible] is true and the additional content is hidden.
 * Ignored if [isCollapsible] is false.
 * @property status The underlying status.
 * @property actionable The "actionable" status; the one on which the user can perform actions
 * (reblog, favourite, reply, etc).
 *
 * For example, if this is status `B`, and `B` is a reblog of status `A`, then `A` is the
 * "actionable" status.
 *
 * If this is a top-level status (e.g., it's not a reblog, etc) then [status]
 * and [actionable] are the same.
 * @property actionableId The ID of the [actionable] status.
 * @property rebloggingStatus
 * @property filterAction If non-null, the [FilterAction] to apply, based on the user's choice,
 * preferences, and [actionable] content. If null use whatever the user's current filters
 * and preferences determine.
 * @property translationState The current [TranslationState]
 * @property attachmentDisplayAction The [AttachmentDisplayAction] to use for the [actionable]
 * attachments.
 * @property replyToAccount If [actionable] is a reply, the account being replied to.
 *
 * Null if [actionable] is not a reply, or [actionable] is a reply but there is no local copy of
 * the account details to show (a generic "reply" indicator should be shown).
 * @property isDetailed True if [actionable] should be shown with the "detailed" layout, making
 * it the status that has focus when viewing a thread.
 * @property isUsersStatus True if this status was posted by the user with [pachliAccountId].
 * @property isShowingContent True if this status' content is being shown (either because the
 * status has no spoiler warning, or because the user has clicked through the spoiler warning).
 * False if the content is not shown because the status has a warning and the user has not clicked
 * through.
 * @property collectionCardViewData Details for any collections cards displayed in this status.
 */
sealed interface IStatusViewData : IStatus {
    val pachliAccountId: Long

    val id: String
        get() = status.statusId

    val username: String

    // TODO: rebloggedAvatar is the wrong name for this property. Rename, maybe to
    // insetAvatar.
    val rebloggedAvatar: String?
        get() = if (status.reblog != null) {
            status.account.avatar
        } else {
            null
        }

    var translation: TranslatedStatus?
    val isExpanded: Boolean
    val isCollapsible: Boolean
    val isCollapsed: Boolean
    val status: Status
    val actionable: Status
        get() = status.actionableStatus
    val actionableId: String
        get() = status.actionableStatus.statusId

    val rebloggingStatus: Status?
        get() = if (status.reblog != null) status else null

    var filterAction: FilterAction
    val translationState: TranslationState
    val attachmentDisplayAction: AttachmentDisplayAction
    val replyToAccount: TimelineAccount?
    val isDetailed: Boolean
    val isUsersStatus: Boolean
    val isShowingContent: Boolean
    val collectionCardViewData: List<CollectionCardViewData>
}

/**
 * The [IStatusViewData] for a status and any status it quotes (if present).
 *
 * Collectively, these form a "status item", ready for display.
 */
sealed interface IStatusItemViewData : IStatusViewData {
    val statusViewData: StatusViewData
    val quotedViewData: StatusViewData?

    /**
     * @return [quotedViewData] as a [QuotedStatusViewData].
     */
    fun asQuotedStatusViewData() = quotedViewData?.let { quotedViewData ->
        QuotedStatusViewData(
            parentId = statusViewData.actionableId,
            statusViewData = quotedViewData,
            quoteState = statusViewData.quote!!.state,
        )
    }
}

/**
 * Contains a status, and an optional status being quoted.
 */
data class StatusItemViewData(
    override val statusViewData: StatusViewData,
    override val quotedViewData: StatusViewData? = null,
) : IStatusItemViewData, IStatusViewData by statusViewData {

    companion object {
        fun from(
            pachliAccount: PachliAccount,
            timelineStatusWithQuote: TimelineStatusWithQuote,
            isExpanded: Boolean,
            isDetailed: Boolean = false,
            filterAction: FilterAction,
            quoteFilterAction: FilterAction?,
            translationState: TranslationState = TranslationState.SHOW_ORIGINAL,
            showSensitiveMedia: Boolean,
            filterContext: FilterContext?,
        ): StatusItemViewData {
            return StatusItemViewData(
                statusViewData = StatusViewData.from(
                    pachliAccount,
                    timelineStatusWithQuote.timelineStatus.toStatus(),
                    translation = timelineStatusWithQuote.timelineStatus.translatedStatus?.asModel(),
                    isExpanded = timelineStatusWithQuote.timelineStatus.viewData?.expanded ?: isExpanded,
                    isCollapsed = timelineStatusWithQuote.timelineStatus.viewData?.contentCollapsed ?: true,
                    isDetailed = isDetailed,
                    filterAction = filterAction,
                    attachmentDisplayAction = timelineStatusWithQuote.timelineStatus.getAttachmentDisplayAction(
                        filterContext,
                        showSensitiveMedia,
                    ),
                    translationState = timelineStatusWithQuote.timelineStatus.viewData?.translationState ?: translationState,
                    replyToAccount = timelineStatusWithQuote.timelineStatus.replyAccount?.asModel(),
                    timelineCollections = timelineStatusWithQuote.timelineStatus.collectionCards.orEmpty(),
                ),
                quotedViewData = timelineStatusWithQuote.quotedStatus?.let { status ->
                    StatusViewData.from(
                        pachliAccount,
                        status.toStatus(),
                        isExpanded = status.viewData?.expanded ?: isExpanded,
                        isCollapsed = status.viewData?.contentCollapsed ?: true,
                        filterAction = quoteFilterAction ?: FilterAction.NONE,
                        attachmentDisplayAction = status.getAttachmentDisplayAction(
                            filterContext,
                            showSensitiveMedia,
                        ),
                        translationState = status.viewData?.translationState ?: translationState,
                        translation = status.translatedStatus?.asModel(),
                        replyToAccount = status.replyAccount?.asModel(),
                        timelineCollections = status.collectionCards.orEmpty(),
                    )
                },
            )
        }
    }
}

/**
 * Data required to display a status.
 */
data class StatusViewData(
    override val pachliAccountId: Long,
    override val status: Status,
    override var translation: TranslatedStatus? = null,
    override val isExpanded: Boolean,
    override val isCollapsed: Boolean,
    override var filterAction: FilterAction = FilterAction.NONE,
    override val translationState: TranslationState,
    override val attachmentDisplayAction: AttachmentDisplayAction,
    override val replyToAccount: TimelineAccount?,

    /**
     * Specifies whether this status should be shown with the "detailed" layout, meaning it is
     * the status that has a focus when viewing a thread.
     */
    override val isDetailed: Boolean = false,

    override val isUsersStatus: Boolean,
    override val collectionCardViewData: List<CollectionCardViewData>,
) : IStatusViewData, IStatus by status {
    override val isCollapsible: Boolean

    private val _content: CharSequence

    @Suppress("ktlint:standard:backing-property-naming")
    private val _translatedContent: CharSequence

    override val content: CharSequence
        get() = if (translationState == TranslationState.SHOW_TRANSLATION) _translatedContent else _content

    private val _spoilerText: String

    @Suppress("ktlint:standard:backing-property-naming")
    private val _translatedSpoilerText: String

    override val spoilerText: String
        get() = if (translationState == TranslationState.SHOW_TRANSLATION) _translatedSpoilerText else _spoilerText

    override val username: String

    /**
     * True if the status content is showing (either there is no spoiler text, or
     * the user has clicked through the spoiler warning).
     */
    // Use the original spoiler text, not the translated spoiler text, in case the
    // translation erroneously returned empty spoiler text.
    override val isShowingContent: Boolean
        get() = (_spoilerText.isBlank() || isExpanded)

    override val rebloggedAvatar: String?
        get() = if (status.reblog != null) {
            status.account.avatar
        } else {
            null
        }

    init {
        if (Build.VERSION.SDK_INT == 23) {
            // https://github.com/tuskyapp/Tusky/issues/563
            this._content = replaceCrashingCharacters(status.actionableStatus.content) ?: ""
            this._spoilerText =
                replaceCrashingCharacters(status.actionableStatus.spoilerText).toString()
            this.username =
                replaceCrashingCharacters(status.actionableStatus.account.username).toString()
            this._translatedContent = (translation?.content?.let { replaceCrashingCharacters(it) } ?: "")
            this._translatedSpoilerText = translation?.spoilerText?.let {
                replaceCrashingCharacters(it).toString()
            } ?: ""
        } else {
            this._content = status.actionableStatus.content
            this._translatedContent = translation?.content ?: ""
            this._spoilerText = status.actionableStatus.spoilerText
            this._translatedSpoilerText = translation?.spoilerText ?: ""
            this.username = status.actionableStatus.account.username
        }
        this.isCollapsible = shouldTrimStatus(this.content.parseAsMastodonHtml())
    }

    companion object {
        fun from(
            pachliAccount: PachliAccount,
            status: Status,
            isExpanded: Boolean,
            isCollapsed: Boolean,
            isDetailed: Boolean = false,
            filterAction: FilterAction = FilterAction.NONE,
            attachmentDisplayAction: AttachmentDisplayAction = AttachmentDisplayAction.Show(),
            translationState: TranslationState = TranslationState.SHOW_ORIGINAL,
            translation: TranslatedStatus? = null,
            replyToAccount: TimelineAccount?,
            timelineCollections: List<CollectionCardViewData>,
        ): StatusViewData {
            if (BuildConfig.DEBUG) {
                // TODO: Ensure that invalid state is not representable.
                // Currently the translation is encoded in both `translationState` and
                // `translation`. If they get out of sync then this will fire. It would be
                // better to encode the translation in a single type (enum, sealed class?)
                // that can only represent valid states, so this can't happen.
                if (translationState == TranslationState.SHOW_TRANSLATION && translation == null) {
                    throw IllegalStateException("trying to show a null translation")
                }
            }

            return StatusViewData(
                pachliAccountId = pachliAccount.config.pachliAccountId,
                status = status.copy(
                    // Ensure the tags have the `following` property set correctly,
                    // the property is typically null/missing from the server.
                    tags = status.tags.map {
                        it.copy(following = pachliAccount.followedHashtags.contains(it.name))
                    },
                ),
                translation = translation,
                isExpanded = isExpanded,
                isCollapsed = isCollapsed,
                filterAction = filterAction,
                translationState = translationState,
                attachmentDisplayAction = attachmentDisplayAction,
                replyToAccount = replyToAccount,
                isDetailed = isDetailed,
                isUsersStatus = pachliAccount.config.accountId == status.actionableStatus.account.accountId,
                collectionCardViewData = timelineCollections,
            )
        }
    }
}

/**
 * Data required to display a quoted status.
 *
 * @property parentId Actionable ID of the status that is quoting this
 * status. Required to revoke the quote.
 * @property statusViewData [StatusViewData] of the quoted status.
 * @property quoteState [Status.QuoteState] for the quote. Not all quotes are
 * displayed.
 */
data class QuotedStatusViewData(
    val parentId: String,
    val statusViewData: StatusViewData,
    val quoteState: Status.QuoteState,
) : IStatusViewData by statusViewData
