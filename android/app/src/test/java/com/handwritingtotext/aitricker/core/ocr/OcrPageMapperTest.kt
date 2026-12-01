package com.handwritingtotext.aitricker.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The step from what the recogniser returns (blocks → lines → elements, each with a pixel
 * box) to the [OcrPage] the merger reads. Built from plain elements, because ML Kit's own
 * `Text` objects cannot be constructed off-device.
 */
class OcrPageMapperTest {

    private fun element(text: String, left: Int = 0, right: Int = left, top: Int = 0, bottom: Int = top + 20) =
        RecognizedElement(text = text, box = TextBox(left = left, top = top, right = right, bottom = bottom))

    private fun boxless(text: String) = RecognizedElement(text = text, box = null)

    private fun line(
        text: String,
        top: Int = 0,
        left: Int = 0,
        right: Int = left + 400,
        bottom: Int = top + 20,
        vararg elements: RecognizedElement,
    ) = RecognizedLine(
        text = text,
        box = TextBox(left = left, top = top, right = right, bottom = bottom),
        elements = elements.toList(),
    )

    @Test
    fun aLineKeepsItsTextAndBox() {
        val page = OcrPageMapper.toPage(
            listOf(RecognizedBlock(listOf(line("नमस्ते दोस्त", top = 10, left = 20, right = 300, bottom = 40)))),
        )

        assertEquals(1, page.lines.size)
        val only = page.lines.single()
        assertEquals("नमस्ते दोस्त", only.text)
        assertEquals(20, only.left)
        assertEquals(10, only.top)
        assertEquals(300, only.right)
        assertEquals(40, only.bottom)
    }

    @Test
    fun elementsBecomeTheLinesWordsWithTheirLeftAndRight() {
        val page = OcrPageMapper.toPage(
            listOf(
                RecognizedBlock(
                    listOf(
                        line(
                            "कुल 500 rupees",
                            right = 300,
                            elements = arrayOf(
                                element("कुल", left = 10, right = 60),
                                element("500", left = 80, right = 110),
                                element("rupees", left = 130, right = 250),
                            ),
                        ),
                    ),
                ),
            ),
        )

        val words = page.lines.single().words
        assertEquals(listOf("कुल", "500", "rupees"), words.map { it.text })
        assertEquals(listOf(10, 80, 130), words.map { it.left })
        assertEquals(listOf(60, 110, 250), words.map { it.right })
    }

    @Test
    fun everyBlockAndLineIsFlattenedInOrder() {
        val page = OcrPageMapper.toPage(
            listOf(
                RecognizedBlock(
                    listOf(
                        line("first", top = 0, elements = arrayOf(element("first", left = 0, right = 60))),
                        line("second", top = 30, elements = arrayOf(element("second", left = 0, right = 80))),
                    ),
                ),
                RecognizedBlock(
                    listOf(line("third", top = 60, elements = arrayOf(element("third", left = 0, right = 70)))),
                ),
            ),
        )

        assertEquals(listOf("first", "second", "third"), page.lines.map { it.text })
        assertEquals(3, page.lines.flatMap { it.words }.size)
    }

    @Test
    fun aLineWithNoBoxBecomesAZeroSizedBoxInsteadOfCrashing() {
        val page = OcrPageMapper.toPage(
            listOf(RecognizedBlock(listOf(RecognizedLine(text = "बिना बॉक्स", box = null)))),
        )

        val only = page.lines.single()
        assertEquals("बिना बॉक्स", only.text)
        assertTrue("expected a zero-sized box", only.left == 0 && only.right == 0)
        assertTrue(only.words.isEmpty())
    }

    @Test
    fun anElementWithNoBoxKeepsItsTextAndGetsNoGeometry() {
        val page = OcrPageMapper.toPage(
            listOf(
                RecognizedBlock(
                    listOf(line("hello world", elements = arrayOf(element("hello", left = 0, right = 50), boxless("world")))),
                ),
            ),
        )

        val words = page.lines.single().words
        assertEquals(listOf("hello", "world"), words.map { it.text })
        assertEquals(50, words[0].right)
        assertEquals(0, words[1].left)
        assertEquals(0, words[1].right)
    }

    @Test
    fun everyBlockIndexIsKeptSoParagraphBreaksSurviveTheMapping() {
        val page = OcrPageMapper.toPage(
            listOf(
                RecognizedBlock(listOf(line("first", top = 0))),
                RecognizedBlock(listOf(line("second", top = 40))),
            ),
        )

        assertEquals(listOf(0, 1), page.lines.map { it.block })
        assertEquals(listOf(OcrLine.SOURCE_LATIN, OcrLine.SOURCE_LATIN), page.lines.map { it.source })
    }

    @Test
    fun nothingRecognisedIsAnEmptyPage() {
        assertEquals(emptyList<OcrLine>(), OcrPageMapper.toPage(null).lines)
        assertEquals(emptyList<OcrLine>(), OcrPageMapper.toPage(emptyList()).lines)
        assertEquals(emptyList<OcrLine>(), OcrPageMapper.toPage(listOf(RecognizedBlock(emptyList()))).lines)
    }

    /**
     * The whole engine-side chain: fake elements → page → [PageComposer]. A mostly-Hindi line
     * whose English half only the Latin model read keeps it, at the position it was read.
     */
    @Test
    fun mappedElementsComposeTheSameTextTheEngineSaves() {
        val latin = OcrPageMapper.toPage(
            listOf(
                RecognizedBlock(
                    listOf(
                        line(
                            "कुल 500 rupees",
                            top = 10,
                            right = 300,
                            bottom = 40,
                            elements = arrayOf(
                                element("कुल", left = 10, right = 40),
                                element("500", left = 50, right = 80),
                                element("rupees", left = 90, right = 150),
                            ),
                        ),
                    ),
                ),
            ),
        )
        val devanagari = OcrPageMapper.toPage(
            listOf(
                RecognizedBlock(
                    listOf(
                        line(
                            "कुल",
                            top = 10,
                            right = 300,
                            bottom = 40,
                            elements = arrayOf(element("कुल", left = 10, right = 40)),
                        ),
                    ),
                ),
            ),
        )

        val result = PageComposer.require(latin = latin, devanagari = devanagari)

        assertEquals("कुल 500 rupees", result.text)
        assertEquals("hi", result.language)
    }
}
