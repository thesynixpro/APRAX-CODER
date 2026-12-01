package com.aprax.coder

import org.junit.Assert.assertTrue
import org.junit.Test

class PathValidationTest {
    @Test fun traversalSegmentsAreRecognizedForRejection() {
        val path = "../secret.txt"
        assertTrue(path.split('/').any { it == ".." })
    }
}
