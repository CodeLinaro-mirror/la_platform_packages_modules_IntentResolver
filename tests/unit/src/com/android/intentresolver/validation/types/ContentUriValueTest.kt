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
import com.android.intentresolver.validation.Importance.CRITICAL
import com.android.intentresolver.validation.Importance.WARNING
import com.android.intentresolver.validation.Invalid
import com.android.intentresolver.validation.InvalidUri
import com.android.intentresolver.validation.NoValue
import com.android.intentresolver.validation.Valid
import com.android.intentresolver.validation.ValueIsWrongType
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ContentUriValueTest {

    @Test
    fun validContentUri() {
        val validator = ContentUriValue("key")
        val uri = Uri.parse("content://org.pkg/path")
        val values = mapOf("key" to uri)

        val result = validator.validate(values::get, CRITICAL)

        assertThat(result).isInstanceOf(Valid::class.java)
        result as Valid<Uri>
        assertThat(result.value).isEqualTo(uri)
    }

    @Test
    fun nonContentUri_uppercaseScheme() {
        val validator = ContentUriValue("key")
        val uri = Uri.parse("CONTENT://org.pkg/path")
        val values = mapOf("key" to uri)

        val result = validator.validate(values::get, CRITICAL)

        assertThat(result).isInstanceOf(Invalid::class.java)
        result as Invalid<Uri>
        assertThat(result.errors)
            .containsExactly(
                InvalidUri(
                    "key",
                    importance = CRITICAL,
                    actualUri = uri,
                    expectedScheme = ContentResolver.SCHEME_CONTENT,
                )
            )
    }

    @Test
    fun nonContentUri_pocScheme() {
        val validator = ContentUriValue("key")
        val uri = Uri.parse("poc://org.pkg/path")
        val values = mapOf("key" to uri)

        val result = validator.validate(values::get, CRITICAL)

        assertThat(result).isInstanceOf(Invalid::class.java)
        result as Invalid<Uri>
        assertThat(result.errors)
            .containsExactly(
                InvalidUri(
                    "key",
                    importance = CRITICAL,
                    actualUri = uri,
                    expectedScheme = ContentResolver.SCHEME_CONTENT,
                )
            )
    }

    @Test
    fun nonContentUri_fileScheme() {
        val validator = ContentUriValue("key")
        val uri = Uri.parse("file:///sdcard/test.jpg")
        val values = mapOf("key" to uri)

        val result = validator.validate(values::get, CRITICAL)

        assertThat(result).isInstanceOf(Invalid::class.java)
        result as Invalid<Uri>
        assertThat(result.errors)
            .containsExactly(
                InvalidUri(
                    "key",
                    importance = CRITICAL,
                    actualUri = uri,
                    expectedScheme = ContentResolver.SCHEME_CONTENT,
                )
            )
    }

    @Test
    fun uriWithoutScheme() {
        val validator = ContentUriValue("key")
        val uri = Uri.parse("media/external/images/media/1")
        val values = mapOf("key" to uri)

        val result = validator.validate(values::get, CRITICAL)

        assertThat(result).isInstanceOf(Invalid::class.java)
        result as Invalid<Uri>
        assertThat(result.errors)
            .containsExactly(
                InvalidUri(
                    "key",
                    importance = CRITICAL,
                    actualUri = uri,
                    expectedScheme = ContentResolver.SCHEME_CONTENT,
                )
            )
    }

    @Test
    fun wrongType() {
        val validator = ContentUriValue("key")
        val values = mapOf("key" to "content://org.pkg/path")

        val result = validator.validate(values::get, CRITICAL)

        assertThat(result).isInstanceOf(Invalid::class.java)
        result as Invalid<Uri>
        assertThat(result.errors)
            .containsExactly(
                ValueIsWrongType(
                    "key",
                    importance = CRITICAL,
                    actualType = String::class,
                    allowedTypes = listOf(Uri::class),
                )
            )
    }

    @Test
    fun missing_critical() {
        val validator = ContentUriValue("key")

        val result = validator.validate(source = { null }, CRITICAL)

        assertThat(result).isInstanceOf(Invalid::class.java)
        result as Invalid<Uri>
        assertThat(result.errors).containsExactly(NoValue("key", CRITICAL, Uri::class))
    }

    @Test
    fun missing_optional() {
        val validator = ContentUriValue("key")

        val result = validator.validate(source = { null }, WARNING)

        assertThat(result).isInstanceOf(Invalid::class.java)
        result as Invalid<Uri>
        assertThat(result.errors).isEmpty()
    }
}
