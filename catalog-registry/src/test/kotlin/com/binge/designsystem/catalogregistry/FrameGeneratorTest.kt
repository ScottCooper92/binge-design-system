package com.binge.designsystem.catalogregistry

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FrameGeneratorTest {
    private fun scan(source: String) = FrameScanner.scan("PlateSamples.kt", source.trimIndent())

    @Test
    fun `a bare Frame takes the sample name without Sample and the component matrix`() {
        val frames = scan(
            """
            @Frame
            @Composable
            fun IconPlateSample() {}
            """,
        )

        assertEquals(listOf(FrameDeclaration("IconPlateSample", "IconPlate", listOf("Component"))), frames)
    }

    @Test
    fun `a named Frame with a matrix list keeps both`() {
        val frames = scan(
            """
            @Frame("Plates", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont])
            @Composable
            fun IconPlateSample() {}
            """,
        )

        assertEquals(listOf(FrameDeclaration("IconPlateSample", "Plates", listOf("Component", "WorstCaseFont"))), frames)
    }

    @Test
    fun `stacked Frames above one sample are one frame each`() {
        val frames = scan(
            """
            @Frame("Plates")
            @Frame("PlatesLarge", matrix = [FrameMatrix.LargestFont])
            @OptIn(ExperimentalMaterial3Api::class)
            @Composable
            fun IconPlateSample() {}
            """,
        )

        assertEquals(listOf("Plates", "PlatesLarge"), frames.map { it.name })
        assertEquals(setOf("IconPlateSample"), frames.map { it.sample }.toSet())
    }

    @Test
    fun `a file with no Frame generates nothing`() {
        assertNull(generateFrames("PlateSamples.kt", "@Composable\nfun IconPlateSample() {}", "com.example"))
    }

    @Test
    fun `the class is the file name plus ScreenshotTest and each frame calls its sample`() {
        val out = generateFrames(
            "PlateSamples.kt",
            """
            @Frame("Plates", matrix = [FrameMatrix.Component, FrameMatrix.WorstCaseFont])
            @Composable
            fun IconPlateSample() {}
            """.trimIndent(),
            "com.binge.designsystem.catalog",
        )!!

        assertTrue("class PlateSamplesScreenshotTest {" in out)
        val function = listOf(
            "    @ComponentPreviews",
            "    @WorstCaseFontPreviews",
            "    @Composable",
            "    fun Plates() {",
            "        IconPlateSample()",
            "    }",
        ).joinToString("\n")
        assertTrue(function in out)
        assertTrue("import com.binge.designsystem.preview.WorstCaseFontPreviews" in out)
    }

    @Test
    fun `an unknown matrix, a repeated name and a stray Frame are reported`() {
        val unknown = assertThrows(FrameException::class.java) {
            scan("@Frame(matrix = [FrameMatrix.Nope])\n@Composable\nfun ASample() {}")
        }
        assertTrue("unknown matrix" in unknown.message!!)
        val twice = assertThrows(FrameException::class.java) {
            scan("@Frame(\"A\")\n@Composable\nfun ASample() {}\n@Frame(\"A\")\n@Composable\nfun BSample() {}")
        }
        assertTrue("used twice" in twice.message!!)
        val stray = assertThrows(FrameException::class.java) { scan("@Frame\nval x = 1") }
        assertTrue("not above a function" in stray.message!!)
    }
}
