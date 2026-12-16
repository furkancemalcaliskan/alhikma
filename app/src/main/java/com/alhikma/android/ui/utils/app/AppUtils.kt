package com.alhikma.android.ui.utils.app

import com.alhikma.android.ui.utils.createPath

object AppUtils {
    @JvmField
    val BASE_APP_DOWNLOADED_SAVED_DATA_DIR: String = createPath(
        "saved_data"
    )
}
