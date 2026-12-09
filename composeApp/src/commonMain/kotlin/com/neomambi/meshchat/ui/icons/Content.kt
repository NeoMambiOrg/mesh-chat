// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.

private var _news: ImageVector? = null
val NmIcons.News: ImageVector
    get() = _news ?: nmIcon("News",
        "M5 3 H21 V19 Q21 21 19 21 H5 Q3 21 3 19 V8 H5 Z M5 8 V19 M9 7 H17 M9 11 H17 M9 15 H11 M15 15 H17"
    ).also { _news = it }

private var _file: ImageVector? = null
val NmIcons.File: ImageVector
    get() = _file ?: nmIcon("File",
        "M14 2 H5 Q3 2 3 4 V20 Q3 22 5 22 H19 Q21 22 21 20 V9 Z M14 2 V9 H21 M7 13 H17 M7 17 H14"
    ).also { _file = it }

private var _pdf: ImageVector? = null
val NmIcons.Pdf: ImageVector
    get() = _pdf ?: nmIcon("Pdf",
        "M14 2 H5 Q3 2 3 4 V20 Q3 22 5 22 H19 Q21 22 21 20 V9 Z M14 2 V9 H21 M7 17 L11 11 13 18 17 15"
    ).also { _pdf = it }

private var _folder: ImageVector? = null
val NmIcons.Folder: ImageVector
    get() = _folder ?: nmIcon("Folder",
        "M3 7 V4 H9 L12 7 H21 V20 H3 Z"
    ).also { _folder = it }

private var _image: ImageVector? = null
val NmIcons.Image: ImageVector
    get() = _image ?: nmIcon("Image",
        "M3 3 H21 V21 H3 Z M10 8 a2 2 0 1 1 -4 0 a2 2 0 1 1 4 0 M21 15 L16 10 5 21"
    ).also { _image = it }

private var _layers: ImageVector? = null
val NmIcons.Layers: ImageVector
    get() = _layers ?: nmIcon("Layers",
        "M12 2 L22 7 12 12 2 7 Z M2 12 L12 17 22 12 M2 17 L12 22 22 17"
    ).also { _layers = it }

private var _feed: ImageVector? = null
val NmIcons.Feed: ImageVector
    get() = _feed ?: nmIcon("Feed",
        "M8 3 H21 V16 H8 Z M4 7 V20 H17 M11 7 H18 M11 11 H16"
    ).also { _feed = it }

private var _list: ImageVector? = null
val NmIcons.List: ImageVector
    get() = _list ?: nmIcon("List",
        "M8 5 H21 M8 12 H21 M8 19 H21 M3 5 H3.01 M3 12 H3.01 M3 19 H3.01"
    ).also { _list = it }

private var _numberedList: ImageVector? = null
val NmIcons.NumberedList: ImageVector
    get() = _numberedList ?: nmIcon("NumberedList",
        "M10 5 H21 M10 12 H21 M10 19 H21 M3 3 H4 V7 M3 10 Q6 9 5 12 L3 14 H6 M3 17 H6 L4 19 Q7 19 5 22 H3"
    ).also { _numberedList = it }

private var _tag: ImageVector? = null
val NmIcons.Tag: ImageVector
    get() = _tag ?: nmIcon("Tag",
        "M3 3 H12 L22 13 13 22 3 12 Z M8.5 7.5 a1 1 0 1 1 -2 0 a1 1 0 1 1 2 0"
    ).also { _tag = it }

private var _categories: ImageVector? = null
val NmIcons.Categories: ImageVector
    get() = _categories ?: nmIcon("Categories",
        "M3 3 H9 V9 H3 Z M15 3 H21 V9 H15 Z M3 15 H9 V21 H3 Z M21 18 a3 3 0 1 1 -6 0 a3 3 0 1 1 6 0"
    ).also { _categories = it }

private var _bookmark: ImageVector? = null
val NmIcons.Bookmark: ImageVector
    get() = _bookmark ?: nmIcon("Bookmark",
        "M5 3 H19 V21 L12 17 5 21 Z"
    ).also { _bookmark = it }

private var _heart: ImageVector? = null
val NmIcons.Heart: ImageVector
    get() = _heart ?: nmIcon("Heart",
        "M20.8 4.6 A5.5 5.5 0 0 0 12 6 A5.5 5.5 0 0 0 3.2 4.6 Q0 8 3.5 12 L12 21 20.5 12 Q24 8 20.8 4.6 Z"
    ).also { _heart = it }

private var _star: ImageVector? = null
val NmIcons.Star: ImageVector
    get() = _star ?: nmIcon("Star",
        "M12 3 L14.8 8.7 21 9.6 16.5 14 17.6 20.2 12 17.3 6.4 20.2 7.5 14 3 9.6 9.2 8.7 Z"
    ).also { _star = it }

private var _calendar: ImageVector? = null
val NmIcons.Calendar: ImageVector
    get() = _calendar ?: nmIcon("Calendar",
        "M3 5 H21 V21 H3 Z M16 3 V7 M8 3 V7 M3 11 H21"
    ).also { _calendar = it }

private var _calendarCheck: ImageVector? = null
val NmIcons.CalendarCheck: ImageVector
    get() = _calendarCheck ?: nmIcon("CalendarCheck",
        "M3 5 H21 V21 H3 Z M16 3 V7 M8 3 V7 M3 11 H21 M8 16 L11 19 17 14"
    ).also { _calendarCheck = it }

private var _code: ImageVector? = null
val NmIcons.Code: ImageVector
    get() = _code ?: nmIcon("Code",
        "M8 6 L2 12 8 18 M16 6 L22 12 16 18"
    ).also { _code = it }

private var _translate: ImageVector? = null
val NmIcons.Translate: ImageVector
    get() = _translate ?: nmIcon("Translate",
        "M3 5 H15 M9 2 V5 M12 5 Q11 13 3 17 M5 8 Q8 13 13 15 M14 21 L18 11 22 21 M16 17 H20"
    ).also { _translate = it }

private var _heartActive: ImageVector? = null
val NmIcons.HeartActive: ImageVector
    get() = _heartActive ?: nmIcon("HeartActive",
        "M20.8 4.6 A5.5 5.5 0 0 0 12 6 A5.5 5.5 0 0 0 3.2 4.6 Q0 8 3.5 12 L12 21 20.5 12 Q24 8 20.8 4.6 Z", active = true
    ).also { _heartActive = it }

private var _starActive: ImageVector? = null
val NmIcons.StarActive: ImageVector
    get() = _starActive ?: nmIcon("StarActive",
        "M12 3 L14.8 8.7 21 9.6 16.5 14 17.6 20.2 12 17.3 6.4 20.2 7.5 14 3 9.6 9.2 8.7 Z", active = true
    ).also { _starActive = it }

private var _bookmarkActive: ImageVector? = null
val NmIcons.BookmarkActive: ImageVector
    get() = _bookmarkActive ?: nmIcon("BookmarkActive",
        "M5 3 H19 V21 L12 17 5 21 Z", active = true
    ).also { _bookmarkActive = it }
