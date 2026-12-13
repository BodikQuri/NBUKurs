package ua.bodikquri.kurs.core.designsystem.icon

import androidx.annotation.DrawableRes
import ua.bodikquri.kurs.core.designsystem.R

/**
 * App icons as vector drawables. Kept local instead of depending on the
 * (large, no longer bundled with Material 3) material-icons artifacts.
 */
object KursIcons {
    /** Auto-mirrored for RTL layouts. */
    @DrawableRes val ArrowBack: Int = R.drawable.ic_arrow_back
    /** Auto-mirrored for RTL layouts. */
    @DrawableRes val Checklist: Int = R.drawable.ic_checklist
    @DrawableRes val Settings: Int = R.drawable.ic_settings
    @DrawableRes val Star: Int = R.drawable.ic_star
    @DrawableRes val StarOutline: Int = R.drawable.ic_star_outline
}
