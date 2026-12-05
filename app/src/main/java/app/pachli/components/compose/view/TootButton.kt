/* Copyright 2018 Conny Duck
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

package app.pachli.components.compose.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import app.pachli.R
import app.pachli.core.designsystem.R as DR
import app.pachli.core.model.Status
import app.pachli.core.ui.extensions.iconDrawable
import com.google.android.material.button.MaterialButton

class TootButton
@JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : MaterialButton(context, attrs, defStyleAttr) {

    private val smallStyle: Boolean = context.resources.getBoolean(DR.bool.show_small_toot_button)

    init {
        if (smallStyle) {
            setIconResource(R.drawable.ic_send_24dp)
        } else {
            setText(R.string.action_send)
            iconGravity = ICON_GRAVITY_TEXT_START
        }
        val padding = resources.getDimensionPixelSize(DR.dimen.toot_button_horizontal_padding)
        setPadding(padding, 0, padding, 0)
    }

    /** Last visibility set; named to keep it apart from [View.getVisibility]. */
    private var statusVisibility = Status.Visibility.UNKNOWN

    /** True if the post will be scheduled instead of sent now. */
    private var scheduled = false

    fun setStatusVisibility(view: View, visibility: Status.Visibility) {
        statusVisibility = visibility
        if (!smallStyle) icon = visibility.iconDrawable(view)
        updateText()
    }

    /**
     * Sets whether the post is scheduled. A scheduled post shows "Schedule" instead of "Toot",
     * otherwise the only hint was the colour of the schedule icon.
     */
    fun setScheduled(scheduled: Boolean) {
        this.scheduled = scheduled
        updateText()
    }

    private fun updateText() {
        if (!smallStyle) {
            when {
                statusVisibility == Status.Visibility.UNKNOWN -> { /* do nothing */ }
                scheduled -> setText(R.string.action_send_scheduled)
                statusVisibility == Status.Visibility.PUBLIC -> setText(R.string.action_send_public)
                else -> setText(R.string.action_send)
            }
        }

        if (scheduled) {
            contentDescription = context.getString(R.string.action_schedule_post)
            return
        }

        when (statusVisibility) {
            Status.Visibility.UNKNOWN -> null
            Status.Visibility.PUBLIC -> R.string.action_send_public_content_description
            Status.Visibility.UNLISTED -> R.string.action_send_unlisted_content_description
            Status.Visibility.PRIVATE -> R.string.action_send_private_content_description
            Status.Visibility.DIRECT -> R.string.action_send_direct_content_description
        }?.let { contentDescription = context.getString(it) }
    }
}
