package `in`.shopodisha.messages.ui

internal fun singleSmsRecipient(input: String): String? {
    val number = input.filterNot { it.isWhitespace() || it in "()-." }
    val digits = number.removePrefix("+")
    return number.takeIf { digits.isNotEmpty() && digits.all { digit -> digit in '0'..'9' } }
}
