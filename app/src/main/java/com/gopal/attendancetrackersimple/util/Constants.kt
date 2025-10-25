package com.gopal.attendancetrackersimple.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val PIE_OUTER_RADIUS_DP = 120.dp
val PIE_INNER_OFFSET_DP = 24.dp
val PIE_INNER_RADIUS_DP = PIE_OUTER_RADIUS_DP - PIE_INNER_OFFSET_DP
val PIE_STROKE_WIDTH_DP = 20.dp
const val PIE_ANIMATION_DURATION = 1200

val SIZE_0 = 0.dp
val SIZE_1 = 1.dp
val SIZE_4 = 4.dp
val SIZE_8 = 8.dp
val SIZE_12 = 12.dp
val SIZE_16 = 16.dp
val SIZE_24 = 24.dp
val SIZE_32 = 32.dp
val EMPTY_STATE_ICON_SIZE = 100.dp

const val TOTAL_PAGES = 10

const val ATTENDANCE_TRACKER_DATABASE_TABLE_NAME = "attendance_tracker_table"
const val ATTENDANCE_DATABASE = "attendance_database"
const val PRESENT_DATABASE_VALUE = 1
const val LEAVE_DATABASE_VALUE = 2
const val WFH_DATABASE_VALUE = 3
const val UNMARKED_DATABASE_VALUE = 4

val BOTTOM_NAV_ICON_SIZE = 32.dp

const val ANIMATION_DURATION = 900
val CARD_ELEVATION = 8.dp
val CARD_SHAPE: Shape
    @Composable
    get() = MaterialTheme.shapes.medium

val DAY_CELL_HEIGHT = 50.dp
val DAY_CELL_CIRCLE_SIZE = 32.dp
val DAY_CELL_DATE_TEXT_SIZE = 16.sp
val DAY_CELL_DAY_TEXT_SIZE = 12.sp

const val CONFLICT_INSERT_RESULT = -1L
const val NO_RECORDS_UPDATED = 0