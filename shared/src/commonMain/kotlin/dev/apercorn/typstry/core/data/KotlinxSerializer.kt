package dev.apercorn.typstry.core.data

import androidx.datastore.core.okio.OkioSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import okio.BufferedSink
import okio.BufferedSource
import okio.use

class KotlinxSerializer<T>(
	override val defaultValue: T,
	private val serializer: KSerializer<T>,
	private val json: Json = Json {
		ignoreUnknownKeys = true
		coerceInputValues = true
	}
) : OkioSerializer<T> {

	override suspend fun readFrom(source: BufferedSource): T {
		return try {
			val bytes = source.readByteArray()
			json.decodeFromString(serializer, bytes.decodeToString())
		} catch (e: Exception) {
			defaultValue
		}
	}

	override suspend fun writeTo(t: T, sink: BufferedSink) {
		sink.writeUtf8(json.encodeToString(serializer, t))
	}
}