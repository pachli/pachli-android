/*
 * Copyright 2023 Pachli Association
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

package app.pachli.core.database

import android.annotation.SuppressLint
import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.DeleteColumn
import androidx.room3.DeleteTable
import androidx.room3.RenameColumn
import androidx.room3.RenameTable
import androidx.room3.RoomDatabase
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import app.pachli.core.database.dao.AccountDao
import app.pachli.core.database.dao.AnnouncementsDao
import app.pachli.core.database.dao.CollectionsDao
import app.pachli.core.database.dao.ContentFiltersDao
import app.pachli.core.database.dao.ConversationsDao
import app.pachli.core.database.dao.DebugDao
import app.pachli.core.database.dao.DraftDao
import app.pachli.core.database.dao.FollowingAccountDao
import app.pachli.core.database.dao.HashtagsDao
import app.pachli.core.database.dao.ListsDao
import app.pachli.core.database.dao.LogEntryDao
import app.pachli.core.database.dao.NotificationDao
import app.pachli.core.database.dao.RemoteKeyDao
import app.pachli.core.database.dao.ServerDao
import app.pachli.core.database.dao.StatusDao
import app.pachli.core.database.dao.TimelineDao
import app.pachli.core.database.dao.TimelineStatusWithAccount
import app.pachli.core.database.dao.TranslatedStatusDao
import app.pachli.core.database.model.AccountEntity
import app.pachli.core.database.model.AnnouncementEntity
import app.pachli.core.database.model.CollectionEntity
import app.pachli.core.database.model.CollectionItemEntity
import app.pachli.core.database.model.CollectionViewDataEntity
import app.pachli.core.database.model.ContentFiltersEntity
import app.pachli.core.database.model.ConversationEntity
import app.pachli.core.database.model.ConversationViewDataEntity
import app.pachli.core.database.model.DraftEntity
import app.pachli.core.database.model.FollowingAccountEntity
import app.pachli.core.database.model.HashtagEntity
import app.pachli.core.database.model.LogEntryEntity
import app.pachli.core.database.model.MastodonListEntity
import app.pachli.core.database.model.NotificationEntity
import app.pachli.core.database.model.NotificationViewDataEntity
import app.pachli.core.database.model.PachliAccountEntity
import app.pachli.core.database.model.ReferencedStatusId
import app.pachli.core.database.model.RemoteKeyEntity
import app.pachli.core.database.model.ServerEntity
import app.pachli.core.database.model.StatusEntity
import app.pachli.core.database.model.StatusViewDataEntity
import app.pachli.core.database.model.TimelineAccountEntity
import app.pachli.core.database.model.TimelineCollectionEntity
import app.pachli.core.database.model.TimelineStatusEntity
import app.pachli.core.database.model.TranslatedStatusEntity
import app.pachli.core.model.ContentFilterVersion
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import timber.log.Timber

@Suppress("ClassName")
@Database(
    entities = [
        AccountEntity::class,
        CollectionEntity::class,
        CollectionItemEntity::class,
        CollectionViewDataEntity::class,
        TimelineCollectionEntity::class,
        DraftEntity::class,
        PachliAccountEntity::class,
        StatusEntity::class,
        TimelineAccountEntity::class,
        ConversationEntity::class,
        RemoteKeyEntity::class,
        StatusViewDataEntity::class,
        TranslatedStatusEntity::class,
        LogEntryEntity::class,
        MastodonListEntity::class,
        ServerEntity::class,
        ContentFiltersEntity::class,
        AnnouncementEntity::class,
        FollowingAccountEntity::class,
        NotificationEntity::class,
        NotificationViewDataEntity::class,
        TimelineStatusEntity::class,
        ConversationViewDataEntity::class,
        HashtagEntity::class,
    ],
    views = [
        TimelineStatusWithAccount::class,
        ReferencedStatusId::class,
    ],
    version = 54,
    autoMigrations = [
        AutoMigration(from = 1, to = 2, spec = AppDatabase.MIGRATE_1_2::class),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7, spec = AppDatabase.MIGRATE_6_7::class),
        AutoMigration(from = 7, to = 8, spec = AppDatabase.MIGRATE_7_8::class),
        // 8 -> 9 is a custom migration
        AutoMigration(from = 9, to = 10),
        // 10 -> 11 is a custom migration
        AutoMigration(from = 11, to = 12, spec = AppDatabase.MIGRATE_11_12::class),
        // 12 -> 13 is a custom migration
        AutoMigration(from = 13, to = 14, spec = AppDatabase.MIGRATE_13_14::class),
        AutoMigration(from = 14, to = 15, spec = AppDatabase.MIGRATE_14_15::class),
        AutoMigration(from = 15, to = 16),
        AutoMigration(from = 16, to = 17),
        AutoMigration(from = 17, to = 18, spec = AppDatabase.MIGRATE_17_18::class),
        // 18 -> 19 is a custom migration
        AutoMigration(from = 19, to = 20, spec = AppDatabase.MIGRATE_19_20::class),
        AutoMigration(from = 20, to = 21),
        AutoMigration(from = 21, to = 22),
        // Removed nullability from some InstanceInfoEntity properties.
        // 22 -> 23 is a custom migration.
        // Added InstanceInfoEntity.maxMediaDescriptionChars.
        AutoMigration(from = 23, to = 24),
        // Added "isBot" to AccountEntity
        AutoMigration(from = 24, to = 25),
        // Migrated from core.network.model to core.model types, some embedded
        // JSON needs to be removed or updated.
        AutoMigration(from = 25, to = 26, spec = AppDatabase.MIGRATE_25_26::class),
        AutoMigration(from = 26, to = 27, spec = AppDatabase.MIGRATE_26_27::class),
        // Added NotificationAccountWarningEntity.
        AutoMigration(from = 27, to = 28),
        // Saving TimelineAccount.roles to the database.
        AutoMigration(from = 28, to = 29),
        // Record the attachment display action.
        AutoMigration(from = 29, to = 30, spec = AppDatabase.MIGRATE_29_30::class),
        // Add pronouns to TimelineAccountEntity and AccountEntity
        AutoMigration(from = 30, to = 31),
        // Add columns to handle quotes.
        AutoMigration(from = 31, to = 32, spec = AppDatabase.MIGRATE_31_32::class),
        // Improved cache pruning queries, and one-off cache clearing.
        AutoMigration(from = 32, to = 33, spec = AppDatabase.MIGRATE_32_33::class),
        // AccountEntity properties to store quote notification preferences.
        AutoMigration(from = 33, to = 34),
        // AccountEntity properties to quote policy.
        AutoMigration(from = 34, to = 35),
        // DraftEntity properties when quoting a status.
        AutoMigration(from = 35, to = 36),
        AutoMigration(from = 36, to = 37, spec = AppDatabase.MIGRATE_36_37::class),
        // Record cursor position, failure message, etc in DraftEntity
        AutoMigration(from = 37, to = 38, spec = AppDatabase.MIGRATE_37_38::class),
        // HashtagEntity, to show followed hashtags in timelines.
        AutoMigration(from = 38, to = 39),
        // Converting InstanceInfo to ServerLimits.
        AutoMigration(from = 39, to = 40, spec = AppDatabase.MIGRATE_39_40::class),
        AutoMigration(from = 40, to = 41, spec = AppDatabase.MIGRATE_40_41::class),
        // Store emojis directly in the Server class.
        AutoMigration(from = 41, to = 42, spec = AppDatabase.MIGRATE_41_42::class),
        // Renames, removal of NotificationReportEntity, etc.
        AutoMigration(from = 42, to = 43, spec = AppDatabase.MIGRATE_42_43::class),
        // Add .domain to FollowingAccountEntity
        AutoMigration(from = 43, to = 44),
        // Support Mastodon Collections.
        AutoMigration(from = 44, to = 45),
        // Make some Status(Entity) properties non-null,
        // done as a custom migration (45 -> 46)
        AutoMigration(from = 46, to = 47, spec = AppDatabase.MIGRATE_46_47::class),
        // Status.taggedCollection property
        AutoMigration(from = 47, to = 48),
        // Ensure an AccountEntity exists for each row in PachliAccountEntity.
        AutoMigration(from = 48, to = 49, spec = AppDatabase.MIGRATE_48_49::class),
        // Relationship between PachliAccount and AccountEntity
        AutoMigration(from = 49, to = 50, spec = AppDatabase.MIGRATE_49_50::class),
        // Moving default values out of PachliAccountEntity
        AutoMigration(from = 50, to = 51),
        // Moving Translation info to core.model
        AutoMigration(from = 51, to = 52),
        // Rename contentFilterAction to filterAction
        AutoMigration(from = 52, to = 53, spec = AppDatabase.MIGRATE_52_53::class),
        // Saving filterAction to StatusViewDataEntity
        AutoMigration(from = 53, to = 54),
    ],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun collectionsDao(): CollectionsDao
    abstract fun serverDao(): ServerDao
    abstract fun conversationDao(): ConversationsDao
    abstract fun timelineDao(): TimelineDao
    abstract fun draftDao(): DraftDao
    abstract fun remoteKeyDao(): RemoteKeyDao
    abstract fun translatedStatusDao(): TranslatedStatusDao
    abstract fun logEntryDao(): LogEntryDao
    abstract fun contentFiltersDao(): ContentFiltersDao
    abstract fun listsDao(): ListsDao
    abstract fun announcementsDao(): AnnouncementsDao
    abstract fun followingAccountDao(): FollowingAccountDao
    abstract fun notificationDao(): NotificationDao
    abstract fun statusDao(): StatusDao
    abstract fun hashtagsDao(): HashtagsDao
    abstract fun debugDao(): DebugDao

    @DeleteColumn("TimelineStatusEntity", "expanded")
    @DeleteColumn("TimelineStatusEntity", "contentCollapsed")
    @DeleteColumn("TimelineStatusEntity", "contentShowing")
    class MIGRATE_1_2 : AutoMigrationSpec

    /**
     * Part one of migrating [DraftEntity.scheduledAt] from String to Long.
     *
     * Copies existing data from `scheduledAt` into `scheduledAtLong`.
     */
    class MIGRATE_6_7 : AutoMigrationSpec {
        @SuppressLint("ConstantLocale")
        private val iso8601 = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.getDefault(),
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        override suspend fun onPostMigrate(connection: SQLiteConnection) {
            connection.prepare("SELECT id, scheduledAt FROM draftEntity").use { stmt ->
                while (stmt.step()) {
                    if (stmt.isNull(1)) continue

                    val scheduledAt = stmt.getText(1)
                    val scheduledDate = runCatching { iso8601.parse(scheduledAt) }
                        .getOrNull() ?: continue

                    connection.prepare("UPDATE OR ABORT DraftEntity SET scheduledAtLong = ? WHERE id = ?").use { update ->
                        update.bindLong(1, scheduledDate.time)
                        update.bindInt(2, stmt.getInt(0))
                        update.step()
                    }
                }
            }
        }
    }

    /**
     * Completes the migration started in [MIGRATE_6_7]. SQLite on Android can't
     * drop/rename columns, so use Room's annotations to generate the code to do this.
     */
    @DeleteColumn("DraftEntity", "scheduledAt")
    @RenameColumn("DraftEntity", "scheduledAtLong", "scheduledAt")
    class MIGRATE_7_8 : AutoMigrationSpec

    // lastNotificationId removed in favour of the REFRESH key in RemoteKeyEntity.
    @DeleteColumn("AccountEntity", "lastNotificationId")
    class MIGRATE_11_12 : AutoMigrationSpec

    // lastVisibleHomeTimelineStatusId removed in favour of the REFRESH key in RemoteKeyEntity.
    @DeleteColumn("AccountEntity", "lastVisibleHomeTimelineStatusId")
    class MIGRATE_13_14 : AutoMigrationSpec

    @RenameTable("TimelineStatusEntity", "StatusEntity")
    class MIGRATE_14_15 : AutoMigrationSpec

    @RenameColumn("StatusViewDataEntity", "timelineUserId", "pachliAccountId")
    class MIGRATE_17_18 : AutoMigrationSpec

    // Rename for consistency with other code.
    @RenameColumn("ConversationEntity", "accountId", "pachliAccountId")
    // Conversations are now ordered by date of most recent status.
    @DeleteColumn("ConversationEntity", "order")
    // Removing the embedded status from ConversationStatusEntity, and joining
    // on StatusEntity.
    @DeleteColumn("ConversationEntity", "s_id")
    @DeleteColumn("ConversationEntity", "s_url")
    @DeleteColumn("ConversationEntity", "s_inReplyToId")
    @DeleteColumn("ConversationEntity", "s_inReplyToAccountId")
    @DeleteColumn("ConversationEntity", "s_account")
    @DeleteColumn("ConversationEntity", "s_content")
    @DeleteColumn("ConversationEntity", "s_createdAt")
    @DeleteColumn("ConversationEntity", "s_editedAt")
    @DeleteColumn("ConversationEntity", "s_emojis")
    @DeleteColumn("ConversationEntity", "s_favouritesCount")
    @DeleteColumn("ConversationEntity", "s_repliesCount")
    @DeleteColumn("ConversationEntity", "s_favourited")
    @DeleteColumn("ConversationEntity", "s_bookmarked")
    @DeleteColumn("ConversationEntity", "s_sensitive")
    @DeleteColumn("ConversationEntity", "s_spoilerText")
    @DeleteColumn("ConversationEntity", "s_attachments")
    @DeleteColumn("ConversationEntity", "s_mentions")
    @DeleteColumn("ConversationEntity", "s_tags")
    @DeleteColumn("ConversationEntity", "s_showingHiddenContent")
    @DeleteColumn("ConversationEntity", "s_expanded")
    @DeleteColumn("ConversationEntity", "s_collapsed")
    @DeleteColumn("ConversationEntity", "s_muted")
    @DeleteColumn("ConversationEntity", "s_poll")
    @DeleteColumn("ConversationEntity", "s_language")
    @DeleteColumn("ConversationEntity", "s_showingHiddenContent")
    @DeleteColumn("ConversationEntity", "s_collapsed")
    @DeleteColumn("ConversationEntity", "s_expanded")
    class MIGRATE_19_20 : AutoMigrationSpec

    /**
     * Deletes content from tables that may have cached an obsolete JSON
     * serialisation format, as part of the transition from core.network.model
     * to core.model.
     */
    class MIGRATE_25_26 : AutoMigrationSpec {
        override suspend fun onPostMigrate(connection: SQLiteConnection) {
            connection.execSQL("DELETE FROM AnnouncementEntity")
            connection.execSQL("DELETE FROM ContentFiltersEntity")
            connection.execSQL("DELETE FROM ConversationViewDataEntity")
            connection.execSQL("DELETE FROM EmojisEntity")
            connection.execSQL("DELETE FROM StatusEntity")
            connection.execSQL("DELETE FROM TimelineAccountEntity")
        }
    }

    /**
     * Additional table updates.
     *
     * - InstanceInfoEntity references Emojis and is a cache.
     * - The user's account info might have custom emojis, clear it, it will
     *   be recreated on login.
     */
    class MIGRATE_26_27 : AutoMigrationSpec {
        override suspend fun onPostMigrate(connection: SQLiteConnection) {
            connection.execSQL("DELETE FROM InstanceInfoEntity")
            connection.execSQL("UPDATE AccountEntity SET emojis = '[]'")
        }
    }

    /**
     * `contentShowing` column is deleted, preferring the new `attachmentDisplayAction`
     * column.
     */
    @DeleteColumn("StatusViewDataEntity", "contentShowing")
    class MIGRATE_29_30 : AutoMigrationSpec

    @DeleteColumn("NotificationViewDataEntity", "contentFilterAction")
    class MIGRATE_31_32 : AutoMigrationSpec

    /**
     * Delete contents of key cache tables.
     *
     * https://github.com/pachli/pachli-android/pull/1932 fixed a cache
     * pruning bug, but the user may still have a lot of stale data. Wipe
     * the cache completely rather than wait for the next scheduled pruning/
     */
    class MIGRATE_32_33 : AutoMigrationSpec {
        override suspend fun onPostMigrate(connection: SQLiteConnection) {
            connection.execSQL("DELETE FROM TimelineStatusEntity")
            connection.execSQL("DELETE FROM StatusEntity")
            connection.execSQL("DELETE FROM TimelineAccountEntity")
            connection.execSQL("DELETE FROM ConversationEntity")
            connection.execSQL("DELETE FROM NotificationEntity")
            connection.execSQL("DELETE FROM StatusViewDataEntity")
            connection.execSQL("DELETE FROM TranslatedStatusEntity")
        }
    }

    /**
     * Properly delete contents of key cache tables.
     *
     * MIGRATE_32_33 wasn't being called, because the version of `onPostMigrate`
     * that takes a `SupportSQLiteDatabase` as a parameter isn't called if
     * Room is configured with a custom driver.
     */
    class MIGRATE_36_37 : AutoMigrationSpec {
        override suspend fun onPostMigrate(connection: SQLiteConnection) {
            connection.execSQL("DELETE FROM TimelineStatusEntity")
            connection.execSQL("DELETE FROM StatusEntity")
            connection.execSQL("DELETE FROM TimelineAccountEntity")
            connection.execSQL("DELETE FROM ConversationEntity")
            connection.execSQL("DELETE FROM NotificationEntity")
            connection.execSQL("DELETE FROM StatusViewDataEntity")
            connection.execSQL("DELETE FROM TranslatedStatusEntity")
        }
    }

    @DeleteColumn("DraftEntity", "failedToSend")
    @DeleteColumn("DraftEntity", "failedToSendNew")
    @RenameColumn("DraftEntity", "accountId", "pachliAccountId")
    class MIGRATE_37_38 : AutoMigrationSpec

    @DeleteTable("InstanceInfoEntity")
    class MIGRATE_39_40 : AutoMigrationSpec

    @RenameTable("AccountEntity", "PachliAccountEntity")
    class MIGRATE_40_41 : AutoMigrationSpec

    @DeleteTable("EmojisEntity")
    class MIGRATE_41_42 : AutoMigrationSpec

    @RenameColumn("NotificationEntity", "timelineUserId", "pachliAccountId")
    @RenameColumn("StatusEntity", "timelineUserId", "pachliAccountId")
    @RenameColumn("TimelineAccountEntity", "timelineUserId", "pachliAccountId")
    @RenameColumn("TranslatedStatusEntity", "timelineUserId", "pachliAccountId")
    @DeleteColumn("TimelineAccountEntity", "note")
    @DeleteTable("NotificationReportEntity")
    @DeleteTable("NotificationRelationshipSeveranceEventEntity")
    @DeleteTable("NotificationAccountWarningEntity")
    class MIGRATE_42_43 : AutoMigrationSpec {
        override suspend fun onPostMigrate(connection: SQLiteConnection) {
            // Delete notifications, the schema changes cause things like
            // NotificationReportEntity to have invalid values, which breaks the
            // first load from the database. Clearing the notifications forces
            // an immediate refresh to get valid data.
            connection.execSQL("DELETE FROM NotificationEntity")

            // Delete cached preview cards. TimelineAccount.id was renamed to
            // TimelineAccount.serverId, which is persisted as JSON in
            // Status.card.authors[].account. Clear the cards to prevent a
            // JSON decoding error. They're recreated as soon as the user
            // refreshes.
            connection.execSQL("UPDATE StatusEntity SET card = NULL")
        }
    }

    @RenameColumn(tableName = "NotificationViewDataEntity", fromColumnName = "serverId", toColumnName = "notificationId")
    @RenameColumn(tableName = "ConversationViewDataEntity", fromColumnName = "serverId", toColumnName = "conversationId")
    @RenameColumn(tableName = "NotificationEntity", fromColumnName = "report_target_serverId", toColumnName = "report_target_accountId")
    @RenameColumn(tableName = "NotificationEntity", fromColumnName = "collectionServerId", toColumnName = "collectionId")
    @RenameColumn(tableName = "NotificationEntity", fromColumnName = "statusServerId", toColumnName = "statusId")
    @RenameColumn(tableName = "NotificationEntity", fromColumnName = "accountServerId", toColumnName = "accountId")
    @RenameColumn(tableName = "NotificationEntity", fromColumnName = "serverId", toColumnName = "notificationId")
    @RenameColumn(tableName = "FollowingAccountEntity", fromColumnName = "serverId", toColumnName = "accountId")
    @RenameColumn(tableName = "AnnouncementEntity", fromColumnName = "accountId", toColumnName = "pachliAccountId")
    @RenameColumn(tableName = "AccountEntity", fromColumnName = "serverId", toColumnName = "accountId")
    @RenameColumn(tableName = "CollectionEntity", fromColumnName = "serverId", toColumnName = "collectionId")
    @RenameColumn(tableName = "CollectionItemEntity", fromColumnName = "collectionServerId", toColumnName = "collectionId")
    @RenameColumn(tableName = "CollectionItemEntity", fromColumnName = "serverId", toColumnName = "collectionItemId")
    @RenameColumn(tableName = "CollectionViewDataEntity", fromColumnName = "serverId", toColumnName = "collectionId")
    @RenameColumn(tableName = "ConversationEntity", fromColumnName = "id", toColumnName = "conversationId")
    @RenameColumn(tableName = "ConversationEntity", fromColumnName = "lastStatusServerId", toColumnName = "lastStatusId")
    @RenameColumn(tableName = "ContentFiltersEntity", fromColumnName = "accountId", toColumnName = "pachliAccountId")
    @RenameColumn(tableName = "DraftEntity", fromColumnName = "id", toColumnName = "draftId")
    @RenameColumn(tableName = "MastodonListEntity", fromColumnName = "accountId", toColumnName = "pachliAccountId")
    @RenameColumn(tableName = "PachliAccountEntity", fromColumnName = "id", toColumnName = "pachliAccountId")
    @RenameColumn(tableName = "RemoteKeyEntity", fromColumnName = "accountId", toColumnName = "pachliAccountId")
    @RenameColumn(tableName = "ServerEntity", fromColumnName = "accountId", toColumnName = "pachliAccountId")
    @RenameColumn(tableName = "StatusEntity", fromColumnName = "authorServerId", toColumnName = "accountId")
    @RenameColumn(tableName = "StatusEntity", fromColumnName = "reblogServerId", toColumnName = "reblogStatusId")
    @RenameColumn(tableName = "StatusEntity", fromColumnName = "serverId", toColumnName = "statusId")
    @RenameColumn(tableName = "StatusEntity", fromColumnName = "quoteServerId", toColumnName = "quoteStatusId")
    @RenameColumn(tableName = "StatusViewDataEntity", fromColumnName = "serverId", toColumnName = "statusId")
    @RenameColumn(tableName = "TimelineAccountEntity", fromColumnName = "serverId", toColumnName = "accountId")
    @RenameColumn(tableName = "TimelineCollectionEntity", fromColumnName = "serverId", toColumnName = "collectionId")
    @RenameColumn(tableName = "TimelineCollectionEntity", fromColumnName = "owner_serverId", toColumnName = "accountId")
    @RenameColumn(tableName = "TimelineStatusEntity", fromColumnName = "accountId", toColumnName = "pachliAccountId")
    @RenameColumn(tableName = "TranslatedStatusEntity", fromColumnName = "serverId", toColumnName = "statusId")
    class MIGRATE_46_47 : AutoMigrationSpec

    /**
     * Ensure an [AccountEntity] exists for each row in [PachliAccountEntity].
     *
     * Version 50 introduces a non-null FK relationship between
     * [PachliAccountEntity] and [AccountEntity], which will fail if there
     * isn't an [AccountEntity] to associate it with.
     */
    class MIGRATE_48_49 : AutoMigrationSpec {
        override suspend fun onPostMigrate(connection: SQLiteConnection) {
            /**
             * SQL to return the [pachliAccountId][PachliAccountEntity.pachliAccountId]
             * and  [accountId][PachliAccountEntity.accountId] for any
             * [PachliAccountEntity]that does not have a corresponding row
             * in the [AccountEntity] table.
             */
            val qPachliAccountEntity = """
SELECT
  p.pachliAccountId, p.accountId
FROM
  PachliAccountEntity AS p
LEFT JOIN
  AccountEntity AS a ON (a.pachliAccountId == p.pachliAccountId AND a.accountId == p.accountId)
WHERE a.accountId IS NULL            
            """.trimIndent()

            /**
             * SQL to insert a new [AccountEntity] by copying values from the
             * associated [PachliAccountEntity] and populating the rest of the
             * columns with defaults.
             */
            val qInsertAccountEntity =
                """
 INSERT INTO `AccountEntity`
    (`pachliAccountId`,`accountId`,`localUsername`,`username`,`displayName`,`createdAt`,`url`,
     `avatar`,`note`,`header`,`locked`,`lastStatusAt`,`followersCount`,`followingCount`,
     `statusesCount`,`bot`,`emojis`,`fields`,`movedAccount`,`limited`,`roles`,`pronouns`)
 SELECT pachliAccountId, accountId, userName, userName, displayName, null, "",
     profilePictureUrl, "", profileHeaderPictureUrl, locked, null, 0, 0,
     0, isBot, emojis, "[]", null, false, "[]", null
     FROM PachliAccountEntity WHERE pachliAccountId = ? AND accountId = ?
                """.trimIndent()

            connection.prepare(qPachliAccountEntity).use { stmt ->
                while (stmt.step()) {
                    val pachliAccountId = stmt.getLong(0)
                    val accountId = stmt.getText(1)

                    Timber.d("No AccountEntity for pachliAccountID = $pachliAccountId, accountId = $accountId")
                    connection.prepare(qInsertAccountEntity).use { stmt ->
                        stmt.bindLong(1, pachliAccountId)
                        stmt.bindText(2, accountId)
                        stmt.step()
                    }
                }
            }
        }
    }

    /**
     * Adds a 1:1 relationship between [PachliAccountEntity] and the [AccountEntity] for
     * the user's account. Columns that were duplicated in [PachliAccountEntity] are
     * deleted in favour of the equivalents in [AccountEntity].
     */
    @DeleteColumn(tableName = "PachliAccountEntity", columnName = "displayName")
    @DeleteColumn(tableName = "PachliAccountEntity", columnName = "profilePictureUrl")
    @DeleteColumn(tableName = "PachliAccountEntity", columnName = "profileHeaderPictureUrl")
    @DeleteColumn(tableName = "PachliAccountEntity", columnName = "emojis")
    @DeleteColumn(tableName = "PachliAccountEntity", columnName = "locked")
    @DeleteColumn(tableName = "PachliAccountEntity", columnName = "isBot")
    class MIGRATE_49_50 : AutoMigrationSpec

    // Rename ConversationViewDataEntity.contentFilterAction to be consistent
    // with StatusViewDataEntity.filterAction.
    @RenameColumn(
        tableName = "ConversationViewDataEntity",
        fromColumnName = "contentFilterAction",
        toColumnName = "filterAction",
    )
    class MIGRATE_52_53 : AutoMigrationSpec
}

val MIGRATE_8_9 = object : Migration(8, 9) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // clientId and clientSecret were made non-nullable. Before migrating data convert
        // any existing NULL values to the empty string.
        connection.execSQL("UPDATE `AccountEntity` SET `clientId` = '' WHERE `clientId` IS NULL")
        connection.execSQL("UPDATE `AccountEntity` SET `clientSecret` = '' WHERE `clientSecret` IS NULL")

        // Migrate the tables.
        //
        // - Mark AccountEntity.clientId and .clientSecret as NON NULL
        // - Delete InstanceEntity.emojiList
        // - Rename InstanceEntity.maximumTootCharacters to .maxPostCharacters
        // - Rename InstanceEntity to InstanceInfoEntity
        connection.execSQL("CREATE TABLE IF NOT EXISTS `EmojisEntity` (`accountId` INTEGER NOT NULL, `emojiList` TEXT NOT NULL, PRIMARY KEY(`accountId`), FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `MastodonListEntity` (`accountId` INTEGER NOT NULL, `listId` TEXT NOT NULL, `title` TEXT NOT NULL, `repliesPolicy` TEXT NOT NULL, `exclusive` INTEGER NOT NULL, PRIMARY KEY(`accountId`, `listId`), FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `ServerEntity` (`accountId` INTEGER NOT NULL, `serverKind` TEXT NOT NULL, `version` TEXT NOT NULL, `capabilities` TEXT NOT NULL, PRIMARY KEY(`accountId`), FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `ContentFiltersEntity` (`accountId` INTEGER NOT NULL, `version` TEXT NOT NULL, `contentFilters` TEXT NOT NULL, PRIMARY KEY(`accountId`), FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `AnnouncementEntity` (`accountId` INTEGER NOT NULL, `announcementId` TEXT NOT NULL, `announcement` TEXT NOT NULL, PRIMARY KEY(`accountId`), FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `_new_AccountEntity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `domain` TEXT NOT NULL, `accessToken` TEXT NOT NULL, `clientId` TEXT NOT NULL, `clientSecret` TEXT NOT NULL, `isActive` INTEGER NOT NULL, `accountId` TEXT NOT NULL, `username` TEXT NOT NULL, `displayName` TEXT NOT NULL, `profilePictureUrl` TEXT NOT NULL, `profileHeaderPictureUrl` TEXT NOT NULL DEFAULT '', `notificationsEnabled` INTEGER NOT NULL, `notificationsMentioned` INTEGER NOT NULL, `notificationsFollowed` INTEGER NOT NULL, `notificationsFollowRequested` INTEGER NOT NULL, `notificationsReblogged` INTEGER NOT NULL, `notificationsFavorited` INTEGER NOT NULL, `notificationsPolls` INTEGER NOT NULL, `notificationsSubscriptions` INTEGER NOT NULL, `notificationsSignUps` INTEGER NOT NULL, `notificationsUpdates` INTEGER NOT NULL, `notificationsReports` INTEGER NOT NULL, `notificationsSeveredRelationships` INTEGER NOT NULL DEFAULT true, `notificationSound` INTEGER NOT NULL, `notificationVibration` INTEGER NOT NULL, `notificationLight` INTEGER NOT NULL, `defaultPostPrivacy` INTEGER NOT NULL, `defaultMediaSensitivity` INTEGER NOT NULL, `defaultPostLanguage` TEXT NOT NULL, `alwaysShowSensitiveMedia` INTEGER NOT NULL, `alwaysOpenSpoiler` INTEGER NOT NULL, `mediaPreviewEnabled` INTEGER NOT NULL, `lastNotificationId` TEXT NOT NULL, `notificationMarkerId` TEXT NOT NULL DEFAULT '0', `emojis` TEXT NOT NULL, `tabPreferences` TEXT NOT NULL, `notificationsFilter` TEXT NOT NULL, `oauthScopes` TEXT NOT NULL, `unifiedPushUrl` TEXT NOT NULL, `pushPubKey` TEXT NOT NULL, `pushPrivKey` TEXT NOT NULL, `pushAuth` TEXT NOT NULL, `pushServerKey` TEXT NOT NULL, `lastVisibleHomeTimelineStatusId` TEXT, `locked` INTEGER NOT NULL DEFAULT 0)",
        )
        connection.execSQL(
            "INSERT INTO `_new_AccountEntity` (`id`,`domain`,`accessToken`,`clientId`,`clientSecret`,`isActive`,`accountId`,`username`,`displayName`,`profilePictureUrl`,`notificationsEnabled`,`notificationsMentioned`,`notificationsFollowed`,`notificationsFollowRequested`,`notificationsReblogged`,`notificationsFavorited`,`notificationsPolls`,`notificationsSubscriptions`,`notificationsSignUps`,`notificationsUpdates`,`notificationsReports`,`notificationsSeveredRelationships`,`notificationSound`,`notificationVibration`,`notificationLight`,`defaultPostPrivacy`,`defaultMediaSensitivity`,`defaultPostLanguage`,`alwaysShowSensitiveMedia`,`alwaysOpenSpoiler`,`mediaPreviewEnabled`,`lastNotificationId`,`notificationMarkerId`,`emojis`,`tabPreferences`,`notificationsFilter`,`oauthScopes`,`unifiedPushUrl`,`pushPubKey`,`pushPrivKey`,`pushAuth`,`pushServerKey`,`lastVisibleHomeTimelineStatusId`,`locked`) SELECT `id`,`domain`,`accessToken`,`clientId`,`clientSecret`,`isActive`,`accountId`,`username`,`displayName`,`profilePictureUrl`,`notificationsEnabled`,`notificationsMentioned`,`notificationsFollowed`,`notificationsFollowRequested`,`notificationsReblogged`,`notificationsFavorited`,`notificationsPolls`,`notificationsSubscriptions`,`notificationsSignUps`,`notificationsUpdates`,`notificationsReports`,`notificationsSeveredRelationships`,`notificationSound`,`notificationVibration`,`notificationLight`,`defaultPostPrivacy`,`defaultMediaSensitivity`,`defaultPostLanguage`,`alwaysShowSensitiveMedia`,`alwaysOpenSpoiler`,`mediaPreviewEnabled`,`lastNotificationId`,`notificationMarkerId`,`emojis`,`tabPreferences`,`notificationsFilter`,`oauthScopes`,`unifiedPushUrl`,`pushPubKey`,`pushPrivKey`,`pushAuth`,`pushServerKey`,`lastVisibleHomeTimelineStatusId`,`locked` FROM `AccountEntity`",
        )
        connection.execSQL("DROP TABLE `AccountEntity`")
        connection.execSQL("ALTER TABLE `_new_AccountEntity` RENAME TO `AccountEntity`")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_AccountEntity_domain_accountId` ON `AccountEntity` (`domain`, `accountId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_InstanceInfoEntity` (`instance` TEXT NOT NULL, `maxPostCharacters` INTEGER, `maxPollOptions` INTEGER, `maxPollOptionLength` INTEGER, `minPollDuration` INTEGER, `maxPollDuration` INTEGER, `charactersReservedPerUrl` INTEGER, `version` TEXT, `videoSizeLimit` INTEGER, `imageSizeLimit` INTEGER, `imageMatrixLimit` INTEGER, `maxMediaAttachments` INTEGER, `maxFields` INTEGER, `maxFieldNameLength` INTEGER, `maxFieldValueLength` INTEGER, `enabledTranslation` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`instance`))")
        connection.execSQL("INSERT INTO `_new_InstanceInfoEntity` (`instance`,`maxPostCharacters`,`maxPollOptions`,`maxPollOptionLength`,`minPollDuration`,`maxPollDuration`,`charactersReservedPerUrl`,`version`,`videoSizeLimit`,`imageSizeLimit`,`imageMatrixLimit`,`maxMediaAttachments`,`maxFields`,`maxFieldNameLength`,`maxFieldValueLength`) SELECT `instance`,`maximumTootCharacters`,`maxPollOptions`,`maxPollOptionLength`,`minPollDuration`,`maxPollDuration`,`charactersReservedPerUrl`,`version`,`videoSizeLimit`,`imageSizeLimit`,`imageMatrixLimit`,`maxMediaAttachments`,`maxFields`,`maxFieldNameLength`,`maxFieldValueLength` FROM `InstanceEntity`")
        connection.execSQL("DROP TABLE `InstanceEntity`")
        connection.execSQL("ALTER TABLE `_new_InstanceInfoEntity` RENAME TO `InstanceInfoEntity`")

        // Populate the new tables with default data for existing accounts.
        //
        // Sets up:
        //
        // - InstanceInfoEntity
        // - ServerEntity
        // - ContentFiltersEntity
        connection.prepare("SELECT id, domain FROM AccountEntity").use { stmt ->
            with(stmt) {
                while (step()) {
                    val accountId = getLong(0)
                    val domain = getText(1)

                    connection.prepare("INSERT OR IGNORE INTO InstanceInfoEntity(instance, enabledTranslation) VALUES(?, ?)").use { insert ->
                        insert.bindText(1, domain)
                        insert.bindBoolean(2, false)
                        insert.step()
                    }

                    connection.prepare("INSERT OR IGNORE INTO ServerEntity(accountId, serverKind, version, capabilities) VALUES (?, ?, ?, ?)").use { insert ->
                        insert.bindLong(1, accountId)
                        insert.bindText(2, "UNKNOWN")
                        insert.bindText(3, "0.0.1")
                        insert.bindText(4, "{}")
                        insert.step()
                    }

                    connection.prepare("INSERT OR IGNORE INTO ContentFiltersEntity(accountId, version, contentFilters) VALUES (?, ?, ?)").use { insert ->
                        insert.bindLong(1, accountId)
                        insert.bindText(2, ContentFilterVersion.V1.name)
                        insert.bindText(3, "[]")
                        insert.step()
                    }
                }
            }
        }
    }
}

/**
 * Clears references to deleted accounts.
 *
 * The migration from 10 -> 11 adds FK relationships to the AccountEntity table. Because of
 * earlier bugs the child tables in those relationships may contain orphaned rows that
 * reference accounts that have been logged out and deleted from AccountEntity. Trying to
 * create those FK relationships will fail because of that.
 *
 * Remove any rows from those tables that reference an ID that is not in AccountEntity. This
 * won't delete any live user data because it was supposed to be deleted when the user
 * logged out.
 */
val MIGRATE_10_11 = object : Migration(10, 11) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // Delete the data that would break the FK relationship.
        connection.execSQL("DELETE FROM DraftEntity WHERE accountId NOT IN (SELECT id FROM AccountEntity)")
        connection.execSQL("DELETE FROM TimelineAccountEntity WHERE timelineUserId NOT IN (SELECT id FROM AccountEntity)")
        connection.execSQL("DELETE FROM ConversationEntity WHERE accountId NOT IN (SELECT id FROM AccountEntity)")
        connection.execSQL("DELETE FROM RemoteKeyEntity WHERE accountId NOT IN (SELECT id FROM AccountEntity)")
        connection.execSQL("DELETE FROM StatusViewDataEntity WHERE timelineUserId NOT IN (SELECT id FROM AccountEntity)")
        connection.execSQL("DELETE FROM FollowingAccountEntity WHERE pachliAccountId NOT IN (SELECT id FROM AccountEntity)")

        // Create tables with the new relationships and copy data over.
        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_DraftEntity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `accountId` INTEGER NOT NULL, `inReplyToId` TEXT, `content` TEXT, `contentWarning` TEXT, `sensitive` INTEGER NOT NULL, `visibility` INTEGER NOT NULL, `attachments` TEXT NOT NULL, `poll` TEXT, `failedToSend` INTEGER NOT NULL, `failedToSendNew` INTEGER NOT NULL, `scheduledAt` INTEGER, `language` TEXT, `statusId` TEXT, FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("INSERT INTO `_new_DraftEntity` (`id`,`accountId`,`inReplyToId`,`content`,`contentWarning`,`sensitive`,`visibility`,`attachments`,`poll`,`failedToSend`,`failedToSendNew`,`scheduledAt`,`language`,`statusId`) SELECT `id`,`accountId`,`inReplyToId`,`content`,`contentWarning`,`sensitive`,`visibility`,`attachments`,`poll`,`failedToSend`,`failedToSendNew`,`scheduledAt`,`language`,`statusId` FROM `DraftEntity`")
        connection.execSQL("DROP TABLE `DraftEntity`")
        connection.execSQL("ALTER TABLE `_new_DraftEntity` RENAME TO `DraftEntity`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_DraftEntity_accountId` ON `DraftEntity` (`accountId`)")

        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_TimelineAccountEntity` (`serverId` TEXT NOT NULL, `timelineUserId` INTEGER NOT NULL, `localUsername` TEXT NOT NULL, `username` TEXT NOT NULL, `displayName` TEXT NOT NULL, `url` TEXT NOT NULL, `avatar` TEXT NOT NULL, `emojis` TEXT NOT NULL, `bot` INTEGER NOT NULL, `createdAt` INTEGER, PRIMARY KEY(`serverId`, `timelineUserId`), FOREIGN KEY(`timelineUserId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("INSERT INTO `_new_TimelineAccountEntity` (`serverId`,`timelineUserId`,`localUsername`,`username`,`displayName`,`url`,`avatar`,`emojis`,`bot`,`createdAt`) SELECT `serverId`,`timelineUserId`,`localUsername`,`username`,`displayName`,`url`,`avatar`,`emojis`,`bot`,`createdAt` FROM `TimelineAccountEntity`")
        connection.execSQL("DROP TABLE `TimelineAccountEntity`")
        connection.execSQL("ALTER TABLE `_new_TimelineAccountEntity` RENAME TO `TimelineAccountEntity`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_TimelineAccountEntity_timelineUserId` ON `TimelineAccountEntity` (`timelineUserId`)")

        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `_new_ConversationEntity` (`accountId` INTEGER NOT NULL, `id` TEXT NOT NULL, `order` INTEGER NOT NULL, `accounts` TEXT NOT NULL, `unread` INTEGER NOT NULL, `s_id` TEXT NOT NULL, `s_url` TEXT, `s_inReplyToId` TEXT, `s_inReplyToAccountId` TEXT, `s_account` TEXT NOT NULL, `s_content` TEXT NOT NULL, `s_createdAt` INTEGER NOT NULL, `s_editedAt` INTEGER, `s_emojis` TEXT NOT NULL, `s_favouritesCount` INTEGER NOT NULL, `s_repliesCount` INTEGER NOT NULL, `s_favourited` INTEGER NOT NULL, `s_bookmarked` INTEGER NOT NULL, `s_sensitive` INTEGER NOT NULL, `s_spoilerText` TEXT NOT NULL, `s_attachments` TEXT NOT NULL, `s_mentions` TEXT NOT NULL, `s_tags` TEXT, `s_showingHiddenContent` INTEGER NOT NULL, `s_expanded` INTEGER NOT NULL, `s_collapsed` INTEGER NOT NULL, `s_muted` INTEGER NOT NULL, `s_poll` TEXT, `s_language` TEXT, PRIMARY KEY(`id`, `accountId`), FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)",
        )
        connection.execSQL("INSERT INTO `_new_ConversationEntity` (`accountId`,`id`,`order`,`accounts`,`unread`,`s_id`,`s_url`,`s_inReplyToId`,`s_inReplyToAccountId`,`s_account`,`s_content`,`s_createdAt`,`s_editedAt`,`s_emojis`,`s_favouritesCount`,`s_repliesCount`,`s_favourited`,`s_bookmarked`,`s_sensitive`,`s_spoilerText`,`s_attachments`,`s_mentions`,`s_tags`,`s_showingHiddenContent`,`s_expanded`,`s_collapsed`,`s_muted`,`s_poll`,`s_language`) SELECT `accountId`,`id`,`order`,`accounts`,`unread`,`s_id`,`s_url`,`s_inReplyToId`,`s_inReplyToAccountId`,`s_account`,`s_content`,`s_createdAt`,`s_editedAt`,`s_emojis`,`s_favouritesCount`,`s_repliesCount`,`s_favourited`,`s_bookmarked`,`s_sensitive`,`s_spoilerText`,`s_attachments`,`s_mentions`,`s_tags`,`s_showingHiddenContent`,`s_expanded`,`s_collapsed`,`s_muted`,`s_poll`,`s_language` FROM `ConversationEntity`")
        connection.execSQL("DROP TABLE `ConversationEntity`")
        connection.execSQL("ALTER TABLE `_new_ConversationEntity` RENAME TO `ConversationEntity`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_ConversationEntity_accountId` ON `ConversationEntity` (`accountId`)")

        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_RemoteKeyEntity` (`accountId` INTEGER NOT NULL, `timelineId` TEXT NOT NULL, `kind` TEXT NOT NULL, `key` TEXT, PRIMARY KEY(`accountId`, `timelineId`, `kind`), FOREIGN KEY(`accountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("INSERT INTO `_new_RemoteKeyEntity` (`accountId`,`timelineId`,`kind`,`key`) SELECT `accountId`,`timelineId`,`kind`,`key` FROM `RemoteKeyEntity`")
        connection.execSQL("DROP TABLE `RemoteKeyEntity`")
        connection.execSQL("ALTER TABLE `_new_RemoteKeyEntity` RENAME TO `RemoteKeyEntity`")

        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_StatusViewDataEntity` (`serverId` TEXT NOT NULL, `timelineUserId` INTEGER NOT NULL, `expanded` INTEGER NOT NULL, `contentShowing` INTEGER NOT NULL, `contentCollapsed` INTEGER NOT NULL, `translationState` TEXT NOT NULL DEFAULT 'SHOW_ORIGINAL', PRIMARY KEY(`serverId`, `timelineUserId`), FOREIGN KEY(`timelineUserId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("INSERT INTO `_new_StatusViewDataEntity` (`serverId`,`timelineUserId`,`expanded`,`contentShowing`,`contentCollapsed`,`translationState`) SELECT `serverId`,`timelineUserId`,`expanded`,`contentShowing`,`contentCollapsed`,`translationState` FROM `StatusViewDataEntity`")
        connection.execSQL("DROP TABLE `StatusViewDataEntity`")
        connection.execSQL("ALTER TABLE `_new_StatusViewDataEntity` RENAME TO `StatusViewDataEntity`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_StatusViewDataEntity_timelineUserId` ON `StatusViewDataEntity` (`timelineUserId`)")

        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_FollowingAccountEntity` (`pachliAccountId` INTEGER NOT NULL, `serverId` TEXT NOT NULL, PRIMARY KEY(`pachliAccountId`, `serverId`), FOREIGN KEY(`pachliAccountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("INSERT INTO `_new_FollowingAccountEntity` (`pachliAccountId`,`serverId`) SELECT `pachliAccountId`,`serverId` FROM `FollowingAccountEntity`")
        connection.execSQL("DROP TABLE `FollowingAccountEntity`")
        connection.execSQL("ALTER TABLE `_new_FollowingAccountEntity` RENAME TO `FollowingAccountEntity`")
    }
}

/**
 * Adds the FK constraint between NotificationEntity and TimelineAccountEntity.
 *
 * The relevant TimelineAccountEntity rows may not exist in the database, so
 * recreate NotificationEntity with the new constraint but do not migrate the
 * data. It's a cache, so the app will refetch notifications on launch.
 */
val MIGRATE_12_13 = object : Migration(12, 13) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_NotificationEntity` (`pachliAccountId` INTEGER NOT NULL, `serverId` TEXT NOT NULL, `type` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `accountServerId` TEXT NOT NULL, `statusServerId` TEXT, PRIMARY KEY(`pachliAccountId`, `serverId`), FOREIGN KEY(`pachliAccountId`) REFERENCES `AccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED, FOREIGN KEY(`accountServerId`, `pachliAccountId`) REFERENCES `TimelineAccountEntity`(`serverId`, `timelineUserId`) ON UPDATE NO ACTION ON DELETE NO ACTION DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("DROP TABLE `NotificationEntity`")
        connection.execSQL("ALTER TABLE `_new_NotificationEntity` RENAME TO `NotificationEntity`")
    }
}

/**
 * Removes any StatusEntity that reference a non-existent [PachliAccountEntity.pachliAccountId] in
 * [StatusEntity.timelineUserId].
 *
 * Version 20 introduces that as an FK constraint, this ensures that any statuses
 * in the cache that break that constraint are removed.
 */
val MIGRATE_18_19 = object : Migration(18, 19) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
DELETE
FROM StatusEntity
WHERE timelineUserId NOT IN (SELECT id FROM AccountEntity)
            """.trimIndent(),
        )
    }
}

/**
 * Removes nullability from some fields in InstanceInfoEntity. This is a cache,
 * so don't copy existing data (which may be null instead of containing defaults),
 * as the data will be refreshed when the user logs in.
 */
val MIGRATE_22_23 = object : Migration(22, 23) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_InstanceInfoEntity` (`instance` TEXT NOT NULL, `maxPostCharacters` INTEGER NOT NULL, `maxPollOptions` INTEGER NOT NULL, `maxPollOptionLength` INTEGER NOT NULL, `minPollDuration` INTEGER NOT NULL, `maxPollDuration` INTEGER NOT NULL, `charactersReservedPerUrl` INTEGER NOT NULL, `version` TEXT NOT NULL, `videoSizeLimit` INTEGER NOT NULL, `imageSizeLimit` INTEGER NOT NULL, `imageMatrixLimit` INTEGER NOT NULL, `maxMediaAttachments` INTEGER NOT NULL, `maxFields` INTEGER NOT NULL, `maxFieldNameLength` INTEGER, `maxFieldValueLength` INTEGER, `enabledTranslation` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`instance`))")
        connection.execSQL("DROP TABLE `InstanceInfoEntity`")
        connection.execSQL("ALTER TABLE `_new_InstanceInfoEntity` RENAME TO `InstanceInfoEntity`")
    }
}

/**
 * Ensures the `StatusEntity.filtered` property is non-NULL by setting it to
 * `[]` (JSON representation of an empty list) if it is currently NULL.
 */
val MIGRATE_45_46 = object : Migration(45, 46) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // Update StatusEntity.filtered
        connection.execSQL("UPDATE StatusEntity SET filtered = '[]' WHERE filtered IS NULL")

        // This is copied from the auto migration.
        connection.execSQL("DROP VIEW TimelineStatusWithAccount")
        connection.execSQL("DROP VIEW ReferencedStatusId")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `_new_StatusEntity` (`serverId` TEXT NOT NULL, `url` TEXT, `pachliAccountId` INTEGER NOT NULL, `authorServerId` TEXT NOT NULL, `inReplyToId` TEXT, `inReplyToAccountId` TEXT, `content` TEXT, `createdAt` INTEGER NOT NULL, `editedAt` INTEGER, `emojis` TEXT NOT NULL, `reblogsCount` INTEGER NOT NULL, `favouritesCount` INTEGER NOT NULL, `repliesCount` INTEGER NOT NULL, `quotesCount` INTEGER NOT NULL DEFAULT 0, `reblogged` INTEGER NOT NULL, `bookmarked` INTEGER NOT NULL, `favourited` INTEGER NOT NULL, `sensitive` INTEGER NOT NULL, `spoilerText` TEXT NOT NULL, `visibility` INTEGER NOT NULL, `attachments` TEXT, `mentions` TEXT, `tags` TEXT NOT NULL, `application` TEXT, `reblogServerId` TEXT, `reblogAccountId` TEXT, `poll` TEXT, `muted` INTEGER NOT NULL, `pinned` INTEGER NOT NULL, `card` TEXT, `quoteState` TEXT, `quoteServerId` TEXT, `quoteApproval` TEXT NOT NULL DEFAULT '{\"automatic\":[], \"manual\":[], \"currentUser\":\"UNKNOWN\"}', `language` TEXT, `filtered` TEXT NOT NULL, PRIMARY KEY(`serverId`, `pachliAccountId`), FOREIGN KEY(`pachliAccountId`) REFERENCES `PachliAccountEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE DEFERRABLE INITIALLY DEFERRED, FOREIGN KEY(`authorServerId`, `pachliAccountId`) REFERENCES `TimelineAccountEntity`(`serverId`, `pachliAccountId`) ON UPDATE NO ACTION ON DELETE NO ACTION DEFERRABLE INITIALLY DEFERRED)")
        connection.execSQL("INSERT INTO `_new_StatusEntity` (`serverId`,`url`,`pachliAccountId`,`authorServerId`,`inReplyToId`,`inReplyToAccountId`,`content`,`createdAt`,`editedAt`,`emojis`,`reblogsCount`,`favouritesCount`,`repliesCount`,`quotesCount`,`reblogged`,`bookmarked`,`favourited`,`sensitive`,`spoilerText`,`visibility`,`attachments`,`mentions`,`tags`,`application`,`reblogServerId`,`reblogAccountId`,`poll`,`muted`,`pinned`,`card`,`quoteState`,`quoteServerId`,`quoteApproval`,`language`,`filtered`) SELECT `serverId`,`url`,`pachliAccountId`,`authorServerId`,`inReplyToId`,`inReplyToAccountId`,`content`,`createdAt`,`editedAt`,`emojis`,`reblogsCount`,`favouritesCount`,`repliesCount`,`quotesCount`,`reblogged`,`bookmarked`,`favourited`,`sensitive`,`spoilerText`,`visibility`,`attachments`,`mentions`,`tags`,`application`,`reblogServerId`,`reblogAccountId`,`poll`,`muted`,`pinned`,`card`,`quoteState`,`quoteServerId`,`quoteApproval`,`language`,`filtered` FROM `StatusEntity`")
        connection.execSQL("DROP TABLE `StatusEntity`")
        connection.execSQL("ALTER TABLE `_new_StatusEntity` RENAME TO `StatusEntity`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_StatusEntity_authorServerId_pachliAccountId` ON `StatusEntity` (`authorServerId`, `pachliAccountId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_StatusEntity_pachliAccountId` ON `StatusEntity` (`pachliAccountId`)")
        connection.execSQL(
            """
        |CREATE VIEW `TimelineStatusWithAccount` AS SELECT
        |    s.serverId,
        |    s.url,
        |    s.pachliAccountId,
        |    s.authorServerId,
        |    s.inReplyToId,
        |    s.inReplyToAccountId,
        |    s.createdAt,
        |    s.editedAt,
        |    s.emojis,
        |    s.reblogsCount,
        |    s.favouritesCount,
        |    s.repliesCount,
        |    s.quotesCount,
        |    s.reblogged,
        |    s.favourited,
        |    s.bookmarked,
        |    s.sensitive,
        |    s.spoilerText,
        |    s.visibility,
        |    s.mentions,
        |    s.tags,
        |    s.application,
        |    s.reblogServerId,
        |    s.reblogAccountId,
        |    s.content,
        |    s.attachments,
        |    s.poll,
        |    s.card,
        |    s.muted,
        |    s.pinned,
        |    s.language,
        |    s.filtered,
        |    s.quoteState,
        |    s.quoteServerId,
        |    s.quoteApproval,
        |    a.serverId AS 'a_serverId',
        |    a.pachliAccountId AS 'a_pachliAccountId',
        |    a.localUsername AS 'a_localUsername',
        |    a.username AS 'a_username',
        |    a.displayName AS 'a_displayName',
        |    a.url AS 'a_url',
        |    a.avatar AS 'a_avatar',
        |    a.emojis AS 'a_emojis',
        |    a.bot AS 'a_bot',
        |    a.createdAt AS 'a_createdAt',
        |    a.limited AS 'a_limited',
        |    a.roles AS 'a_roles',
        |    a.pronouns AS 'a_pronouns',
        |    rb.serverId AS 'rb_serverId',
        |    rb.pachliAccountId AS 'rb_pachliAccountId',
        |    rb.localUsername AS 'rb_localUsername',
        |    rb.username AS 'rb_username',
        |    rb.displayName AS 'rb_displayName',
        |    rb.url AS 'rb_url',
        |    rb.avatar AS 'rb_avatar',
        |    rb.emojis AS 'rb_emojis',
        |    rb.bot AS 'rb_bot',
        |    rb.createdAt AS 'rb_createdAt',
        |    rb.limited AS 'rb_limited',
        |    rb.roles AS 'rb_roles',
        |    rb.pronouns AS 'rb_pronouns',
        |    svd.serverId AS 'svd_serverId',
        |    svd.pachliAccountId AS 'svd_pachliAccountId',
        |    svd.expanded AS 'svd_expanded',
        |    svd.contentCollapsed AS 'svd_contentCollapsed',
        |    svd.translationState AS 'svd_translationState',
        |    svd.attachmentDisplayAction AS 'svd_attachmentDisplayAction',
        |    tr.serverId AS 't_serverId',
        |    tr.pachliAccountId AS 't_pachliAccountId',
        |    tr.content AS 't_content',
        |    tr.spoilerText AS 't_spoilerText',
        |    tr.poll AS 't_poll',
        |    tr.attachments AS 't_attachments',
        |    tr.provider AS 't_provider',
        |    reply.serverId AS 'reply_serverId',
        |    reply.pachliAccountId AS 'reply_pachliAccountId',
        |    reply.localUsername AS 'reply_localUsername',
        |    reply.username AS 'reply_username',
        |    reply.displayName AS 'reply_displayName',
        |    reply.url AS 'reply_url',
        |    reply.avatar AS 'reply_avatar',
        |    reply.emojis AS 'reply_emojis',
        |    reply.bot AS 'reply_bot',
        |    reply.createdAt AS 'reply_createdAt',
        |    reply.limited AS 'reply_limited',
        |    reply.roles AS 'reply_roles',
        |    reply.pronouns AS 'reply_pronouns'
        |FROM StatusEntity AS s
        |LEFT JOIN TimelineAccountEntity AS a ON (s.pachliAccountId = a.pachliAccountId AND s.authorServerId = a.serverId)
        |LEFT JOIN TimelineAccountEntity AS rb ON (s.pachliAccountId = rb.pachliAccountId AND s.reblogAccountId = rb.serverId)
        |LEFT JOIN
        |    StatusViewDataEntity AS svd
        |    ON (s.pachliAccountId = svd.pachliAccountId AND (s.serverId = svd.serverId OR s.reblogServerId = svd.serverId))
        |LEFT JOIN
        |    TranslatedStatusEntity AS tr
        |    ON (s.pachliAccountId = tr.pachliAccountId AND (s.serverId = tr.serverId OR s.reblogServerId = tr.serverId))
        |LEFT JOIN TimelineAccountEntity AS reply ON (s.pachliAccountId = reply.pachliAccountId AND s.inReplyToAccountId = reply.serverId)
            """.trimMargin(),
        )
        connection.execSQL(
            """
        |CREATE VIEW `ReferencedStatusId` AS WITH RECURSIVE
        |-- CTEs to normalise the column names and restrict to just rows with
        |-- non-null references to status IDs, for use in the refId CTE.
        |timelineStatusId(pachliAccountId, statusId) AS (
        |    SELECT
        |        pachliAccountId,
        |        statusId
        |    FROM TimelineStatusEntity
        |),
        |
        |notificationStatusId(pachliAccountId, statusId) AS (
        |    SELECT
        |        pachliAccountId,
        |        statusServerId AS statusId
        |    FROM NotificationEntity
        |    WHERE statusServerId IS NOT NULL
        |),
        |
        |conversationStatusId(pachliAccountId, statusId) AS (
        |    SELECT
        |        pachliAccountId,
        |        lastStatusServerId AS statusId
        |    FROM ConversationEntity
        |    WHERE lastStatusServerId IS NOT NULL
        |),
        |
        |draftStatusId(pachliAccountId, statusId) AS (
        |    SELECT
        |        pachliAccountId AS pachliAccountId,
        |        inReplyToId AS statusId
        |    FROM DraftEntity
        |    WHERE inReplyToId IS NOT NULL
        |),
        |
        |--
        |-- refId is a table of all referenced statusIds. A statusId is referenced
        |-- if it is either (a) directly referenced by one of the CTEs above, or
        |-- (b) referenced by a reply, reblog, or quote in any of the statuses
        |-- from "a".
        |--
        |refId(pachliAccountId, statusId) AS (
        |    --
        |    -- Find all the "root" statusId. These are the IDs that
        |    -- are referenced by tables containing "live" data.
        |    --
        |    SELECT
        |        pachliAccountId,
        |        statusId
        |    FROM timelineStatusId
        |    UNION
        |    SELECT
        |        pachliAccountId,
        |        statusId
        |    FROM notificationStatusId
        |    UNION
        |    SELECT
        |        pachliAccountId,
        |        statusId
        |    FROM conversationStatusId
        |    UNION
        |    SELECT
        |        pachliAccountId,
        |        statusId
        |    FROM draftStatusId
        |
        |    -- Recursively chase down all the references to replies, reblogs, and
        |    -- quotes, emitting the `inReblogId`, `inReplyToId`, or `quoteServerId`
        |    -- columns renamed to `statusId` as extra rows.
        |    UNION
        |    SELECT
        |        s.pachliAccountId AS pachliAccountId,
        |        s.reblogServerId AS statusId
        |    FROM StatusEntity AS s, refId AS r
        |    WHERE
        |        s.reblogServerId IS NOT NULL
        |        AND s.pachliAccountId = r.pachliAccountId
        |        AND s.serverId = r.statusID
        |
        |    UNION
        |    SELECT
        |        s.pachliAccountId AS pachliAccountId,
        |        s.inReplyToId AS statusId
        |    FROM StatusEntity AS s, refId AS r
        |    WHERE
        |        s.inReplyToId IS NOT NULL
        |        AND s.pachliAccountId = r.pachliAccountId
        |        AND s.serverId = r.statusID
        |
        |    UNION
        |    SELECT
        |        s.pachliAccountId AS pachliAccountId,
        |        s.quoteServerId AS statusId
        |    FROM StatusEntity AS s, refId AS r
        |    WHERE
        |        s.quoteServerId IS NOT NULL
        |        AND s.pachliAccountId = r.pachliAccountId
        |        AND s.serverId = r.statusID
        |)
        |
        |SELECT
        |    pachliAccountId,
        |    statusId
        |FROM refId
            """.trimMargin(),
        )
    }
}
