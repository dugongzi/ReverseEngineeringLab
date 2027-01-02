package com.wanfengyyds.muxue.pages.fragment1.vmp

/**
 * Tiny stack VM. The activation check is compiled into custom bytecode and interpreted here,
 * so decompiling the Java layer only reveals the interpreter and an opaque instruction array.
 *
 * Opcodes:
 * 1 PUSH imm  2 LOAD idx  3 LEN  4 XOR  5 ADD  6 MUL  7 CMP_EQ  8 AND  9 HALT
 */
object VmpVm {
    private const val PUSH = 1
    private const val LOAD = 2
    private const val LEN = 3
    private const val XOR = 4
    private const val ADD = 5
    private const val MUL = 6
    private const val CMP_EQ = 7
    private const val AND = 8
    private const val HALT = 9

    private val PROGRAM = intArrayOf(
        1, 1, 3, 1, 9, 7, 8,
        2, 0, 1, 7, 4, 1, 74, 7, 8,
        2, 1, 1, 20, 4, 1, 65, 7, 8,
        2, 2, 1, 33, 4, 1, 121, 7, 8,
        2, 3, 1, 46, 4, 1, 123, 7, 8,
        2, 4, 1, 59, 4, 1, 126, 7, 8,
        2, 5, 1, 72, 4, 1, 122, 7, 8,
        2, 6, 1, 85, 4, 1, 101, 7, 8,
        2, 7, 1, 98, 4, 1, 80, 7, 8,
        2, 8, 1, 111, 4, 1, 89, 7, 8,
        HALT
    )

    @JvmStatic
    fun verify(input: String): Boolean {
        val stack = IntArray(64)
        var top = 0
        var pc = 0
        while (pc < PROGRAM.size) {
            when (PROGRAM[pc++]) {
                PUSH -> stack[top++] = PROGRAM[pc++]
                LOAD -> {
                    val idx = PROGRAM[pc++]
                    stack[top++] = if (idx in input.indices) input[idx].code else 0
                }
                LEN -> stack[top++] = input.length
                XOR -> {
                    val b = stack[--top]
                    stack[top - 1] = stack[top - 1] xor b
                }
                ADD -> {
                    val b = stack[--top]
                    stack[top - 1] = stack[top - 1] + b
                }
                MUL -> {
                    val b = stack[--top]
                    stack[top - 1] = stack[top - 1] * b
                }
                CMP_EQ -> {
                    val b = stack[--top]
                    stack[top - 1] = if (stack[top - 1] == b) 1 else 0
                }
                AND -> {
                    val b = stack[--top]
                    stack[top - 1] = stack[top - 1] and b
                }
                HALT -> return top > 0 && stack[top - 1] != 0
                else -> return false
            }
        }
        return false
    }
}
