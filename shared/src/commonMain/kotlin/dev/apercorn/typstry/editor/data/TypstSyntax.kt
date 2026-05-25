package dev.apercorn.typstry.editor.data

import com.monkopedia.kodemirror.language.StreamLanguage
import com.monkopedia.kodemirror.language.StreamParser
import com.monkopedia.kodemirror.language.StringStream

// Public so StreamLanguage.define() doesn't leak private-in-file type arg
data class TypstState(
	val inBlockComment: Boolean = false,
	val inMath: Boolean = false,
	val inRaw: Boolean = false,
)

val typstLanguage = StreamLanguage.define(
	object : StreamParser<TypstState> {
		override val name = "typst"

		override fun startState(indentUnit: Int) = TypstState()

		override fun token(stream: StringStream, state: TypstState): String? {
			if (state.inBlockComment) {
				stream.skipTo("*/")
				stream.next()
				stream.next()
				return "comment"
			}

			if (state.inRaw) {
				stream.skipTo("`")
				stream.next()
				return "string"
			}

			if (state.inMath) {
				if (stream.eol()) return null
				stream.skipTo("$")
				stream.next()
				return "string"
			}

			if (stream.match("//")) {
				stream.skipToEnd()
				return "comment"
			}

			if (stream.match("/*")) {
				stream.skipTo("*/")
				stream.next()
				stream.next()
				return "comment"
			}

			if (stream.match("```")) {
				while (!stream.eol()) {
					val c = stream.next() ?: break
					if (c == "`" && stream.next() == "`" && stream.next() == "`") break
				}
				return "string"
			}

			if (stream.match("`")) {
				stream.skipTo("`")
				stream.next()
				return "string"
			}

			if (stream.match("$")) {
				stream.skipTo("$")
				stream.next()
				return "string"
			}

			if (stream.match(Regex("={1,6}\\s")) != null) {
				stream.skipToEnd()
				return "heading"
			}

			if (stream.match(Regex("\\b(let|set|show|if|else|for|while|return|import|include|as|in|not|and|or|true|false|auto|none)\\b")) != null) {
				return "keyword"
			}

			if (stream.match("#")) {
				stream.eatWhile(Regex("[a-zA-Z0-9_-]"))
				return "function"
			}

			if (stream.match("@")) {
				stream.eatWhile(Regex("[a-zA-Z0-9_-]"))
				return "annotation"
			}

			if (stream.match("<")) {
				stream.skipTo(">")
				stream.next()
				return "annotation"
			}

			if (stream.match("\"")) {
				while (!stream.eol()) {
					if (stream.next() == "\"") break
				}
				return "string"
			}

			if (stream.match(Regex("\\d+(\\.\\d+)?")) != null) {
				return "number"
			}

			if (stream.match(Regex("[+\\-*/=<>!]+")) != null) {
				return "operator"
			}

			stream.next()
			return null
		}

		override fun copyState(state: TypstState) = state.copy()
	},
)