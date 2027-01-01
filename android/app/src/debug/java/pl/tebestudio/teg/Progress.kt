package pl.tebestudio.teg

// Display only. Never round up an unfinished goal or scale the ledger amount itself.
internal fun progressPercent(value: Long, target: Long): Int {
    require(target > 0)
    if (value >= target) return 100
    if (value <= 0) return 0
    return java.math.BigInteger.valueOf(value).multiply(java.math.BigInteger.valueOf(100))
        .divide(java.math.BigInteger.valueOf(target)).toInt()
}
