package com.example.data

enum class MinutesValidationError {
  EMPTY,
  NOT_WHOLE_NUMBER,
  OUT_OF_RANGE,
}

sealed interface MinutesValidationResult {
  data class Valid(val minutes: Int) : MinutesValidationResult
  data class Invalid(val error: MinutesValidationError) : MinutesValidationResult
}

object MinutesValidator {
  fun validate(rawInput: String): MinutesValidationResult {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) {
      return MinutesValidationResult.Invalid(MinutesValidationError.EMPTY)
    }
    // Reject decimals, signs, spaces, or letters: require strict ASCII digits only
    if (!trimmed.all { it in '0'..'9' }) {
      return MinutesValidationResult.Invalid(MinutesValidationError.NOT_WHOLE_NUMBER)
    }
    val parsed = trimmed.toIntOrNull()
      ?: return MinutesValidationResult.Invalid(MinutesValidationError.OUT_OF_RANGE)
    if (parsed < CampusFitConstants.MIN_MINUTES || parsed > CampusFitConstants.MAX_MINUTES) {
      return MinutesValidationResult.Invalid(MinutesValidationError.OUT_OF_RANGE)
    }
    return MinutesValidationResult.Valid(parsed)
  }
}
