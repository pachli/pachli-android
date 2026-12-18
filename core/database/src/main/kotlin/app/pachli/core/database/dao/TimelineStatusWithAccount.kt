/*
 * Copyright (c) 2025 Pachli Association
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

package app.pachli.core.database.dao

import androidx.room3.DatabaseView
import androidx.room3.Embedded
import androidx.room3.Ignore
import app.pachli.core.database.model.StatusEntity
import app.pachli.core.database.model.StatusViewDataEntity
import app.pachli.core.database.model.TimelineAccountEntity
import app.pachli.core.database.model.TranslatedStatusEntity
import app.pachli.core.model.Attachment
import app.pachli.core.model.Card
import app.pachli.core.model.Emoji
import app.pachli.core.model.Hashtag
import app.pachli.core.model.Poll
import app.pachli.core.model.Status
import app.pachli.core.model.Status.Quote.HiddenQuote
import app.pachli.core.model.Status.Quote.ShallowQuote
import app.pachli.core.model.collection.CollectionCardViewData
import java.util.Date

/**
 * @property collectionCards Any collection cards associated with this
 * status. **Not** returned by this query, has to be resolved by the
 * caller, normally using [ResolveCollectionCardsPagingSource]. See
 * documentation in that class for more details.
 */
@DatabaseView(
    """
SELECT
    s.statusId,
    s.url,
    s.pachliAccountId,
    s.accountId,
    s.inReplyToId,
    s.inReplyToAccountId,
    s.createdAt,
    s.editedAt,
    s.emojis,
    s.reblogsCount,
    s.favouritesCount,
    s.repliesCount,
    s.quotesCount,
    s.reblogged,
    s.favourited,
    s.bookmarked,
    s.sensitive,
    s.spoilerText,
    s.visibility,
    s.mentions,
    s.tags,
    s.application,
    s.reblogStatusId,
    s.reblogAccountId,
    s.content,
    s.attachments,
    s.poll,
    s.card,
    s.muted,
    s.pinned,
    s.language,
    s.filtered,
    s.quoteState,
    s.quoteStatusId,
    s.quoteApproval,
    s.taggedCollections,
    a.accountId AS 'a_accountId',
    a.pachliAccountId AS 'a_pachliAccountId',
    a.localUsername AS 'a_localUsername',
    a.username AS 'a_username',
    a.displayName AS 'a_displayName',
    a.url AS 'a_url',
    a.avatar AS 'a_avatar',
    a.emojis AS 'a_emojis',
    a.bot AS 'a_bot',
    a.createdAt AS 'a_createdAt',
    a.limited AS 'a_limited',
    a.roles AS 'a_roles',
    a.pronouns AS 'a_pronouns',
    rb.accountId AS 'rb_accountId',
    rb.pachliAccountId AS 'rb_pachliAccountId',
    rb.localUsername AS 'rb_localUsername',
    rb.username AS 'rb_username',
    rb.displayName AS 'rb_displayName',
    rb.url AS 'rb_url',
    rb.avatar AS 'rb_avatar',
    rb.emojis AS 'rb_emojis',
    rb.bot AS 'rb_bot',
    rb.createdAt AS 'rb_createdAt',
    rb.limited AS 'rb_limited',
    rb.roles AS 'rb_roles',
    rb.pronouns AS 'rb_pronouns',
    svd.statusId AS 'svd_statusId',
    svd.pachliAccountId AS 'svd_pachliAccountId',
    svd.expanded AS 'svd_expanded',
    svd.contentCollapsed AS 'svd_contentCollapsed',
    svd.translationState AS 'svd_translationState',
    svd.filterAction AS 'svd_filterAction',
    svd.attachmentDisplayAction AS 'svd_attachmentDisplayAction',
    tr.statusId AS 't_statusId',
    tr.pachliAccountId AS 't_pachliAccountId',
    tr.detectedSourceLanguage AS 't_detectedSourceLanguage',
    tr.content AS 't_content',
    tr.spoilerText AS 't_spoilerText',
    tr.poll AS 't_poll',
    tr.attachments AS 't_attachments',
    tr.provider AS 't_provider',
    reply.accountId AS 'reply_accountId',
    reply.pachliAccountId AS 'reply_pachliAccountId',
    reply.localUsername AS 'reply_localUsername',
    reply.username AS 'reply_username',
    reply.displayName AS 'reply_displayName',
    reply.url AS 'reply_url',
    reply.avatar AS 'reply_avatar',
    reply.emojis AS 'reply_emojis',
    reply.bot AS 'reply_bot',
    reply.createdAt AS 'reply_createdAt',
    reply.limited AS 'reply_limited',
    reply.roles AS 'reply_roles',
    reply.pronouns AS 'reply_pronouns'
FROM StatusEntity AS s
LEFT JOIN TimelineAccountEntity AS a ON (s.pachliAccountId = a.pachliAccountId AND s.accountId = a.accountId)
LEFT JOIN TimelineAccountEntity AS rb ON (s.pachliAccountId = rb.pachliAccountId AND s.reblogAccountId = rb.accountId)
LEFT JOIN
    StatusViewDataEntity AS svd
    ON (s.pachliAccountId = svd.pachliAccountId AND (s.statusId = svd.statusId OR s.reblogStatusId = svd.statusId))
LEFT JOIN
    TranslatedStatusEntity AS tr
    ON (s.pachliAccountId = tr.pachliAccountId AND (s.statusId = tr.statusId OR s.reblogStatusId = tr.statusId))
LEFT JOIN TimelineAccountEntity AS reply ON (s.pachliAccountId = reply.pachliAccountId AND s.inReplyToAccountId = reply.accountId)
""",
)
data class TimelineStatusWithAccount(
    @Embedded
    val status: StatusEntity,
    @Embedded(prefix = "a_")
    val account: TimelineAccountEntity,
    @Embedded(prefix = "rb_")
    val reblogAccount: TimelineAccountEntity? = null,
    @Embedded(prefix = "svd_")
    val viewData: StatusViewDataEntity? = null,
    @Embedded(prefix = "t_")
    val translatedStatus: TranslatedStatusEntity? = null,
    @Embedded(prefix = "reply_")
    val replyAccount: TimelineAccountEntity? = null,
    @Ignore
    val collectionCards: List<CollectionCardViewData>? = null,
) {
    /**
     * Returns a [Status] from [this].
     *
     * Any embedded quotes are returned as a [ShallowQuote]. Use
     * [app.pachli.core.database.model.TimelineStatusWithQuote] to retain quotes.
     */
    fun toStatus(): Status {
        val attachments: List<Attachment> = status.attachments.orEmpty()
        val mentions: List<Status.Mention> = status.mentions.orEmpty()
        val tags: List<Hashtag> = status.tags
        val application = status.application
        val emojis: List<Emoji> = status.emojis
        val poll: Poll? = status.poll
        val card: Card? = status.card

        val reblog = status.reblogStatusId?.let { actionableId ->
            Status(
                statusId = actionableId,
                url = status.url,
                account = account.asModel(),
                inReplyToId = status.inReplyToId,
                inReplyToAccountId = status.inReplyToAccountId,
                reblog = null,
                content = status.content.orEmpty(),
                createdAt = Date(status.createdAt),
                editedAt = status.editedAt?.let { Date(it) },
                emojis = emojis,
                reblogsCount = status.reblogsCount,
                favouritesCount = status.favouritesCount,
                quotesCount = status.quotesCount,
                reblogged = status.reblogged,
                favourited = status.favourited,
                bookmarked = status.bookmarked,
                sensitive = status.sensitive,
                spoilerText = status.spoilerText,
                visibility = status.visibility,
                attachments = attachments,
                mentions = mentions,
                tags = tags,
                application = application,
                pinned = false,
                muted = status.muted,
                poll = poll,
                card = card,
                quote = reconstructQuote(status),
                quoteApproval = status.quoteApproval,
                repliesCount = status.repliesCount,
                language = status.language,
                filtered = status.filtered,
                taggedCollections = status.taggedCollections,
            )
        }
        return if (reblog != null) {
            Status(
                statusId = status.statusId,
                // no url for reblogs
                url = null,
                account = reblogAccount!!.asModel(),
                inReplyToId = null,
                inReplyToAccountId = null,
                reblog = reblog,
                content = "",
                // lie but whatever?
                createdAt = Date(status.createdAt),
                editedAt = null,
                emojis = listOf(),
                reblogsCount = 0,
                favouritesCount = 0,
                quotesCount = 0,
                reblogged = false,
                favourited = false,
                bookmarked = false,
                sensitive = false,
                spoilerText = "",
                visibility = status.visibility,
                attachments = listOf(),
                mentions = listOf(),
                tags = listOf(),
                application = null,
                pinned = status.pinned,
                muted = status.muted,
                poll = null,
                card = null,
                quote = reconstructQuote(status),
                quoteApproval = status.quoteApproval,
                repliesCount = status.repliesCount,
                language = status.language,
                filtered = status.filtered,
                taggedCollections = status.taggedCollections,
            )
        } else {
            Status(
                statusId = status.statusId,
                url = status.url,
                account = account.asModel(),
                inReplyToId = status.inReplyToId,
                inReplyToAccountId = status.inReplyToAccountId,
                reblog = null,
                content = status.content.orEmpty(),
                createdAt = Date(status.createdAt),
                editedAt = status.editedAt?.let { Date(it) },
                emojis = emojis,
                reblogsCount = status.reblogsCount,
                favouritesCount = status.favouritesCount,
                quotesCount = 0,
                reblogged = status.reblogged,
                favourited = status.favourited,
                bookmarked = status.bookmarked,
                sensitive = status.sensitive,
                spoilerText = status.spoilerText,
                visibility = status.visibility,
                attachments = attachments,
                mentions = mentions,
                tags = tags,
                application = application,
                pinned = status.pinned,
                muted = status.muted,
                poll = poll,
                card = card,
                quote = reconstructQuote(status),
                quoteApproval = status.quoteApproval,
                repliesCount = status.repliesCount,
                language = status.language,
                filtered = status.filtered,
                taggedCollections = status.taggedCollections,
            )
        }
    }

    /**
     * Reconstruct the quote from [status.quoteState][StatusEntity.quoteState] and
     * [status.quoteStatusId][StatusEntity.quoteStatusId].
     *
     * @return The quote, or null if no status was quoted.
     */
    private fun reconstructQuote(status: StatusEntity): Status.Quote? {
        status.quoteState ?: return null

        return when (status.quoteState) {
            // (Assumed) accepted quotes must have a server ID. If they don't (server bug
            // or incompatibility) fall back to the UNKNOWN.
            Status.QuoteState.ACCEPTED if status.quoteStatusId != null -> ShallowQuote(status.quoteState, status.quoteStatusId)
            Status.QuoteState.ASSUMED_ACCEPTED if status.quoteStatusId != null -> ShallowQuote(Status.QuoteState.ACCEPTED, status.quoteStatusId)
            Status.QuoteState.ACCEPTED,
            Status.QuoteState.ASSUMED_ACCEPTED,
            -> HiddenQuote(state = Status.QuoteState.UNKNOWN)

            // Every other state is hidden.
            Status.QuoteState.UNKNOWN,
            Status.QuoteState.PENDING,
            Status.QuoteState.REJECTED,
            Status.QuoteState.REVOKED,
            Status.QuoteState.DELETED,
            Status.QuoteState.UNAUTHORIZED,
            Status.QuoteState.BLOCKED_ACCOUNT,
            Status.QuoteState.BLOCKED_DOMAIN,
            Status.QuoteState.MUTED_ACCOUNT,
            -> HiddenQuote(state = status.quoteState)
        }
    }
}
