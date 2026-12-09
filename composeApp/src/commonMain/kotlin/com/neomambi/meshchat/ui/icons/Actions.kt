// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2024-2026 Neo Mambi, LLC

package com.neomambi.meshchat.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector

// Geometry adapted from Lucide (ISC) and Feather (MIT); see LICENSE.txt in this package.

private var _close: ImageVector? = null
val NmIcons.Close: ImageVector
    get() = _close ?: nmIcon("Close",
        "M6 6 L18 18 M6 18 L18 6"
    ).also { _close = it }

private var _add: ImageVector? = null
val NmIcons.Add: ImageVector
    get() = _add ?: nmIcon("Add",
        "M12 5 V19 M5 12 H19"
    ).also { _add = it }

private var _search: ImageVector? = null
val NmIcons.Search: ImageVector
    get() = _search ?: nmIcon("Search",
        "M18.0 10.5 a7.5 7.5 0 1 1 -15.0 0 a7.5 7.5 0 1 1 15.0 0 M16 16 L21 21"
    ).also { _search = it }

private var _searchOff: ImageVector? = null
val NmIcons.SearchOff: ImageVector
    get() = _searchOff ?: nmIcon("SearchOff",
        "M18.0 10.5 a7.5 7.5 0 1 1 -15.0 0 a7.5 7.5 0 1 1 15.0 0 M16 16 L21 21 M8 8 L13 13 M8 13 L13 8"
    ).also { _searchOff = it }

private var _check: ImageVector? = null
val NmIcons.Check: ImageVector
    get() = _check ?: nmIcon("Check",
        "M20 6 L9 17 4 12"
    ).also { _check = it }

private var _copy: ImageVector? = null
val NmIcons.Copy: ImageVector
    get() = _copy ?: nmIcon("Copy",
        "M9 9 H21 V21 H9 Z M5 15 H3 V3 H15 V5"
    ).also { _copy = it }

private var _edit: ImageVector? = null
val NmIcons.Edit: ImageVector
    get() = _edit ?: nmIcon("Edit",
        "M16 3 L21 8 9 20 3 21 4 15 Z M13 6 L18 11"
    ).also { _edit = it }

private var _draw: ImageVector? = null
val NmIcons.Draw: ImageVector
    get() = _draw ?: nmIcon("Draw",
        "M3 21 Q6 16 9 19 T15 19 M14 3 L20 9 10 19 4 20 5 14 Z"
    ).also { _draw = it }

private var _delete: ImageVector? = null
val NmIcons.Delete: ImageVector
    get() = _delete ?: nmIcon("Delete",
        "M3 6 H21 M9 6 V3 H15 V6 M5 6 L6 21 H18 L19 6 M10 10 V17 M14 10 V17"
    ).also { _delete = it }

private var _filter: ImageVector? = null
val NmIcons.Filter: ImageVector
    get() = _filter ?: nmIcon("Filter",
        "M3 4 H21 L14 12 V19 L10 21 V12 Z"
    ).also { _filter = it }

private var _filterList: ImageVector? = null
val NmIcons.FilterList: ImageVector
    get() = _filterList ?: nmIcon("FilterList",
        "M4 6 H20 M7 12 H17 M10 18 H14"
    ).also { _filterList = it }

private var _tune: ImageVector? = null
val NmIcons.Tune: ImageVector
    get() = _tune ?: nmIcon("Tune",
        "M4 6 H8 M12 6 H20 M4 12 H14 M18 12 H20 M4 18 H6 M10 18 H20 M8 3 V9 M16 9 V15 M8 15 V21"
    ).also { _tune = it }

private var _refresh: ImageVector? = null
val NmIcons.Refresh: ImageVector
    get() = _refresh ?: nmIcon("Refresh",
        "M20 7 A9 9 0 0 0 4 7 M20 3 V7 H16 M4 17 A9 9 0 0 0 20 17 M4 21 V17 H8"
    ).also { _refresh = it }

private var _selectAll: ImageVector? = null
val NmIcons.SelectAll: ImageVector
    get() = _selectAll ?: nmIcon("SelectAll",
        "M8 3 H4 Q3 3 3 4 V8 M16 3 H20 Q21 3 21 4 V8 M3 16 V20 Q3 21 4 21 H8 M16 21 H20 Q21 21 21 20 V16 M8 12 L11 15 16 9"
    ).also { _selectAll = it }

private var _share: ImageVector? = null
val NmIcons.Share: ImageVector
    get() = _share ?: nmIcon("Share",
        "M21 5 a3 3 0 1 1 -6 0 a3 3 0 1 1 6 0 M9 12 a3 3 0 1 1 -6 0 a3 3 0 1 1 6 0 M21 19 a3 3 0 1 1 -6 0 a3 3 0 1 1 6 0 M8.6 10.5 L15.4 6.5 M8.6 13.5 L15.4 17.5"
    ).also { _share = it }

private var _upload: ImageVector? = null
val NmIcons.Upload: ImageVector
    get() = _upload ?: nmIcon("Upload",
        "M7 16 H6 A4 4 0 0 1 5 8 A7 7 0 0 1 18 7 A4.5 4.5 0 0 1 18 16 H17 M12 21 V11 M8 15 L12 11 16 15"
    ).also { _upload = it }

private var _camera: ImageVector? = null
val NmIcons.Camera: ImageVector
    get() = _camera ?: nmIcon("Camera",
        "M14 4 H10 L8 7 H4 Q2 7 2 9 V19 Q2 21 4 21 H20 Q22 21 22 19 V9 Q22 7 20 7 H16 Z M16 13 a4 4 0 1 1 -8 0 a4 4 0 1 1 8 0"
    ).also { _camera = it }

private var _play: ImageVector? = null
val NmIcons.Play: ImageVector
    get() = _play ?: nmIcon("Play",
        "M7 3 L21 12 7 21 Z"
    ).also { _play = it }

private var _pause: ImageVector? = null
val NmIcons.Pause: ImageVector
    get() = _pause ?: nmIcon("Pause",
        "M7 4 V20 M17 4 V20"
    ).also { _pause = it }

private var _settings: ImageVector? = null
val NmIcons.Settings: ImageVector
    get() = _settings ?: nmIcon("Settings",
        "M9 3 H15 L16 6 19 7 21 10 19 12 21 15 19 18 16 18 15 21 H9 L8 18 5 17 3 14 5 12 3 9 5 6 8 6 Z M15 12 a3 3 0 1 1 -6 0 a3 3 0 1 1 6 0"
    ).also { _settings = it }

private var _stop: ImageVector? = null
val NmIcons.Stop: ImageVector
    get() = _stop ?: nmIcon("Stop",
        "M8 6 H16 Q18 6 18 8 V16 Q18 18 16 18 H8 Q6 18 6 16 V8 Q6 6 8 6 Z"
    ).also { _stop = it }

private var _thumbUp: ImageVector? = null
val NmIcons.ThumbUp: ImageVector
    get() = _thumbUp ?: nmIcon("ThumbUp",
        "M7 10 V22 M15 5.88 L14 10 H19.83 A2 2 0 0 1 21.75 12.56 L19.42 20.56 A2 2 0 0 1 17.5 22 H4 A2 2 0 0 1 2 20 V12 A2 2 0 0 1 4 10 H6.76 A2 2 0 0 0 8.55 8.89 L12 2 A3.13 3.13 0 0 1 15 5.88 Z"
    ).also { _thumbUp = it }

private var _thumbDown: ImageVector? = null
val NmIcons.ThumbDown: ImageVector
    get() = _thumbDown ?: nmIcon("ThumbDown",
        "M17 14 V2 M9 18.12 L10 14 H4.17 A2 2 0 0 1 2.25 11.44 L4.58 3.44 A2 2 0 0 1 6.5 2 H20 A2 2 0 0 1 22 4 V12 A2 2 0 0 1 20 14 H17.24 A2 2 0 0 0 15.45 15.11 L12 22 A3.13 3.13 0 0 1 9 18.12 Z"
    ).also { _thumbDown = it }
