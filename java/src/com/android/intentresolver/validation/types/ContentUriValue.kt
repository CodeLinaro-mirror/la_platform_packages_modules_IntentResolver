/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.intentresolver.validation.types

import android.content.ContentResolver
import android.net.Uri
import com.android.intentresolver.validation.Importance
import com.android.intentresolver.validation.Invalid
import com.android.intentresolver.validation.InvalidUri
import com.android.intentresolver.validation.NoValue
import com.android.intentresolver.validation.Valid
import com.android.intentresolver.validation.ValidationResult
import com.android.intentresolver.validation.Validator
import com.android.intentresolver.validation.ValueIsWrongType

/**
 * Validates that the property value is a [Uri] with the [ContentResolver.SCHEME_CONTENT] scheme.
 */
class ContentUriValue(override val key: String) : Validator<Uri> {

    override fun validate(source: (String) -> Any?, importance: Importance): ValidationResult<Uri> {
        val value: Any? = source(key)
        return when {
            // No value is present
            value == null ->
                when (importance) {
                    Importance.WARNING -> Invalid() // No warnings if optional, but missing
                    Importance.CRITICAL -> Invalid(NoValue(key, importance, Uri::class))
                }

            // The value is present but not a Uri
            value !is Uri ->
                Invalid(
                    listOf(
                        ValueIsWrongType(
                            key,
                            importance,
                            actualType = value::class,
                            allowedTypes = listOf(Uri::class),
                        )
                    )
                )

            // The value is a Uri with the 'content' scheme (case-sensitive, matching
            // ContentResolver)
            ContentResolver.SCHEME_CONTENT == value.scheme -> Valid(value)

            // The value is a Uri with a non-content scheme (or missing scheme)
            else ->
                Invalid(
                    listOf(
                        InvalidUri(
                            key,
                            importance,
                            actualUri = value,
                            expectedScheme = ContentResolver.SCHEME_CONTENT,
                        )
                    )
                )
        }
    }
}
