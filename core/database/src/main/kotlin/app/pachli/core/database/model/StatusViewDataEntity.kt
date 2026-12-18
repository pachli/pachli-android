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

package app.pachli.core.database.model

import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverters
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import app.pachli.core.database.Converters
import app.pachli.core.model.AttachmentDisplayAction
import app.pachli.core.model.FilterAction
import app.pachli.core.model.TranslationState

/**
 * The local view data for a status.
 *
 * There is *no* foreignkey relationship between this and [StatusEntity], as the view
 * data is kept even if the status is deleted from the local cache (e.g., during a refresh
 * operation).
 */
@Entity(
    primaryKeys = ["pachliAccountId", "statusId"],
    foreignKeys = [
        ForeignKey(
            entity = PachliAccountEntity::class,
            parentColumns = ["pachliAccountId"],
            childColumns = ["pachliAccountId"],
            onDelete = ForeignKey.CASCADE,
            deferred = true,
        ),
    ],
    indices = [Index(value = ["pachliAccountId"])],
)
@ColumnTypeConverters(Converters::class)
data class StatusViewDataEntity(
    val pachliAccountId: Long,
    val statusId: String,
    /** Corresponds to [app.pachli.viewdata.IStatusViewData.isExpanded] */
    val expanded: Boolean?,
    /** Corresponds to [app.pachli.viewdata.IStatusViewData.isCollapsed] */
    val contentCollapsed: Boolean?,
    /** Show the translated version of the status (if it exists) */
    @ColumnInfo(defaultValue = "SHOW_ORIGINAL")
    val translationState: TranslationState,
    @ColumnInfo(defaultValue = "NULL")
    val filterAction: FilterAction?,
    val attachmentDisplayAction: AttachmentDisplayAction?,
)

/**
 * Partial class for setting [StatusViewDataEntity.expanded] to [expanded].
 *
 * @see [app.pachli.core.database.dao.StatusDao.setExpanded]
 * @see [androidx.room.Upsert.entity]
 */
data class StatusViewDataExpanded(
    val pachliAccountId: Long,
    val statusId: String,
    val expanded: Boolean,
)

/**
 * Partial class for setting [StatusViewDataEntity.contentCollapsed] to [contentCollapsed].
 *
 * @see [app.pachli.core.database.dao.StatusDao.setContentCollapsed]
 * @see [androidx.room.Upsert.entity]
 */
data class StatusViewDataContentCollapsed(
    val pachliAccountId: Long,
    val statusId: String,
    val contentCollapsed: Boolean,
)

/**
 * Partial class for setting [StatusViewDataEntity.translationState] to [translationState].
 *
 * @see [app.pachli.core.database.dao.StatusDao.setTranslationState]
 * @see [androidx.room.Upsert.entity]
 */
data class StatusViewDataTranslationState(
    val pachliAccountId: Long,
    val statusId: String,
    val translationState: TranslationState,
)

/**
 * Partial class for setting [StatusViewDataEntity.filterAction] to
 * [filterAction].
 *
 * @see [app.pachli.core.database.dao.StatusDao.setFilterAction]
 */
data class StatusViewDataFilterAction(
    val pachliAccountId: Long,
    val statusId: String,
    val filterAction: FilterAction?,
)

/**
 * Partial class for setting [StatusViewDataEntity.attachmentDisplayAction] to
 * [attachmentDisplayAction].
 *
 * @see [app.pachli.core.database.dao.StatusDao.setAttachmentDisplayAction]
 */
data class StatusViewDataAttachmentDisplayAction(
    val pachliAccountId: Long,
    val statusId: String,
    val attachmentDisplayAction: AttachmentDisplayAction,
)
