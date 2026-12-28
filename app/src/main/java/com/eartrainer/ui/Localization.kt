package com.eartrainer.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.eartrainer.data.model.Interval
import com.eartrainer.data.model.LevelType
import com.eartrainer.data.model.PlayMode

/**
 * Локализация интерфейса ru/en.
 * Русский — по умолчанию; английский — если язык устройства en.
 */
@Composable
fun rememberEnglish(): Boolean =
    LocalConfiguration.current.locales[0].language == "en"

/** Короткое название интервала с учётом локали. */
@Composable
fun Interval.label(): String = if (rememberEnglish()) shortEn else shortRu

/** Полное описание интервала (для пояснений). */
@Composable
fun Interval.fullLabel(): String = if (rememberEnglish()) fullEn else fullRu

@Composable
fun PlayMode.label(): String = if (rememberEnglish()) en else ru

@Composable
fun LevelType.label(): String = if (rememberEnglish()) en else ru

/** Вне Compose (например, в домене) — русская метка по умолчанию. */
val Interval.intervalLabelRu: String get() = shortRu

